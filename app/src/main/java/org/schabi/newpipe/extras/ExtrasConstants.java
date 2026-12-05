package org.schabi.newpipe.extras;

public final class ExtrasConstants {

    /**
     * An unused dimension value, used to detect whether a layout dimension was not set yet.
     * It must never be passed to {@link android.view.ViewGroup.LayoutParams}.
     */
    public static final int LAYOUT_LENGTH_UNSET = -3;

    private ExtrasConstants() {
    }

    public static boolean isDimensionUnset(final int dimension) {
        return dimension == LAYOUT_LENGTH_UNSET;
    }
}
