package melons.innocent.vehicles.driven;

import melons.innocent.core.offroad.Drivetrain;
import melons.innocent.powertrain.gearing.HaulAsked;
import melons.innocent.powertrain.gearing.HaulStand;
import melons.innocent.powertrain.gearing.Hauled;
import melons.innocent.powertrain.running.EngineNow;
import melons.innocent.powertrain.running.EngineStand;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.StandAsked;
import melons.innocent.powertrain.running.StandLoad;
import melons.innocent.powertrain.running.Stood;

/**
 * An engine and its gears driving a vehicle, at a moment: the powertrain lab's own stepping, its clutch, its revs and
 * its changes of gear, turning the wheels and feeling them. Its gearbox changes by itself. Whoever drives puts it out
 * of gear standing with the pedal up; into the gear for going back only near a stop, but into first however it rolls
 * back, its clutch slipping till that is caught.
 *
 * @param behind   the engine and the gears
 * @param hauled   how they are
 * @param backward whether it is in the gear for going back
 */
public record Hauling(Behind behind, Hauled hauled, boolean backward) implements Drivetrain {

    /** As slow as the one is standing, and as the other near a stop, in metres a second. */
    private static final double STANDS = 0.3;
    private static final double CREEPS = 1.5;

    /** Standing, its engine idling. */
    public Hauling(final Behind behind) {
        this(behind, new Hauled(new Stood(new EngineNow(behind.ahead().motor().idle(), true, 0, 0, 0, 0), 0, 0, 0, 0)),
                false);
    }

    @Override
    public Given turned(final Rims rims, final double drive, final double seconds) {
        final boolean other = drive > 0 && backward || drive < 0 && !backward;
        if (other && (drive > 0 || rims.speed() < CREEPS)) {
            return new Hauling(behind, new Hauled(hauled.stood()), !backward).turned(rims, drive, seconds);
        }
        final double throttle = other ? 0 : Math.abs(drive);
        final int way = backward ? -1 : 1;
        final double speed = way * rims.speed();
        if (throttle <= 0 && Math.abs(speed) < STANDS) {
            return new Given(new Hauling(behind, new Hauled(idling(seconds)), backward), 0);
        }
        final double turns = behind.last() / behind.wheel();
        final HaulStand stand = behind.turning(new Rim(rims, way, turns, behind.passes(), given(speed, turns),
                behind.hardest()),
                backward);
        final Hauled next = stand.stepped(new Hauled(hauled.stood(), hauled.box(), speed, hauled.pushes()),
                new HaulAsked(true, throttle, 0), seconds);
        // what turned them so much faster, against all that held them back
        final double turned = rims.heavy() * (next.speed() - speed) / seconds + way * rims.held() + rims.slows() * Math
                .signum(next.speed() == 0 ? speed : next.speed());
        return new Given(new Hauling(behind, next, backward), way * turned);
    }

    private Stood idling(final double seconds) {
        return new EngineStand(behind.ahead().motor(), behind.ahead().brake()).stepped(hauled.stood(), new StandAsked(
                true, 0, 0, new StandLoad()), seconds);
    }

    /** How much of what its engine could give it is let: no more than its driver dares, and none past its fastest. */
    private double given(final double speed, final double turns) {
        final Motor motor = behind.ahead().motor();
        final double ratio = (backward ? behind.back() : behind.ahead()).gears().ladder().ratio(hauled.box().gear());
        final double most = motor.pulling().pull(hauled.stood().engine().revs()) * ratio * turns * behind.passes();
        return Math.min(1, behind.hardest() / most) * Math.clamp(behind.fastest() - speed, 0, 1);
    }

    @Override
    public double rpm() {
        return hauled.stood().engine().revs();
    }

    @Override
    public String gear() {
        return backward ? "R" : String.valueOf(hauled.box().gear());
    }
}
