package melons.innocent.powertrain.petrol;

import melons.innocent.parts.forms.Spot;

/**
 * How a pushrod engine's valve is worked, in the plane square to the crank, across and up in its cylinder's frame: a
 * lifter up and down in line with the bore, on a roller on the camshaft's lobe; a pushrod from the lifter's cup to the
 * rocker's; the rocker swinging on its pivot, its nose on the valve's tip. The rocker's arms are as long, one to the
 * other, as its figures say, and each lies half its swing one side of square to what it pushes with the valve shut and
 * half the other with it wide open, so its nose slides as little as may be across the tip. How far the lifter is up for
 * a valve lifted so far is worked back from there, so the valve does what its timing says and the lobe is cut to it.
 *
 * @param head  how the head is laid out
 * @param inlet an inlet's, or an exhaust's
 */
record RockerLine(PushrodHead head, boolean inlet) {
    /** How long the rocker's arm to its valve is; how far round its nose is. */
    private static final double ARM = 4.0;
    static final double NOSE = 0.55;
    /** How far round a lifter's roller is; how far its cup is over the roller's middle. */
    static final double ROLLER = 0.95;
    static final double CUP = 5.1;
    /** How far round a lobe is with its valve shut, of the camshaft's journal. */
    private static final double BASE = 0.68;

    /** How far round a lobe is with its valve shut. */
    double base() {
        return head.pushrod().journals().camshaft() * BASE;
    }

    /** Where the rocker's nose is, the valve lifted {@code lift}. */
    Spot nose(final double lift) {
        final double a = swing() - turned(lift);
        final Spot p = pivot();
        return new Spot(p.u() - ARM * (Math.cos(a) * cos() - Math.sin(a) * sin()),
                p.v() + ARM * (Math.cos(a) * sin() + Math.sin(a) * cos()));
    }

    /** Where the rocker's pivot is. */
    Spot pivot() {
        final double along = PushrodHead.STEM + NOSE;
        final double u = along * sin();
        final double v = head.ridge() + along * cos();
        return new Spot(u + ARM * (Math.cos(swing()) * cos() - Math.sin(swing()) * sin()),
                v - ARM * (Math.cos(swing()) * sin() + Math.sin(swing()) * cos()));
    }

    /** Where the pushrod's top is in the rocker's cup, the valve lifted {@code lift}. */
    Spot top(final double lift) {
        final double a = turned(lift) - swing();
        final double arm = ARM / head.pushrod().valves().rocker();
        final Spot p = pivot();
        return new Spot(p.u() + arm * Math.cos(a), p.v() + arm * Math.sin(a));
    }

    /** Where the pushrod's foot is in the lifter's cup, the valve lifted {@code lift}. */
    Spot foot(final double lift) {
        final Spot top = top(lift);
        final double across = top.u() - head.lifters();
        return new Spot(head.lifters(), top.v() - Math.sqrt(length() * length() - across * across));
    }

    /** How long the pushrod is, between its two cups. */
    double length() {
        final Spot top = top(0);
        return Math.hypot(top.u() - head.lifters(), top.v() - cup());
    }

    /** How far up the lifter is, the valve lifted {@code lift}. */
    double raised(final double lift) {
        return foot(lift).v() - cup();
    }

    /** How far the rocker has turned, in radians, its nose down, the valve lifted {@code lift}. */
    double turned(final double lift) {
        return swing() - Math.asin(Math.sin(swing()) - lift / ARM);
    }

    /** Half as far as it turns with its valve lifted the most: as far as its arm is from square with it shut. */
    private double swing() {
        return Math.asin(head.pushrod().most(inlet) / (2 * ARM));
    }

    /** How high the lifter's cup is with its valve shut. */
    private double cup() {
        return head.camshaft() + base() + ROLLER + CUP;
    }

    private double sin() {
        return Math.sin(head.angle());
    }

    private double cos() {
        return Math.cos(head.angle());
    }
}
