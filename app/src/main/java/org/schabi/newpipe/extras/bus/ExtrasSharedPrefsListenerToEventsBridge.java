package org.schabi.newpipe.extras.bus;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.preference.PreferenceManager;

import org.schabi.newpipe.R;
import org.schabi.newpipe.extras.bus.events.ExtrasEvents;

public class ExtrasSharedPrefsListenerToEventsBridge
        implements SharedPreferences.OnSharedPreferenceChangeListener {
    private final Context context;

    public ExtrasSharedPrefsListenerToEventsBridge(final Context context) {
        this.context = context;
        postInitialValues();
    }

    @Override
    public void onSharedPreferenceChanged(final SharedPreferences prefs,
                                          @Nullable final String key) {
        if (hasPrefChanged(R.string.scroll_only_below_player_key, key)) {
            postPrefEventScrollOnlyBelowPlayer(prefs);
        } else if (hasPrefChanged(R.string.comment_replies_same_window_key, key)) {
            postPrefEventSameWindowCommentReplies(prefs);
        }
    }

    private void postInitialValues() {
        final SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        postPrefEventScrollOnlyBelowPlayer(prefs);
        postPrefEventSameWindowCommentReplies(prefs);
    }

    private void postPrefEventSameWindowCommentReplies(final SharedPreferences prefs) {
        final boolean doSameWindowCommentReplies = prefs.getBoolean(
                context.getString(R.string.comment_replies_same_window_key), false);
        ExtrasBus.getBus().postSticky(new ExtrasEvents.PrefEventSameWindowCommentReplies(
                doSameWindowCommentReplies));
    }

    private void postPrefEventScrollOnlyBelowPlayer(final SharedPreferences prefs) {
        final boolean doScrollOnlyInViewPager = prefs.getBoolean(
                context.getString(R.string.scroll_only_below_player_key), false);
        ExtrasBus.getBus().postSticky(new ExtrasEvents.PrefEventScrollOnlyBelowPlayer(
                doScrollOnlyInViewPager));
    }

    private boolean hasPrefChanged(@StringRes final int resId, @Nullable final String key) {
        return context.getString(resId).equals(key);
    }
}
