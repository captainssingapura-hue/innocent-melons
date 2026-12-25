package melons.innocent.rack.vehicles;

import melons.innocent.extended.alone.EngineRuns;
import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.Works;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Spinning;
import melons.innocent.extended.travel.Turns;
import melons.innocent.rack.loads.Resting;

import java.util.List;
import java.util.Map;

/** A vehicle on the rack that runs there: it says what makes it go, what of it turns, and how it sounds. */
public interface Running extends Moving {

    /** What makes it go. */
    Works works();

    /** Its engine: what makes it go pulls as this does, and this is what is heard of it. */
    EngineRuns<?> engine();

    /** How much air it pushes, in square metres: its drag's share of its front. */
    double air();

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
