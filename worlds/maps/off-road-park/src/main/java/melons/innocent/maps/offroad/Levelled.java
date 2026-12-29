package melons.innocent.maps.offroad;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * Where the park's hills are levelled for its oval: under the whole of it and some way to either side, and along a way
 * out to it from the field. On the level land along the oval's inner edge there is an apron of tarmac to come onto it
 * from and to slow down on, and a road of the same goes along the way out.
 */
record Levelled() implements Scalar {

    // all in metres
    /** How far to either side of the oval's inner edge the land is level: what it stands on is outside that. */
    private static final double INSIDE = 25;
    private static final double OUTSIDE = 45;
    /** How far on from there it is wholly as it would be. */
    private static final double EASED = 60;
    /** How wide the apron is, and how far under the oval it goes so that no grass is seen between. */
    private static final double APRON = 12;
    private static final double UNDER = 1;
    /** How far across the way out is, how far to either side of its middle it is level, and how wide its road is. */
    static final double WAY = 110;
    private static final double BESIDE = 15;
    private static final double ROAD = 5;

    /** How far outside the oval's inner edge a spot is; less than nothing, inside it. */
    double outside(final double across, final double along) {
        // its bends come on half before and half after where round ones would begin, and lie further in than those
        final double half = (Oval.STRAIGHT + Oval.EASED) / 2;
        final double within = come(Oval.EASED / 2);
        final double radius = Oval.RADIUS + 2 * within;
        final double beyond = Math.abs(across - Oval.ACROSS) - half;
        final double from = along - Oval.ALONG - radius;
        final double round = beyond <= 0 ? beyond : Math.atan2(beyond, Math.abs(from)) * radius;
        return Math.hypot(Math.max(0, beyond), from) - radius + (round <= 0 ? come(round + Oval.EASED / 2) : 2 * within
                - come(Oval.EASED / 2 - round));
    }

    /** How far in from a straight the oval is where its bend has been coming on for so far. */
    private double come(final double on) {
        return Math.pow(Math.max(0, on), 3) / (6 * Oval.RADIUS * Oval.EASED);
    }

    /** How much of its hills the land has at a spot: nothing where it is level, all of them where it is one. */
    double hills(final double across, final double along) {
        final double outside = outside(across, along);
        final double ring = share((Math.max(-INSIDE - outside, outside - OUTSIDE)) / EASED);
        return outside > 0 || along > 0 ? ring : Math.min(ring, share((Math.abs(across - WAY) - BESIDE) / EASED));
    }

    /** Whether there is tarmac at a spot, outside the field. */
    boolean paved(final double across, final double along) {
        final double outside = outside(across, along);
        return outside >= -APRON && outside <= UNDER || outside < 0 && along < 0 && Math.abs(across - WAY) <= ROAD;
    }

    /** From nought to one with no corner at either end. */
    private double share(final double of) {
        final double within = Math.clamp(of, 0, 1);
        return within * within * (3 - 2 * within);
    }
}
