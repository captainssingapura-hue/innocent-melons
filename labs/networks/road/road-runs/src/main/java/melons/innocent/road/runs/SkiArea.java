package melons.innocent.road.runs;

import com.example.fxsuite.math.graph.Directed;
import com.example.fxsuite.math.graph.Graph;
import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.standard.ski.SkiRun;
import melons.innocent.road.standard.ski.SkiStandard;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * A ski area as it is designed, before any of it is laid on land: a graph whose vertices are its joints and whose
 * edges are its stretches, each skied down; its named runs, each a path over stretches; and its lifts. A stretch is
 * built to the easiest class of the runs that go along it, so whoever is let onto a run can ski every stretch of it.
 *
 * @param name      what it is called
 * @param joints    its joints
 * @param stretches its stretches
 * @param runs      its runs
 * @param lifts     its lifts
 */
public record SkiArea(String name, List<Joint> joints, List<Stretch> stretches, List<Run> runs, List<Lift> lifts)
        implements Scalar {

    public SkiArea {
        joints = List.copyOf(joints);
        stretches = List.copyOf(stretches);
        runs = List.copyOf(runs);
        lifts = List.copyOf(lifts);
    }

    /** The joint called {@code name}. */
    public Optional<Joint> joint(final String name) {
        return joints.stream().filter(joint -> joint.name().equals(name)).findFirst();
    }

    /** The stretch called {@code name}. */
    public Optional<Stretch> stretch(final String name) {
        return stretches.stream().filter(stretch -> stretch.name().equals(name)).findFirst();
    }

    /** The runs that go along the stretch called {@code stretch}, as listed. */
    public List<Run> along(final String stretch) {
        return runs.stream().filter(run -> run.stretches().contains(stretch)).toList();
    }

    /**
     * The class the stretch called {@code stretch} is built to: the easiest of the runs' that go along it, which is
     * the one that may be least steep; nothing if no run goes along it.
     */
    public Optional<SkiRun> asked(final String stretch) {
        final SkiStandard standard = new SkiStandard();
        return along(stretch).stream().map(Run::marked).min(Comparator.<SkiRun>comparingDouble(marked ->
                standard.rules(marked).falls().steepest()).thenComparingDouble(SkiRun::speed));
    }

    /** Its joints and its stretches between them as a graph, each stretch from the joint it leaves. */
    public Graph<Joint, Stretch> skied() {
        return new Graph<>(joints, stretches.stream().map(stretch -> new Directed<>(joint(stretch.from())
                .orElseThrow(), joint(stretch.to()).orElseThrow(), stretch)).toList());
    }

    /** What is wrong with it by itself, each said; nothing if it is sound. */
    public List<String> problems() {
        return new Soundness(this).problems();
    }
}
