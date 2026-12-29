package melons.innocent.demos.roads.ride;

import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Driven;
import melons.innocent.core.driving.Facts;
import melons.innocent.core.driving.Going;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.driving.Told;
import melons.innocent.core.offroad.Rough;

/**
 * A car off the road as its sound knows it: its own engine and gearbox, as the off-road engine has them turning its
 * wheels ({@link WheelsTurned}). Where that knows of none, those it is said to have, turning as fast as its driven
 * wheels have them turn; these pull nothing, and are only heard and read.
 *
 * @param going where it is, as every machine says it
 * @param drive its engine and gearbox
 */
record Running(Going going, Drive drive) implements Driven {

    private static final double CM = 100;

    /** Of {@code now}, its engine idling. */
    Running(final Rough now, final Drive drive) {
        this(new Going(now.nought().times(CM), 0, now.moves().goes().length() * CM, 0), drive);
    }

    /** A tick of {@code seconds} on, the car then being as {@code now}. */
    Running stepped(final Rough now, final double seconds) {
        final double throttle = Math.abs(now.asked().drive());
        final double fast = Math.abs(now.wheeling());
        return new Running(new Going(now.nought().times(CM), Math.toDegrees(Math.atan2(now.ahead().across(), now.ahead()
                .along())), now.moves().goes().length() * CM, going.rolled() + fast * seconds * CM),
                        now.through().<Drive>map( WheelsTurned::new).orElseGet(() -> drive.pulled(fast, new
                                Told(throttle, 0, 0), seconds).drive()));
    }

    /** It is on no road, so none lies any way. */
    @Override
    public Lie lie() {
        return new Lie(0, 0, 0, 0, 0, 0, 0, 1, 1);
    }

    @Override
    public Facts facts() {
        return new Facts();
    }
}
