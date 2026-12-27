package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * How a pushrod engine's cylinder head is laid out, in a cylinder's own frame as {@link HeadFigures} has it: across,
 * toward the V; up the bore from its deck; along the bank from its middle. Two valves to a cylinder in a row along the
 * bank, an inlet and an exhaust, just apart, as far from the bore's wall one as the other, both leaning toward the V;
 * the chamber's roof one plane square to them, a wedge, deeper on the outer side where the plug is, as deep as makes it
 * hold what the figures say. The first bank's inlets are ahead of its exhausts and the second's behind, as one casting
 * turned round has them. The inlets come in from the V, between the pushrods; the exhausts go out the other side.
 *
 * @param figures the engine's figures
 * @param pushrod what else a pushrod engine's are
 */
record PushrodHead(EngineFigures figures, PushrodFigures pushrod) implements Roofed {
    /** How far two valves' heads are apart; the least the chamber is deep, at its shallow side. */
    private static final double GAP = 0.075;
    private static final double LEAST = 0.05;
    /** How long a valve is, and how far under its tip its spring's seat is. */
    static final double STEM = 11.8;
    static final double SEATED = 5.7;
    /** How high over the deck its walls stand, its top deck, and its ports come out. */
    static final double HIGH = 7.8;
    static final double TOP = 6.4;
    static final double INLET = 4.1;
    static final double EXHAUST = 3.6;
    /** How far past its bores it reaches outward, and past its lifters' line toward the V. */
    private static final double OUTER = 2.04;
    private static final double INNER = 0.55;
    /** How far round its ports are: an inlet's as wide as goes between two pushrods. */
    private static final double INLET_PORT = 1.65;
    private static final double EXHAUST_PORT = 1.55;

    @Override
    public double radius() {
        return figures.bore() / 2;
    }

    @Override
    public double ridge() {
        return pushrod.chamber() / (Math.PI * radius() * radius()) - LEAST / 10;
    }

    @Override
    public double roof(final double u) {
        return Math.max(LEAST, ridge() - u * Math.tan(angle()));
    }

    /** How far its valves lean toward the V, in radians. */
    double angle() {
        return Math.toRadians(pushrod.valves().angle());
    }

    /** The way up a valve's stem, across and up. */
    Vec3 axis() {
        return new Vec3(Math.sin(angle()), Math.cos(angle()), 0);
    }

    /** How far along bank {@code bank} from its cylinder's middle a valve is, an inlet or an exhaust. */
    double along(final int bank, final boolean inlet) {
        final double wide = pushrod.valve(true) + pushrod.valve(false) + GAP;
        final double margin = (figures.bore() - wide) / 2;
        final double off = radius() - margin - pushrod.valve(inlet) / 2;
        return (inlet == (bank == 0) ? -1 : 1) * off;
    }

    /** Where a valve's seat is in its cylinder's frame. */
    Vec3 seat(final int bank, final boolean inlet) {
        return new Vec3(0, ridge(), along(bank, inlet));
    }

    /** How far across from the bores' axis the lifters' line is, through the camshaft's axis. */
    double lifters() {
        return pushrod.camshaft() * Math.sin(Math.toRadians(figures.vee() / 2));
    }

    /** How far over the deck the camshaft's axis is: under it, so less than nought. */
    double camshaft() {
        return pushrod.camshaft() * Math.cos(Math.toRadians(figures.vee() / 2)) - figures.deck();
    }

    /** How far across from the bores' axis its side is, toward the V or the outer one. */
    double side(final boolean inlet) {
        return inlet ? lifters() + INNER : radius() + OUTER;
    }

    /** How far round a port is. */
    double port(final boolean inlet) {
        return inlet ? INLET_PORT : EXHAUST_PORT;
    }

    /** Where bank {@code bank}'s cylinder's port comes out of its side: an inlet's between its two pushrods. */
    Vec3 out(final int bank, final boolean inlet) {
        final double z = inlet ? (along(bank, true) + along(bank, false)) / 2 : along(bank, false);
        return inlet ? new Vec3(side(true), INLET, z) : new Vec3(-side(false), EXHAUST, z);
    }

    /** Where {@code local}, in bank {@code bank}'s cylinder {@code k}'s frame, is in the block's. */
    Vec3 at(final int bank, final int k, final Vec3 local) {
        return new HeadFigures(figures).at(bank, k, local);
    }

    /** The way {@code local} points, in bank {@code bank}'s frame, in the block's. */
    Vec3 way(final int bank, final Vec3 local) {
        return new HeadFigures(figures).way(bank, local);
    }

    /** Where along the crank bank {@code bank}'s front and rear are. */
    double front(final int bank) {
        return new HeadFigures(figures).front(bank);
    }

    double rear(final int bank) {
        return new HeadFigures(figures).rear(bank);
    }
}
