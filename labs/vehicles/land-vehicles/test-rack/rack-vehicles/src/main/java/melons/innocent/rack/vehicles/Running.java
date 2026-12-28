package melons.innocent.rack.vehicles;

import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.Vehicle;
import melons.innocent.extended.running.Works;
import melons.innocent.parts.moving.Posture;
import melons.innocent.parts.moving.Spinning;
import melons.innocent.parts.moving.Turns;
import melons.innocent.powertrain.alone.PowerUnit;
import melons.innocent.rack.loads.Resting;
import melons.innocent.rack.loads.Weighed;

import java.util.List;
import java.util.Map;

/** A vehicle on the rack that runs there: it says how it goes, what drives it, and what of it
 * turns. */
public interface Running extends Moving {

    /** It but for what drives it, as figures. */
    Vehicle vehicle();

    /** What drives it: its engine and gearbox, and what is heard of them. */
    PowerUnit<?> unit();

    /** The same with {@code other} to drive it, which changes nothing else of it. */
    Running with(PowerUnit<?> other);

    /** The two put together: what makes it go. */
    default Works works() {
        return new Works(vehicle(), unit().powertrain());
    }

    /** How much air it pushes, in square metres: its drag's share of its front. */
    double air();

    /** So many {@code kilograms} loaded on it, where it carries them. */
    Weighed.Cargo laden(double kilograms);

    /** How much weight it is to get going with {@code cargo} on it, in kilograms: what it draws too, if anything. */
    default double moves(final Weighed.Cargo cargo) {
        return weighed().with(cargo).kilograms();
    }

    /** What its tyres take to roll, as a share of what they carry. An estimate, for a car's or a pickup's. */
    default double rolls() {
        return 0.012;
    }

    /** Whether its axle {@code axle}, the front one nought, is driven with {@code axles}. */
    boolean drives(int axle, Axles axles);

    /**
     * What of it turns as it is, where it stands on level ground. A wheel's shaft is called as the wheel is: "right
     * front wheel".
     */
    List<Spinning> spinning();

    /** What of it has another form as it turns, against its body, resting so and {@code turns} made. */
    Posture shafts(Resting resting, Turns turns);

    /** How fast its engine and what is behind that turn, in turns a minute, but for its wheels. */
    Map<String, Double> speeds(Turning turning);

    /**
     * What turns them.
     *
     * @param revs      how fast its engine does
     * @param fires     whether that runs
     * @param propeller how fast its propeller shafts do, those that are driven
     * @param axles     which axles are
     * @param wheels    how fast each of its wheels does, by what that is called
     */
    record Turning(double revs, boolean fires, double propeller, Axles axles, Map<String, Double> wheels) {

        public Turning {
            wheels = Map.copyOf(wheels);
        }
    }
}
