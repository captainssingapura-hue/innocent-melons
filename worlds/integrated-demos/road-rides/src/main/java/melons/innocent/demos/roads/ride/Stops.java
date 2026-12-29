package melons.innocent.demos.roads.ride;

import java.util.Locale;
import java.util.Optional;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Rough;

/**
 * How a car stops: how far it goes from where its brake is put on until it stands, the brake held all the while. One
 * begun slower than a run is none, and so is one given up.
 *
 * @param braking where the brake was put on, while it is on and the car still goes
 * @param last    the last time it stopped so
 */
record Stops(Optional<Begun> braking, Optional<Stop> last) {

    /** How fast a car goes at least for its stopping to be told, and how slow it is standing, in metres a second. */
    private static final double RUNS = 5;
    private static final double STANDS = 0.3;

    /** Where a brake was put on, and how fast the car went there. */
    record Begun(Spot at, double speed) {
    }

    /** From how fast a car stopped, in metres a second, and in how many metres. */
    record Stop(double speed, double within) {
    }

    /** None yet. */
    Stops() {
        this(Optional.empty(), Optional.empty());
    }

    /** After a step that leaves the car as {@code car}. */
    Stops stepped(final Rough car) {
        final double speed = car.moves().goes().length();
        final boolean on = car.asked().brake() > 0 || car.asked().handbrake() > 0;
        if (braking.isPresent() && speed < STANDS) {
            final Begun begun = braking.get();
            return new Stops(Optional.empty(), Optional.of(new Stop(begun.speed(), car.nought().minus(begun.at())
                    .length())));
        }
        if (!on) {
            return new Stops(Optional.empty(), last);
        }
        return braking.isPresent() || speed < RUNS ? this : new Stops(Optional.of(new Begun(car.nought(), speed)),
                last);
    }

    /** The last one, in a line. */
    String said() {
        return last.map(stop -> String.format(Locale.ROOT, "Last stop: from %.0f km/h in %.1f m", stop.speed() * 3.6,
                stop.within())).orElse("Last stop: none yet");
    }
}
