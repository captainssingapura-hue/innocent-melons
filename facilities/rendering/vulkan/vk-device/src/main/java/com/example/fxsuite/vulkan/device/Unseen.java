package com.example.fxsuite.vulkan.device;

/**
 * What a look that reads what is behind it reads where a frame keeps nothing of what was drawn before: one pixel of
 * no colour, and depths with nothing on them, the furthest there is. The card keeps one, for every such frame.
 */
final class Unseen {

    private final Sheet colours;
    private final Kept<Of.Sampler> blended;
    private final Kept<Of.Sampler> nearest;

    Unseen(final Reach reach, final Recording recording) {
        this.colours = new Sheet(reach, "what is behind, where nothing is kept of it", Paper.WIDE, 1, 1);
        this.blended = new Sampling(reach).blended("the reading of what is behind, where nothing is kept");
        this.nearest = new Sampling(reach).nearest("the reading of how deep, where nothing is kept");
        recording.begun().moved(colours.image(), Move.TO_BE_SAMPLED_EMPTY);
        recording.sent();
    }

    /** It, with {@code empty} for its depths: a picture of depths with nothing on it. */
    Past past(final Depths empty) {
        return new Past(colours.view(), empty.view(), blended, nearest);
    }

    void close() {
        nearest.close();
        blended.close();
        colours.close();
    }
}
