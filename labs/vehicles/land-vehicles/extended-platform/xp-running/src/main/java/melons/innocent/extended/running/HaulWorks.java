package melons.innocent.extended.running;

import melons.innocent.powertrain.running.EngineStand;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Retarder;
import melons.innocent.powertrain.running.StandAsked;
import melons.innocent.powertrain.running.StandLoad;
import melons.innocent.powertrain.running.Stood;

import java.util.List;
import java.util.Optional;

/**
 * What makes a vehicle go whose gearbox lets go of its engine to change, or changes in any of the other ways there are:
 * its engine and its gearbox as they are on the test stand ({@link HaulStand}), and over them a lever. Out of gear, the
 * engine turns by itself and the vehicle rolls on; back is one gear more, taken the other way. In {@link Lever#M} it
 * stays in the gear it is told, so far as its engine can bear it.
 *
 * <p>The lever is heeded into park, into reverse and out of it only near a stop.
 *
 * @param motor    the engine
 * @param brake    its own brake, where it has one
 * @param gears    the gearbox
 * @param shifting when that changes
 * @param back     its gear for going back: how many times its first shaft turns to its last one's once
 * @param haul     its axles, its wheels, its brakes and what is lost on the way; what is to be moved is told each step
 */
public record HaulWorks(Motor motor, Optional<Retarder> brake, Gears gears, Shifting shifting, double back, Haul haul)
        implements MakesGo {

    private static final double MINUTE = 60 / (2 * Math.PI);
    /** As slow as this is near a stop, in metres a second. */
    private static final double CREEPING = 1.5;
    /** Rolling, it goes into the highest gear that turns the engine so many times as fast as it idles. */
    private static final double TURNS = 1.6;

    /**
     * How it is at a moment.
     *
     * @param hauled how its engine and its gearbox are, and how fast it goes, whichever way
     * @param lever  where the lever is heeded to be
     * @param behind whether it goes backward
     * @param told   the gear it was told last, in {@link Lever#M}
     * @param axles  which axles are driven
     */
    public record At(Hauled hauled, Lever lever, boolean behind, int told, Axles axles) implements Moment {

        @Override
        public Going going() {
            final Hauled.Box box = hauled.box();
            final int gear = lever.out() ? 0 : lever == Lever.R ? -1 : box.gear();
            // how long it will yet take is not known: some while, and none once it is in
            final double left = !lever.out() && box.changing() ? 0.1 : 0;
            return new Going(hauled.stood().engine(), new Going.Box(lever, gear, lever.ahead() ? box.next() : gear, left,
                    box.since(), box.locked() && !lever.out(), box.turned(), axles), way(hauled.speed()),
                    way(hauled.pushes()));
        }

        /** So much ahead, said the way it goes. */
        private double way(final double ahead) {
            return behind ? 0 - ahead : ahead;
        }

        @Override
        public double braking() {
            return hauled.stood().braking();
        }
    }

    public HaulWorks {
        if (!(back > 0)) {
            throw new IllegalArgumentException("a gear for going back: " + back);
        }
    }

    @Override
    public At parked() {
        return new At(new Hauled(), Lever.P, false, 1, Axles.REAR);
    }

    @Override
    public At stepped(final Moment was, final Driver driver, final Road road, final double seconds) {
        if (!(was instanceof final At before)) {
            throw new IllegalArgumentException("a moment of its own: " + was);
        }
        final Haul all = new Haul(haul.last(), haul.wheel(), road, haul.brakes(), haul.passes());
        final At at = heeded(before, driver, all);
        final Hauled now = at.lever().out() ? rolling(at, driver, all, seconds) : hauling(at, all).stepped(at.hauled(),
                new HaulAsked(driver.on(), driver.throttle(), driver.braking(), driver.brake(), 0,
                        at.lever() == Lever.M ? at.told() : 0), seconds);
        return new At(now, at.lever(), at.behind(), at.told(), at.axles());
    }

    private HaulStand hauling(final At at, final Haul all) {
        return new HaulStand(motor, brake, at.lever() == Lever.R ? backward() : gears, shifting, all);
    }

    /** The gearbox with nothing but its gear for going back. */
    private Gears backward() {
        final Ladder one = new Ladder(List.of(back));
        return switch (gears) {
            case final Gears.OneClutch g -> new Gears.OneClutch(one, g.clutch(), g.moves(), g.closes(), g.waits());
            case final Gears.TwoClutches g -> new Gears.TwoClutches(one, g.clutch(), g.crosses());
            case final Gears.Automatic g -> new Gears.Automatic(one, g.converter(), g.crosses());
        };
    }

    /** The lever where it can be heeded, and the gear told. */
    private At heeded(final At was, final Driver driver, final Haul all) {
        final boolean slow = was.hauled().speed() < CREEPING;
        final Lever to = driver.lever();
        final boolean way = to == Lever.N || to.ahead() && !was.behind() || to == Lever.R && was.behind();
        if (to == was.lever() || !slow && !way) {
            return new At(was.hauled(), was.lever(), was.behind(), told(was, driver), driver.axles());
        }
        if (to.ahead() && was.lever().ahead()) {
            return new At(was.hauled(), to, was.behind(), was.hauled().box().next(), driver.axles());
        }
        final Hauled had = was.hauled();
        final int gear = to.ahead() && !was.behind() ? fitting(had.speed(), all) : 1;
        final boolean behind = to == Lever.R || !to.ahead() && was.behind();
        // from the one way to the other it stops first
        final double speed = behind == was.behind() ? had.speed() : 0;
        return new At(new Hauled(had.stood(), new Hauled.Box(gear, gear, Hauled.Stage.IN, 0, 0, false, 0), speed, 0), to,
                behind, gear, driver.axles());
    }

    private int told(final At was, final Driver driver) {
        return was.lever() != Lever.M ? was.hauled().box().next()
                : Math.clamp(was.told() + driver.asked(), 1, gears.ladder().top());
    }

    /** The gear for the speed it goes at already. */
    private int fitting(final double speed, final Haul all) {
        int gear = gears.ladder().top();
        while (gear > 1 && all.turned(speed, gears.ladder().ratio(gear)) < TURNS * motor.idle()) {
            gear--;
        }
        return gear;
    }

    /** The engine by itself, and the vehicle rolling on; or, parked, held. */
    private Hauled rolling(final At at, final Driver driver, final Haul all, final double seconds) {
        final Stood engine = new EngineStand(motor, brake).stepped(at.hauled().stood(), new StandAsked(driver.on(),
                driver.throttle(), driver.braking(), new StandLoad()), seconds);
        final HaulAsked held = new HaulAsked(driver.on(), 0, 0, at.lever() == Lever.P ? 1 : driver.brake(), 0);
        final double speed = all.moved(held, at.hauled().speed(), 0, all.road().mass(), seconds);
        return new Hauled(engine, new Hauled.Box(), speed, 0);
    }

    @Override
    public double wheels(final double speed) {
        return speed / haul.wheel() * MINUTE;
    }

    @Override
    public double propeller(final double speed) {
        return wheels(speed) * haul.last();
    }
}
