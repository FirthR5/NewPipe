/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package org.schabi.newpipe.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.schabi.newpipe.extractor.stream.StreamSegment;

import java.util.Collections;
import java.util.List;

/**
 * A {@link FocusAwareSeekBar} that renders narrow transparent gaps at chapter boundaries,
 * giving the seekbar a segmented "chopped" appearance.
 * <p>
 * It can also render colored overlays for SponsorBlock segments.
 * Call {@link #setChapters(List, long)} and/or {@link #setSponsorSegments(List, long)}
 * whenever a new stream loads.
 */
public final class ChaptersSeekBar extends FocusAwareSeekBar {

    private static final float GAP_WIDTH_DP = 2f;
    private static final int SPONSOR_SEGMENT_ALPHA = 200;

    private final Paint gapPaint = new Paint();
    private final Paint sponsorPaint = new Paint();

    @NonNull private List<StreamSegment> chapters = Collections.emptyList();
    @NonNull private List<SponsorSegment> sponsorSegments = Collections.emptyList();
    private long durationSeconds = 0;

    public ChaptersSeekBar(@NonNull final Context context) {
        super(context);
        init();
    }

    public ChaptersSeekBar(@NonNull final Context context,
                           @Nullable final AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ChaptersSeekBar(@NonNull final Context context,
                           @Nullable final AttributeSet attrs,
                           final int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        gapPaint.setStyle(Paint.Style.FILL);
        gapPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        sponsorPaint.setStyle(Paint.Style.FILL);
    }

    /**
     * Stores chapter data for rendering segment gaps.
     *
     * @param newChapters     list of {@link StreamSegment}s; may be empty but never null
     * @param newDurationSecs total duration in seconds; used to compute fractional positions
     */
    public void setChapters(@NonNull final List<StreamSegment> newChapters,
                            final long newDurationSecs) {
        chapters = newChapters;
        durationSeconds = newDurationSecs;
        invalidate();
    }

    /**
     * Stores SponsorBlock segments for rendering colored overlays.
     *
     * @param newSegments     list of {@link SponsorSegment}s; may be empty but never null
     * @param newDurationSecs total duration in seconds; used to compute fractional positions
     */
    public void setSponsorSegments(@NonNull final List<SponsorSegment> newSegments,
                                   final long newDurationSecs) {
        sponsorSegments = newSegments;
        durationSeconds = newDurationSecs;
        invalidate();
    }

    public void clearSponsorSegments() {
        sponsorSegments = Collections.emptyList();
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull final Canvas canvas) {
        final boolean drawChapters = !chapters.isEmpty() && durationSeconds > 0;
        final boolean drawSponsors = !sponsorSegments.isEmpty() && durationSeconds > 0;

        if (!drawChapters && !drawSponsors) {
            super.onDraw(canvas);
            return;
        }

        // Draw the seekbar into an offscreen layer so CLEAR mode can punch transparent gaps
        final int sc = canvas.saveLayer(null, null);
        super.onDraw(canvas);

        final float density = getResources().getDisplayMetrics().density;
        final float gapHalfWidth = (GAP_WIDTH_DP * density) / 2f;
        final int paddingLeft = getPaddingLeft();
        final float trackWidth = getWidth() - paddingLeft - getPaddingRight();

        if (trackWidth > 0) {
            if (drawSponsors) {
                final float bandTop = getHeight() * 0.35f;
                final float bandBottom = getHeight() * 0.65f;
                for (final SponsorSegment segment : sponsorSegments) {
                    final float left = paddingLeft
                            + (float) (segment.startSeconds / durationSeconds) * trackWidth;
                    final float right = paddingLeft
                            + (float) (segment.endSeconds / durationSeconds) * trackWidth;
                    if (right <= left) {
                        continue;
                    }
                    sponsorPaint.setColor(segment.color);
                    sponsorPaint.setAlpha(SPONSOR_SEGMENT_ALPHA);
                    canvas.drawRect(left, bandTop, Math.min(right, getWidth()), bandBottom,
                            sponsorPaint);
                }
            }

            if (drawChapters) {
                for (final StreamSegment seg : chapters) {
                    final int startSec = seg.getStartTimeSeconds();
                    // Skip the very first position and anything at or past the end
                    if (startSec <= 0 || startSec >= durationSeconds) {
                        continue;
                    }
                    final float x = paddingLeft
                            + (startSec / (float) durationSeconds) * trackWidth;
                    canvas.drawRect(x - gapHalfWidth, 0, x + gapHalfWidth, getHeight(),
                            gapPaint);
                }
            }
        }

        canvas.restoreToCount(sc);

        // Redraw the thumb on top so it visually overlaps the gaps
        final Drawable thumb = getThumb();
        if (thumb != null) {
            final int thumbSave = canvas.save();
            canvas.translate(getPaddingLeft() - getThumbOffset(), getPaddingTop());
            thumb.draw(canvas);
            canvas.restoreToCount(thumbSave);
        }
    }

    /**
     * A SponsorBlock segment ready to be rendered on the seekbar.
     */
    public static final class SponsorSegment {
        public final double startSeconds;
        public final double endSeconds;
        @ColorInt
        public final int color;

        public SponsorSegment(final double startSeconds,
                              final double endSeconds,
                              @ColorInt final int color) {
            this.startSeconds = startSeconds;
            this.endSeconds = endSeconds;
            this.color = color;
        }
    }
}
