package org.schabi.newpipe.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.preference.PreferenceManager;

import org.schabi.newpipe.R;
import org.schabi.newpipe.extractor.InfoItem;
import org.schabi.newpipe.extractor.stream.ContentAvailability;
import org.schabi.newpipe.extractor.stream.StreamInfoItem;

import java.util.ArrayList;
import java.util.List;

public final class PaidContentUtils {

    private PaidContentUtils() {
    }

    /**
     * Remove paid and members-only videos from a list of items, if the user enabled the
     * corresponding setting.
     *
     * @param context the context used to read the preferences
     * @param items   the items to filter
     * @param <T>     the type of the items
     * @return the original list if the setting is disabled, otherwise a filtered copy
     */
    public static <T extends InfoItem> List<T> filterPaidContent(
            final Context context, final List<T> items) {
        final SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        final boolean hidePaidContent = prefs.getBoolean(
                context.getString(R.string.hide_paid_content_key), false);

        if (!hidePaidContent) {
            return items;
        }

        final List<T> filteredItems = new ArrayList<>(items.size());
        for (final T item : items) {
            if (item instanceof StreamInfoItem) {
                final ContentAvailability availability =
                        ((StreamInfoItem) item).getContentAvailability();
                if (availability == ContentAvailability.MEMBERSHIP
                        || availability == ContentAvailability.PAID) {
                    continue;
                }
            }
            filteredItems.add(item);
        }
        return filteredItems;
    }
}
