package org.schabi.newpipe.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.text.TextUtils;
import android.util.Log;

import androidx.core.content.ContextCompat;
import androidx.preference.PreferenceManager;

import com.grack.nanojson.JsonArray;
import com.grack.nanojson.JsonObject;
import com.grack.nanojson.JsonParser;

import org.schabi.newpipe.DownloaderImpl;
import org.schabi.newpipe.MainActivity;
import org.schabi.newpipe.R;
import org.schabi.newpipe.extractor.ServiceList;
import org.schabi.newpipe.extractor.stream.StreamInfo;
import org.schabi.newpipe.views.ChaptersSeekBar;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public final class SponsorBlockUtils {
    private static final String TAG = SponsorBlockUtils.class.getSimpleName();
    private static final boolean DEBUG = MainActivity.DEBUG;

    private static final String CATEGORY_SPONSOR = "sponsor";
    private static final String CATEGORY_INTRO = "intro";
    private static final String CATEGORY_OUTRO = "outro";
    private static final String CATEGORY_INTERACTION = "interaction";
    private static final String CATEGORY_SELF_PROMO = "selfpromo";
    private static final String CATEGORY_MUSIC_OFFTOPIC = "music_offtopic";

    private SponsorBlockUtils() {
    }

    /**
     * Queries SponsorBlock for the segments of a YouTube stream.
     *
     * @param context    the context used to read the preferences
     * @param streamInfo the stream to query
     * @return the segments in milliseconds, or {@code null} if SponsorBlock is disabled,
     * the stream is not a YouTube stream or an error occurred
     */
    public static VideoSegment[] getYouTubeVideoSegments(final Context context,
                                                        final StreamInfo streamInfo) {
        final SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);

        final boolean isSponsorBlockEnabled = prefs.getBoolean(
                context.getString(R.string.sponsor_block_enable_key), false);

        if (!isSponsorBlockEnabled
                || streamInfo.getServiceId() != ServiceList.YouTube.getServiceId()) {
            return null;
        }

        final String apiUrl = prefs.getString(
                context.getString(R.string.sponsor_block_api_url_key), null);

        if (apiUrl == null || apiUrl.isEmpty()) {
            return null;
        }

        final List<String> categoryParamList = new ArrayList<>();

        if (isCategoryEnabled(context, prefs, CATEGORY_SPONSOR)) {
            categoryParamList.add(CATEGORY_SPONSOR);
        }
        if (isCategoryEnabled(context, prefs, CATEGORY_INTRO)) {
            categoryParamList.add(CATEGORY_INTRO);
        }
        if (isCategoryEnabled(context, prefs, CATEGORY_OUTRO)) {
            categoryParamList.add(CATEGORY_OUTRO);
        }
        if (isCategoryEnabled(context, prefs, CATEGORY_INTERACTION)) {
            categoryParamList.add(CATEGORY_INTERACTION);
        }
        if (isCategoryEnabled(context, prefs, CATEGORY_SELF_PROMO)) {
            categoryParamList.add(CATEGORY_SELF_PROMO);
        }
        if (isCategoryEnabled(context, prefs, CATEGORY_MUSIC_OFFTOPIC)) {
            categoryParamList.add(CATEGORY_MUSIC_OFFTOPIC);
        }

        if (categoryParamList.isEmpty()) {
            return null;
        }

        final String videoIdHash = toSha256(streamInfo.getId());
        if (videoIdHash == null) {
            return null;
        }

        if (!isConnected(context)) {
            return null;
        }

        final String categories;
        final String actionTypes;
        try {
            categories = URLEncoder.encode(
                    "[\"" + TextUtils.join("\",\"", categoryParamList) + "\"]",
                    StandardCharsets.UTF_8.name());
            actionTypes = URLEncoder.encode("[\"skip\"]", StandardCharsets.UTF_8.name());
        } catch (final java.io.UnsupportedEncodingException e) {
            return null;
        }

        String normalizedApiUrl = apiUrl;
        if (!normalizedApiUrl.endsWith("/")) {
            normalizedApiUrl += "/";
        }

        final String params = "skipSegments/" + videoIdHash.substring(0, 4)
                + "?categories=" + categories
                + "&actionTypes=" + actionTypes
                + "&service=youtube";

        JsonArray responseArray = null;

        try {
            final OkHttpClient client = DownloaderImpl.getInstance()
                    .getClient()
                    .newBuilder()
                    .callTimeout(3, TimeUnit.SECONDS)
                    .build();

            final Request request = new Request.Builder()
                    .url(normalizedApiUrl + params)
                    .header("User-Agent", DownloaderImpl.USER_AGENT)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                final ResponseBody body = response.body();
                if (response.isSuccessful() && body != null) {
                    responseArray = JsonParser.array().from(body.string());
                }
            }
        } catch (final Exception ex) {
            if (DEBUG) {
                Log.w(TAG, Log.getStackTraceString(ex));
            }
        }

        if (responseArray == null) {
            return null;
        }

        final List<VideoSegment> result = new ArrayList<>();

        for (final Object obj1 : responseArray) {
            if (!(obj1 instanceof JsonObject)) {
                continue;
            }

            final JsonObject jObj1 = (JsonObject) obj1;

            final String responseVideoId = jObj1.getString("videoID");
            if (!streamInfo.getId().equals(responseVideoId)) {
                continue;
            }

            final JsonArray segmentArray = jObj1.getArray("segments");
            if (segmentArray == null) {
                continue;
            }

            for (final Object obj2 : segmentArray) {
                if (!(obj2 instanceof JsonObject)) {
                    continue;
                }

                final JsonObject jObj2 = (JsonObject) obj2;

                final JsonArray segmentInfo = jObj2.getArray("segment");
                if (segmentInfo == null || segmentInfo.size() < 2) {
                    continue;
                }

                final double startTime = segmentInfo.getDouble(0) * 1000;
                final double endTime = segmentInfo.getDouble(1) * 1000;
                final String category = jObj2.getString("category");

                result.add(new VideoSegment(startTime, endTime, category));
            }
        }

        return result.toArray(new VideoSegment[0]);
    }

    /**
     * Builds the list of segments which should be rendered on a seekbar, taking into account
     * the categories enabled by the user and their colors.
     *
     * @param segments the segments of the current stream, may be {@code null}
     * @param context  the context used to read the preferences
     * @return a non-null list of markers
     */
    public static List<ChaptersSeekBar.SponsorSegment> getEnabledSegmentMarkers(
            final VideoSegment[] segments, final Context context) {
        final List<ChaptersSeekBar.SponsorSegment> markers = new ArrayList<>();

        if (segments == null) {
            return markers;
        }

        final SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);

        for (final VideoSegment segment : segments) {
            final Integer color = parseSegmentCategory(segment.category, context, prefs);
            if (color == null) {
                continue;
            }

            markers.add(new ChaptersSeekBar.SponsorSegment(
                    segment.startTime / 1000.0, segment.endTime / 1000.0, color));
        }

        return markers;
    }

    private static boolean isCategoryEnabled(final Context context,
                                             final SharedPreferences prefs,
                                             final String category) {
        final int keyRes = categoryEnabledKeyRes(category);
        return keyRes != 0 && prefs.getBoolean(context.getString(keyRes), false);
    }

    private static Integer parseSegmentCategory(final String category,
                                                final Context context,
                                                final SharedPreferences prefs) {
        final int enabledKeyRes = categoryEnabledKeyRes(category);
        if (enabledKeyRes == 0 || !prefs.getBoolean(context.getString(enabledKeyRes), false)) {
            return null;
        }

        final int defaultColorRes = categoryDefaultColorRes(category);
        if (defaultColorRes == 0) {
            return null;
        }

        final int colorKeyRes = categoryColorKeyRes(category);
        final String colorStr = colorKeyRes == 0
                ? null
                : prefs.getString(context.getString(colorKeyRes), null);

        if (colorStr == null) {
            return ContextCompat.getColor(context, defaultColorRes);
        }

        try {
            return Color.parseColor(colorStr);
        } catch (final IllegalArgumentException e) {
            return ContextCompat.getColor(context, defaultColorRes);
        }
    }

    private static int categoryEnabledKeyRes(final String category) {
        switch (category) {
            case CATEGORY_SPONSOR:
                return R.string.sponsor_block_category_sponsor_key;
            case CATEGORY_INTRO:
                return R.string.sponsor_block_category_intro_key;
            case CATEGORY_OUTRO:
                return R.string.sponsor_block_category_outro_key;
            case CATEGORY_INTERACTION:
                return R.string.sponsor_block_category_interaction_key;
            case CATEGORY_SELF_PROMO:
                return R.string.sponsor_block_category_self_promo_key;
            case CATEGORY_MUSIC_OFFTOPIC:
                return R.string.sponsor_block_category_non_music_key;
            default:
                return 0;
        }
    }

    private static int categoryColorKeyRes(final String category) {
        switch (category) {
            case CATEGORY_SPONSOR:
                return R.string.sponsor_block_category_sponsor_color_key;
            case CATEGORY_INTRO:
                return R.string.sponsor_block_category_intro_color_key;
            case CATEGORY_OUTRO:
                return R.string.sponsor_block_category_outro_color_key;
            case CATEGORY_INTERACTION:
                return R.string.sponsor_block_category_interaction_color_key;
            case CATEGORY_SELF_PROMO:
                return R.string.sponsor_block_category_self_promo_color_key;
            case CATEGORY_MUSIC_OFFTOPIC:
                return R.string.sponsor_block_category_non_music_color_key;
            default:
                return 0;
        }
    }

    private static int categoryDefaultColorRes(final String category) {
        switch (category) {
            case CATEGORY_SPONSOR:
                return R.color.sponsor_segment;
            case CATEGORY_INTRO:
                return R.color.intro_segment;
            case CATEGORY_OUTRO:
                return R.color.outro_segment;
            case CATEGORY_INTERACTION:
                return R.color.interaction_segment;
            case CATEGORY_SELF_PROMO:
                return R.color.self_promo_segment;
            case CATEGORY_MUSIC_OFFTOPIC:
                return R.color.non_music_segment;
            default:
                return 0;
        }
    }

    private static boolean isConnected(final Context context) {
        final ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (cm == null) {
            return true;
        }

        final Network network = cm.getActiveNetwork();
        if (network == null) {
            return false;
        }

        final NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    private static String toSha256(final String videoId) {
        try {
            final MessageDigest digest = MessageDigest.getInstance("SHA-256");
            final byte[] bytes = digest.digest(videoId.getBytes(StandardCharsets.UTF_8));
            final StringBuilder sb = new StringBuilder();

            for (final byte b : bytes) {
                final String hex = Integer.toHexString(0xff & b);

                if (hex.length() == 1) {
                    sb.append('0');
                }

                sb.append(hex);
            }

            return sb.toString();
        } catch (final Exception e) {
            Log.e(TAG, "Error getting video ID hash.", e);
            return null;
        }
    }
}
