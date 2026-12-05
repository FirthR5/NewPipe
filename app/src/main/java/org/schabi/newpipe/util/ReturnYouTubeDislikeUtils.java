package org.schabi.newpipe.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.preference.PreferenceManager;

import com.grack.nanojson.JsonObject;
import com.grack.nanojson.JsonParser;

import org.schabi.newpipe.DownloaderImpl;
import org.schabi.newpipe.MainActivity;
import org.schabi.newpipe.R;
import org.schabi.newpipe.extractor.ServiceList;
import org.schabi.newpipe.extractor.stream.StreamInfo;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public final class ReturnYouTubeDislikeUtils {

    private static final String API_URL = "https://returnyoutubedislikeapi.com/votes?videoId=";
    private static final String TAG = ReturnYouTubeDislikeUtils.class.getSimpleName();
    private static final boolean DEBUG = MainActivity.DEBUG;
    private static final int TIMEOUT_SECONDS = 3;

    private ReturnYouTubeDislikeUtils() {
    }

    /**
     * Query the ReturnYouTubeDislike API for the dislikes of a stream.
     *
     * @param context    the context used to read the preferences
     * @param streamInfo the stream to query
     * @return the dislike count, or {@code -1} if disabled, not a YouTube stream or on error
     */
    public static int getDislikes(final Context context, final StreamInfo streamInfo) {
        final SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);

        final boolean isReturnYouTubeDislikeEnabled = prefs.getBoolean(
                context.getString(R.string.enable_return_youtube_dislike_key), false);

        if (!isReturnYouTubeDislikeEnabled
                || streamInfo.getServiceId() != ServiceList.YouTube.getServiceId()) {
            return -1;
        }

        JsonObject response = null;

        try {
            final OkHttpClient client = DownloaderImpl.getInstance()
                    .getClient()
                    .newBuilder()
                    .callTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    .build();

            final Request request = new Request.Builder()
                    .url(API_URL + streamInfo.getId())
                    .header("User-Agent", DownloaderImpl.USER_AGENT)
                    .build();

            try (Response httpResponse = client.newCall(request).execute()) {
                final ResponseBody body = httpResponse.body();
                if (httpResponse.isSuccessful() && body != null) {
                    response = JsonParser.object().from(body.string());
                }
            }
        } catch (final Exception ex) {
            if (DEBUG) {
                Log.w(TAG, Log.getStackTraceString(ex));
            }
        }

        if (response == null) {
            return -1;
        }

        if (response.has("dislikes")) {
            return response.getInt("dislikes", 0);
        }

        return -1;
    }
}
