package melons.innocent.extended.running;

import melons.innocent.powertrain.gearing.HaulAsked;
import melons.innocent.powertrain.gearing.HaulStand;
import melons.innocent.powertrain.gearing.Hauled;
import melons.innocent.powertrain.gearing.Ladder;
import melons.innocent.powertrain.gearing.Powertrain;
import melons.innocent.powertrain.running.Stood;

/**
 * A vehicle and what drives it, put together, and over them a lever: any vehicle, and any engine with any gearbox that
 * can take it. Neither knows the other; all that joins them is here. Out of gear, the engine turns by itself and the
 * vehicle rolls on; back is one gear, taken the other way. In {@link Lever#M} it stays in the gear it is told, so far
 * as its engine can bear it.
 *
 * <p>The lever is heeded into park, into reverse and out of it only near a stop, and so is the transfer case into its
 * low gears and out of them. An engine that stands is started only out of gear.
 *
 * @param vehicle the vehicle; what it is to move is told each step
 * @param through what drives it
 */
public record Works(Vehicle vehicle, Powertrain through) {

    /** As slow as this is near a stop, in metres a second. */
    private static final double CREEPING = 1.5;
    /** Rolling, it goes into the highest gear that turns the engine so many times as fast as it idles. */
    private static final double TURNS = 1.6;

    /** Parked, its engine off. */
    public Moment parked() {
        return new Moment();
    }

    /** {@code seconds} on from {@code was}, driven as {@code driver} does, with {@code road} to move. */
    public Moment stepped(final Moment was, final Driver driver, final Road road, final double seconds) {
        return stepped(was, driver, vehicle.on(road), 0, seconds);
    }

    /** The same with its own road to move, which rises {@code slope} metres in each metre it goes. */
    public Moment stepped(final Moment was, final Driver driver, final double slope, final double seconds) {
        return stepped(was, driver, vehicle, slope, seconds);
    }

    private Moment stepped(final Moment was, final Driver driver, final Vehicle all, final double slope,
                           final double seconds) {
        final Moment at = heeded(was, driver, all);
        final Hauled now = at.lever().out() ? rolling(at, driver, all, slope, seconds)
                : stand(at, driver, all, slope).stepped(at.hauled(), new HaulAsked(driver.on()
                && at.hauled().stood().engine().fires(), driver.throttle(),
                driver.braking(), at.lever() == Lever.M ? at.told() : 0), seconds);
        return new Moment(now, at.lever(), at.behind(), at.told(), at.axles());
    }

    private HaulStand stand(final Moment at, final Driver driver, final Vehicle all, final double slope) {
        final Haul load = all.behind(through.box(), at.axles(), driver.brake(), slope);
        return at.lever() == Lever.R ? through.back(load) : through.ahead(load);
    }

    /** The lever and the transfer case's where they can be heeded, and the gear told. */
    private Moment heeded(final Moment was, final Driver driver, final Vehicle all) {
        final boolean slow = was.hauled().speed() < CREEPING;
        final Axles axles = slow || driver.axles() != Axles.LOW && was.axles() != Axles.LOW ? driver.axles()
                : was.axles();
        final Lever to = driver.lever();
        final boolean way = to == Lever.N || to.ahead() && !was.behind() || to == Lever.R && was.behind();
        if (to == was.lever() || !slow && !way) {
            return new Moment(was.hauled(), was.lever(), was.behind(), told(was, driver), axles);
        }
        if (to.ahead() && was.lever().ahead()) {
            return new Moment(was.hauled(), to, was.behind(), was.hauled().box().next(), axles);
        }
        final Hauled had = was.hauled();
        final int gear = to.ahead() && !was.behind() ? fitting(had.speed(), all.behind(through.box(), axles, 0, 0)) : 1;
        final boolean behind = to == Lever.R || !to.ahead() && was.behind();
        // from the one way to the other it stops first
        final double speed = behind == was.behind() ? had.speed() : 0;
        return new Moment(new Hauled(had.stood(), new Hauled.Box(gear, gear, Hauled.Stage.IN, 0, 0, false, 0), speed,
                0), to, behind, gear, axles);
    }

    private int told(final Moment was, final Driver driver) {
        return was.lever() != Lever.M ? was.hauled().box().next()
                : Math.clamp(was.told() + driver.asked(), 1, ladder().top());
    }

    /** The gear for the speed it goes at already. */
    private int fitting(final double speed, final Haul load) {
        int gear = ladder().top();
        while (gear > 1 && load.turned(speed, ladder().ratio(gear)) < TURNS * through.motor().idle()) {
            gear--;
        }
        return gear;
    }

    private Ladder ladder() {
        return through.box().gears().ladder();
    }

    /** The engine by itself, and the vehicle rolling on; or, parked, held. */
    private Hauled rolling(final Moment at, final Driver driver, final Vehicle all, final double slope,
                           final double seconds) {
        final Stood engine = through.alone(at.hauled().stood(), new HaulAsked(driver.on(), driver.throttle(),
                driver.braking()), seconds);
        final Haul load = all.behind(through.box(), at.axles(), at.lever() == Lever.P ? 1 : driver.brake(), slope);
        return new Hauled(engine, new Hauled.Box(), load.moved(at.hauled().speed(), 0, load.heavy(), seconds), 0);
    }

    /** How fast its wheels turn at {@code speed}, in turns a minute; less than nought going backward. */
    public double wheels(final double speed) {
        return vehicle.wheels(speed);
    }

    /** How fast its propeller shafts turn then. */
    public double propeller(final double speed) {
        return wheels(speed) * vehicle.last(through.box());
    }
}
