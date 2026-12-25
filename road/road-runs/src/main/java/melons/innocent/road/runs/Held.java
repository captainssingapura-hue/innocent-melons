package melons.innocent.road.runs;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.standard.ski.SkiRun;
import melons.innocent.road.standard.ski.SkiStandard;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A run's line on the ground held to the class it is built to: steeper over any stretch of it than its class may be,
 * too gentle from top to foot for a skier to keep going, or climbing on the way down. A line that only wants grading,
 * where the land under it is rough, is not told from one that is laid in the wrong place: both are said.
 *
 * @param asked the class it is built to
 */
public record Held(SkiRun asked) implements StatelessFunctionalObject {

    /** Over how many metres its steepest is taken, so one rough place of the land's is not a run's whole slope. */
    private static final double SPAN = 60;
    /** How much it may climb in all before it is said to. */
    private static final double CLIMBS = 3;

    /** What is wrong with a line surveyed so, each said; nothing if it keeps to its class. */
    public List<String> problems(final Survey survey) {
        final SkiStandard standard = new SkiStandard();
        final List<String> problems = new ArrayList<>();
        final double ceiling = standard.rules(asked).falls().steepest();
        if (survey.steepest(SPAN) > ceiling) {
            problems.add(String.format(Locale.ROOT, "falls %.0f%% over its steepest %.0f m, and its class may fall"
                    + " %.0f%%", survey.steepest(SPAN), SPAN, ceiling));
        }
        if (survey.falls() < standard.least(asked)) {
            problems.add(String.format(Locale.ROOT, "falls %.1f%% from top to foot, and its class wants %.0f%% at"
                    + " least", survey.falls(), standard.least(asked)));
        }
        if (survey.climbs() > CLIMBS) {
            problems.add(String.format(Locale.ROOT, "climbs %.0f m on its way down", survey.climbs()));
        }
        return List.copyOf(problems);
    }
}
