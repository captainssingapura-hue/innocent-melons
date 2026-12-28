package melons.innocent.extended.running;

import melons.innocent.powertrain.gearing.Hauled;

/**
 * What makes a vehicle go, at a moment, with whatever it must remember of itself to go on from there.
 *
 * @param hauled how its engine and its gearbox are, and how fast it goes, whichever way
 * @param lever  where the lever is heeded to be
 * @param behind whether it goes backward
 * @param told   the gear it was told last, in {@link Lever#M}
 * @param axles  which axles are driven
 */
public record Moment(Hauled hauled, Lever lever, boolean behind, int told, Axles axles) {

    /** How long a change of gear is said to take yet: how long it will is not known, but some while. */
    private static final double SOME = 0.1;

    /** Parked, its engine off. */
    public Moment() {
        this(new Hauled(), Lever.P, false, 1, Axles.REAR);
    }

    /** The same going at {@code speed}, the way it goes: where something else says how fast that is. */
    public Moment at(final double speed) {
        return new Moment(new Hauled(hauled.stood(), hauled.box(), speed, hauled.pushes()), lever, behind, told, axles);
    }

    /** How it goes, as anything that looks at it is told. */
    public Going going() {
        final Hauled.Box box = hauled.box();
        final int gear = lever.out() ? 0 : lever == Lever.R ? -1 : box.gear();
        final double left = !lever.out() && box.changing() ? SOME : 0;
        return new Going(hauled.stood().engine(), new Going.Box(lever, gear, lever.ahead() ? box.next() : gear, left,
                box.since(), box.locked() && !lever.out(), box.turned(), axles), way(hauled.speed()),
                way(hauled.pushes()));
    }

    /** So much ahead, said the way it goes. */
    private double way(final double ahead) {
        return behind ? 0 - ahead : ahead;
    }

    /** In how many of its engine's cylinders that one's own brake is on, a share of one. */
    public double braking() {
        return hauled.stood().braking();
    }
}
