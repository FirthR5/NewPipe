package org.schabi.newpipe.extras.bus.events;

import org.schabi.newpipe.extras.ExtrasConstants;
import org.schabi.newpipe.extractor.comments.CommentsInfoItem;

public final class ExtrasEvents {

    private ExtrasEvents() {
    }

    /**
     * Event fired when the user wants to see the replies to a comment.
     */
    public static class EventShowCommentRepliesFragment {
        public final CommentsInfoItem item;

        public EventShowCommentRepliesFragment(final CommentsInfoItem item) {
            this.item = item;
        }

        public interface Handler {
            void handleEventShowCommentRepliesFragment(EventShowCommentRepliesFragment event);
        }
    }

    /**
     * Event fired when the back button of the replies fragment is pressed.
     */
    public static class EventBackPressedInCommentRepliesFragment {

        public interface Handler {
            void handleEventBackPressedInCommentRepliesFragment(
                    EventBackPressedInCommentRepliesFragment event);
        }
    }

    /**
     * Event carrying the new height for the content inside the video detail ViewPager.
     */
    public static class EventViewPagersContentHeight {
        public int height = ExtrasConstants.LAYOUT_LENGTH_UNSET;

        public interface Handler {
            void handleEventViewPagersContentHeight(EventViewPagersContentHeight event);
        }
    }

    /**
     * Event for the setting to show comment replies in the current comments tab.
     */
    public static class PrefEventSameWindowCommentReplies {
        public boolean doSameWindowCommentReplies;

        public PrefEventSameWindowCommentReplies(final boolean doSameWindow) {
            this.doSameWindowCommentReplies = doSameWindow;
        }
    }

    /**
     * Event for the setting to scroll only below the player in the ViewPager.
     */
    public static class PrefEventScrollOnlyBelowPlayer {
        public boolean doScrollInViewPager;

        public PrefEventScrollOnlyBelowPlayer(final boolean doScroll) {
            this.doScrollInViewPager = doScroll;
        }

        public interface Handler {
            void handlePrefEventScrollOnlyBelowPlayer(PrefEventScrollOnlyBelowPlayer event);
        }
    }
}
