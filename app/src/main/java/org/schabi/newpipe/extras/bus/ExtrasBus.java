package org.schabi.newpipe.extras.bus;

import org.greenrobot.eventbus.EventBus;
import org.schabi.newpipe.extras.bus.events.ExtrasEvents;

public final class ExtrasBus {

    private ExtrasBus() {
    }

    public static EventBus getBus() {
        return EventBus.getDefault();
    }

    public static final class Helpers {

        private static final ExtrasEvents.EventViewPagersContentHeight
                EVENT_VIEW_PAGERS_CONTENT_HEIGHT =
                new ExtrasEvents.EventViewPagersContentHeight();

        private Helpers() {
        }

        public static boolean isPrefCommentRepliesSameWindowEnabled() {
            final ExtrasEvents.PrefEventSameWindowCommentReplies setting = getBus()
                    .getStickyEvent(ExtrasEvents.PrefEventSameWindowCommentReplies.class);
            return setting != null && setting.doSameWindowCommentReplies;
        }

        public static void postEventViewPagersContentHeightChanged(final int height) {
            EVENT_VIEW_PAGERS_CONTENT_HEIGHT.height = height;

            final ExtrasEvents.PrefEventScrollOnlyBelowPlayer scrollOnlyBelowPlayer = getBus()
                    .getStickyEvent(ExtrasEvents.PrefEventScrollOnlyBelowPlayer.class);

            if (scrollOnlyBelowPlayer != null && scrollOnlyBelowPlayer.doScrollInViewPager) {
                getBus().postSticky(EVENT_VIEW_PAGERS_CONTENT_HEIGHT);
            }
        }
    }
}
