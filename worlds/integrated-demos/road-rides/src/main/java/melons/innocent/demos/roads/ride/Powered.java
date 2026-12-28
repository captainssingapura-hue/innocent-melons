package melons.innocent.demos.roads.ride;

import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Pulled;
import melons.innocent.core.driving.Told;
import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.Driver;
import melons.innocent.extended.running.Lever;
import melons.innocent.extended.running.Moment;
import melons.innocent.extended.running.Works;

/**
 * Any vehicle with any engine and gearbox ({@link Works}) behind the driving engines' contract, stepped as a value. It
 * is told how fast it goes, by the engine that moves it, and gives how hard it pulls for that, its brakes being that
 * engine's and not its own; so its speed is never its own to keep.
 *
 * <p>Whoever drives puts it out of gear standing with the pedal up, so it does not creep, and in again to move off. Its
 * gearbox changes by itself until a gear is asked, and only as it is asked from then on. It is not told of the hill it
 * is on; as a real gearbox does, it reckons that from how much less speed it gathers than it should
 * ({@link Climbing}), so that it holds a gear up a climb that it could not keep the next one on.
 *
 * @param works    the vehicle and what drives it
 * @param moment   how they are, as they were left
 * @param climbing what it reckons of the hill
 * @param auto     whether its gearbox changes by itself
 */
public record Powered(Works works, Moment moment, Climbing climbing, boolean auto) implements Drive {

    /** Under this speed it stands, in metres a second. */
    private static final double STANDS = 0.3;
    /** How long its engine has been running when it is set down, in steps of so many a second. */
    private static final int RUNNING = 360;
    private static final int STEPS = 120;

    /** {@code works} standing, the engine idling, its gearbox changing by itself. */
    public Powered(final Works works) {
        this(works, new Powered(works, works.parked(), new Climbing(), true).idling(), new Climbing(), true);
    }

    private Moment idling() {
        Moment now = moment;
        for (int k = 0; k < RUNNING; k++) {
            now = works.stepped(now, new Driver(true, 0, 0, Lever.N, 0, Axles.REAR), 0, 1.0 / STEPS);
        }
        return now;
    }

    @Override
    public Pulled pulled(final double speed, final Told told, final double seconds) {
        final Climbing hill = climbing.seen(speed, seconds);
        final boolean changes = auto && told.gear() == 0;
        final boolean stands = speed < STANDS && told.throttle() <= 0;
        final Lever lever = stands ? Lever.N : changes ? Lever.D : Lever.M;
        final Driver driver = new Driver(true, told.throttle(), 0, lever, told.gear(), Axles.REAR);
        final Moment next = works.stepped(held(lever).at(speed), driver, hill.slope(), seconds);
        final double pull = (next.hauled().speed() - speed) / seconds + hill.back();
        return new Pulled(new Powered(works, next, hill.given(speed, pull, told), changes), pull);
    }

    /** As it was left; its gears its driver's from now on, in the one it is in, where the {@code lever} is so put. */
    private Moment held(final Lever lever) {
        return lever != Lever.M || moment.lever() != Lever.D ? moment : new Moment(moment.hauled(), Lever.M,
                moment.behind(), moment.hauled().box().next(), moment.axles());
    }

    @Override
    public double rpm() {
        return moment.hauled().stood().engine().revs();
    }

    @Override
    public String gear() {
        return moment.going().box().shown();
    }
}
