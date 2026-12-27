package com.example.fxsuite.vulkan.device;

/**
 * How many pixels a window's frame is drawn on, at most ({@link Window#pixels}): as many as a screen of a common size
 * has, or every one the window has. A window with more has its frame drawn on fewer, of the window's own shape, and
 * stretched over it; one with no more has it drawn as it is, and never on more than it has.
 */
public enum Pixels {

    /** As many as a screen 1920 pixels by 1080 has. */
    P1080("1080p", 1920, 1080),
    /** As many as a screen 2560 pixels by 1440 has. */
    P1440("1440p", 2560, 1440),
    /** Every pixel the window has. */
    WHOLE("whole", Integer.MAX_VALUE, Integer.MAX_VALUE);

    private final String word;
    private final int wide;
    private final int high;

    Pixels(final String word, final int wide, final int high) {
        this.word = word;
        this.wide = wide;
        this.high = high;
    }

    /** It in a word, as a run is told it. */
    public String word() {
        return word;
    }

    /** How many pixels wide the frame of a window {@code width} pixels by {@code height} is drawn. */
    public int width(final int width, final int height) {
        return shrunk(width, width, height);
    }

    /** How many pixels tall the frame of a window {@code width} pixels by {@code height} is drawn. */
    public int height(final int width, final int height) {
        return shrunk(height, width, height);
    }

    /** {@code side}, of a window {@code width} by {@code height}, as much smaller as the whole must be to fit. */
    private int shrunk(final int side, final int width, final int height) {
        final double share = Math.min(1, Math.min((double) wide / Math.max(1, width),
                (double) high / Math.max(1, height)));
        return share == 1 ? side : Math.max(1, (int) Math.round(side * share));
    }
}
