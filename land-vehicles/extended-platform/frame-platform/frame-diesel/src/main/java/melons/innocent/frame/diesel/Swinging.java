package melons.innocent.frame.diesel;

import melons.innocent.vehiclelab.forms.Spot;

/**
 * How a rocker and its camshaft lie and how the rocker swings, seen along the engine: out from the cylinders' middle,
 * and up from the head's face. Its nose lies on the flat top of a bridge, which goes straight down with two valves; it
 * is as far over its shaft with them shut as under it with them wide open, so it slides as little as may be. Its roller
 * is over a camshaft that lies square to its arm.
 *
 * @param figures what the top of the engine is made to
 * @param in      an inlet's, or an exhaust's
 */
record Swinging(TopFigures figures, boolean in) {

    /** Where its shaft's middle is: the same for both, though one lifts its valves a little farther. */
    Spot pivot() {
        final double most = figures.inlet().times().most();
        final TopFigures.Rockers r = figures.rockers();
        final double level = (1 + Math.sqrt(1 - Math.pow(most / 2 / r.toward(), 2))) / 2;
        return new Spot(figures.valves().out() + r.toward() * level, figures.valves().top() + r.nose() - most / 2);
    }

    /** Where the middle of its nose is, its valves lifted {@code lift}. */
    Spot nose(final double lift) {
        final Spot p = pivot();
        final double a = over(lift);
        final double arm = figures.rockers().toward();
        return new Spot(p.u() - arm * Math.cos(a), p.v() + arm * Math.sin(a));
    }

    /** Where the middle of its roller is, its valves lifted {@code lift}. */
    Spot roller(final double lift) {
        final Spot p = pivot();
        final double a = turned(lift) - Math.toRadians(figures.rockers().down());
        final double arm = figures.rockers().away();
        return new Spot(p.u() + arm * Math.cos(a), p.v() + arm * Math.sin(a));
    }

    /** Where its camshaft's middle is. */
    Spot cam() {
        final Spot at = roller(0);
        final double down = Math.toRadians(figures.rockers().down());
        final double off = figures.cams().base() + figures.rockers().roller();
        return new Spot(at.u() - off * Math.sin(down), at.v() - off * Math.cos(down));
    }

    /** How far it has turned, in radians, its nose down, its valves lifted {@code lift}. */
    double turned(final double lift) {
        return over(0) - over(lift);
    }

    /** How far over level its nose is from its shaft, in radians. */
    private double over(final double lift) {
        final double up = figures.valves().top() + figures.rockers().nose() - pivot().v() - lift;
        return Math.asin(up / figures.rockers().toward());
    }
}
