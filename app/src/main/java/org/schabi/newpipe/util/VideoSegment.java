package org.schabi.newpipe.util;

import java.io.Serializable;

/**
 * A single SponsorBlock segment, with times expressed in milliseconds.
 */
public class VideoSegment implements Serializable {
    public final double startTime;
    public final double endTime;
    public final String category;

    public VideoSegment(final double startTime, final double endTime, final String category) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.category = category;
    }
}
