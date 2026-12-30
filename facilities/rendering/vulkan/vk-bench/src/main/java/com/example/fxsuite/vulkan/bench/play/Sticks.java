package com.example.fxsuite.vulkan.bench.play;

/**
 * How far the sticks and the triggers of a game controller are moved through a step: each stick to the right and away
 * from whoever holds it, less one to one, and each trigger nought to one.
 */
public record Sticks(double leftAcross, double leftUp, double rightAcross, double rightUp, double leftTrigger,
                     double rightTrigger) {

    /** A stick let go is not quite in the middle: so far off it, it counts as let go. */
    private static final double SLACK = 0.12;
    /** How finely a controller is read. */
    private static final double FINE = 1_000;

    public Sticks {
        if (!(Math.abs(leftAcross) <= 1 && Math.abs(leftUp) <= 1 && Math.abs(rightAcross) <= 1 && Math.abs(rightUp)
                <= 1 && leftTrigger >= 0 && leftTrigger <= 1 && rightTrigger >= 0 && rightTrigger <= 1)) {
            throw new IllegalArgumentException("sticks are moved within their reach: " + leftAcross + ", " + leftUp
                    + ", " + rightAcross + ", " + rightUp + ", " + leftTrigger + ", " + rightTrigger);
        }
    }

    /** All let go. */
    public Sticks() {
        this(0, 0, 0, 0, 0, 0);
    }

    /** These as a controller gives them, with what is let go at nothing, and the rest from there on. */
    public Sticks settled() {
        return new Sticks(settled(leftAcross), settled(leftUp), settled(rightAcross), settled(rightUp), settled(
                leftTrigger), settled(rightTrigger));
    }

    private double settled(final double moved) {
        final double past = Math.max(0, Math.abs(moved) - SLACK) / (1 - SLACK);
        // no less than nothing: it is written down, and is to be read back as the same
        return past == 0 ? 0 : Math.signum(moved) * Math.round(past * FINE) / FINE;
    }
}
