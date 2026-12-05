package org.schabi.newpipe.extras.views;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;

public class ExtrasInterceptTouchRelativeLayout extends RelativeLayout {

    public interface OnInterceptTouchEventListener {
        boolean onInterceptTouchEvent(View view, MotionEvent event, boolean disallowIntercept);

        boolean onTouchEvent(View view, MotionEvent event);
    }

    private static final class DummyInterceptTouchEventListener
            implements OnInterceptTouchEventListener {

        @Override
        public boolean onInterceptTouchEvent(final View view,
                                             final MotionEvent event,
                                             final boolean disallowIntercept) {
            return false;
        }

        @Override
        public boolean onTouchEvent(final View view, final MotionEvent event) {
            return false;
        }
    }

    public static final class NoOuterScrollingWhileInlineCommentsEnabledListener
            implements OnInterceptTouchEventListener {

        public boolean disableTouchEventsForParents(final View view,
                                                    final MotionEvent motionEvent) {
            switch (motionEvent.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    view.getParent().requestDisallowInterceptTouchEvent(true);
                    break;
                case MotionEvent.ACTION_UP:
                    view.getParent().requestDisallowInterceptTouchEvent(false);
                    break;
                default:
                    break;
            }
            return false;
        }

        @Override
        public boolean onInterceptTouchEvent(final View view,
                                             final MotionEvent event,
                                             final boolean disallowIntercept) {
            disableTouchEventsForParents(view, event);
            return false;
        }

        @Override
        public boolean onTouchEvent(final View view, final MotionEvent event) {
            return disableTouchEventsForParents(view, event);
        }
    }

    private static final OnInterceptTouchEventListener DUMMY_LISTENER =
            new DummyInterceptTouchEventListener();

    private OnInterceptTouchEventListener interceptTouchEventListener = DUMMY_LISTENER;
    private boolean disallowIntercept;

    public ExtrasInterceptTouchRelativeLayout(final Context context) {
        super(context);
    }

    public ExtrasInterceptTouchRelativeLayout(final Context context, final AttributeSet attrs) {
        super(context, attrs);
    }

    public ExtrasInterceptTouchRelativeLayout(final Context context, final AttributeSet attrs,
                                              final int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    public void requestDisallowInterceptTouchEvent(final boolean disallow) {
        getParent().requestDisallowInterceptTouchEvent(disallow);
        this.disallowIntercept = disallow;
    }

    public void setOnInterceptTouchEventListener(final OnInterceptTouchEventListener listener) {
        this.interceptTouchEventListener = listener != null ? listener : DUMMY_LISTENER;
    }

    @Override
    public boolean onInterceptTouchEvent(final MotionEvent event) {
        final boolean stealTouchEvent = interceptTouchEventListener
                .onInterceptTouchEvent(this, event, disallowIntercept);
        return stealTouchEvent && !disallowIntercept || super.onInterceptTouchEvent(event);
    }

    @Override
    public boolean onTouchEvent(final MotionEvent event) {
        final boolean handled = interceptTouchEventListener.onTouchEvent(this, event);
        return handled || super.onTouchEvent(event);
    }
}
