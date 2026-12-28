package melons.innocent.glm.enginebench;

import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.Going;
import melons.innocent.extended.running.Lever;
import melons.innocent.extended.running.Moment;
import melons.innocent.extended.running.Road;
import melons.innocent.extended.running.Works;
import melons.innocent.glm.drive.Cruise;
import melons.innocent.glm.drive.Driven;
import melons.innocent.glm.drive.Driver;

/**
 * A truck on a level road, driven by the keys the bench's cars are: its engine, its torque converter and its automatic
 * gearbox as its own figures have them. In automatic it changes by itself, and creeps if it is let; in manual at the
 * driver's word, and down out of first into neutral, where its engine revs free; up, or the throttle in automatic,
 * takes a gear again.
 */
final class TruckDriven implements Driven {

    /** How long it is let start and settle, how finely that is stepped, and the longest step it takes at once. */
    private static final double STARTS = 2;
    private static final double STEP = 1.0 / 120;
    private static final double LONGEST = 0.1;

    private final Works works;
    private final Road road;
    private final Cruise cruise = new Cruise();
    private Moment moment = new Moment();
    private Going going = new Going();
    private boolean auto = true;
    private boolean neutral;

    /** {@code works} on {@code road}, its engine started and idling. */
    TruckDriven(final Works works, final Road road) {
        this.works = works;
        this.road = road;
        for (int k = 0; k < STARTS / STEP; k++) {
            moment = works.stepped(moment, told(0, 1, Lever.P, 0), road, STEP);
        }
        going = moment.going();
    }

    /** {@code seconds} on, driven as {@code driver} drives. */
    void step(final Driver driver, final double seconds) {
        if (driver.switched()) {
            auto = !auto;
        }
        final double throttle = cruise.throttle(driver, kmh(), seconds);
        int asked = auto ? 0 : driver.up() ? 1 : driver.down() ? -1 : 0;
        if (neutral && (driver.up() || auto && throttle > 0.1)) {
            neutral = false;
            asked = 0;
        } else if (asked < 0 && going.box().gear() <= 1 && !going.box().changing()) {
            neutral = true;
        }
        moment = works.stepped(moment, told(throttle, driver.brake(), neutral ? Lever.N : auto ? Lever.D : Lever.M,
                asked), road, Math.min(seconds, LONGEST));
        going = moment.going();
    }

    private melons.innocent.extended.running.Driver told(final double throttle, final double brake, final Lever lever,
                                                         final int asked) {
        return new melons.innocent.extended.running.Driver(true, throttle, brake, lever, asked, Axles.REAR);
    }

    @Override
    public double rpm() {
        return Math.max(0, going.engine().revs());
    }

    @Override
    public double idle() {
        return works.through().motor().idle();
    }

    @Override
    public double redline() {
        return works.through().motor().limit();
    }

    @Override
    public double kmh() {
        return going.kmh();
    }

    @Override
    public String gear() {
        return going.box().shown();
    }

    @Override
    public boolean automatic() {
        return auto;
    }

    @Override
    public double cruise() {
        return cruise.speed();
    }

    @Override
    public double firing() {
        return Math.clamp(going.engine().fuel(), 0, 1);
    }

    @Override
    public double load() {
        return Math.clamp(going.engine().works(), 0, 1);
    }
}
