package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Design;
import melons.innocent.road.core.Grade;
import melons.innocent.road.core.Spiral;
import melons.innocent.road.core.VerticalCurve;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.standard.Rules;

import java.util.ArrayList;
import java.util.List;

/**
 * Whether a fork can be driven as its roads' standards have it: how steep it is along each way through it, whether its
 * slopes and its bends change over length enough, how far it is banked, whether its bends can be held, and whether
 * water runs off it.
 *
 * @param main   what the road that leads keeps to
 * @param branch what the branch does
 */
public record ForkChecks(Rules main, Rules branch) implements Scalar {

    private static final double METRE = 100;
    private static final double PERCENT = 100;
    /** How far apart a way is looked at, and over how long its slope there is told, in centimetres. */
    private static final double APART = 100;
    private static final int ABOUT = 4;
    /** So little over is nothing: what is worked out is so near. */
    private static final double HAIR = 1e-3;
    /** A slope changing by less than so many percent does not change. */
    private static final double SAME = 0.05;

    /** Everything found wrong with {@code fork}; nothing, if it is sound. */
    public List<Finding> of(final ForkWorks fork) {
        final List<Finding> found = new ArrayList<>();
        for (final Way way : fork.ways()) {
            final Rules rules = way.turns() ? branch : main;
            final String name = (way.turns() ? "the branch, lane " : "the road, lane ") + (fork.spec().kind()
                    == ForkSection.Kind.JOINING ? way.in() : way.out());
            sloped(name, fork, way, rules, found);
        }
        banked("the road where it comes in", fork.in(), main, found);
        banked("the road where it goes out", fork.out(), main, found);
        banked("the branch at the nose", fork.branch(), branch, found);
        drained(fork, found);
        bent("the road", fork.in(), fork.out(), fork, main, found);
        bent("the branch", fork.spec().kind() == ForkSection.Kind.JOINING ? fork.out() : fork.in(), fork.branch(),
                fork, branch, found);
        return List.copyOf(found);
    }

    private void sloped(final String name, final ForkWorks fork, final Way way, final Rules rules,
                        final List<Finding> found) {
        final List<Pose> path = fork.path(way, APART);
        final End in = way.comes() == Way.Road.MAIN ? fork.in() : fork.branch();
        final End out = way.goes() == Way.Road.MAIN ? fork.out() : fork.branch();
        double least = Double.POSITIVE_INFINITY;
        double most = Double.NEGATIVE_INFINITY;
        int lowest = 0;
        int highest = 0;
        for (int k = 0; k < path.size(); k++) {
            // at its ends, as steep as those are; between, over a few metres about
            final double slope = k < ABOUT ? in.slope().percent() : k >= path.size() - ABOUT ? out.slope().percent()
                    : slope(path.get(k - ABOUT), path.get(k + ABOUT));
            lowest = slope < least ? k : lowest;
            highest = slope > most ? k : highest;
            least = Math.min(least, slope);
            most = Math.max(most, slope);
        }
        over(name + " is steep", Math.max(Math.abs(least), Math.abs(most)), rules.falls().steepest(), "%", found);
        if (most - least > SAME) {
            final VerticalCurve curve = new VerticalCurve(new Grade(least), new Grade(most));
            final Design design = new Design(rules.motion().speed(), fork.out().lanes().width());
            final double asks = highest < lowest ? curve.crest(design) : curve.sag(design);
            final double has = fork.spec().run().length();
            under(name + (highest < lowest ? " goes over a crest in" : " goes through a dip in"), has / METRE, asks
                    / METRE, "m", found);
        }
    }

    private double slope(final Pose one, final Pose other) {
        return PERCENT * (other.up() - one.up()) / StrictMath.hypot(other.x() - one.x(), other.z() - one.z());
    }

    /** No more than its standard turns a road into a bend, and enough for the bend there is. */
    private void banked(final String name, final End end, final Rules rules, final List<Finding> found) {
        final double fall = end.fall().percent();
        over(name + " falls across", Math.abs(fall), rules.falls().banking(), "%", found);
        final double bend = end.bend().value();
        final double held = rules.motion().grip() * PERCENT + fall * Math.signum(bend);
        over(name + " pushes sideways", rules.motion().push(Math.abs(bend)) * PERCENT, held, "% of weight", found);
    }

    /** Water gathers along the line the branch hangs from, where the two roads fall toward each other. */
    private void drained(final ForkWorks fork, final List<Finding> found) {
        final int side = fork.spec().side().sign();
        final End alone = fork.spec().kind() == ForkSection.Kind.JOINING ? fork.in() : fork.out();
        over("the road and its branch fall toward each other at the nose, where water gathers", Math.min(side * alone
                .fall().percent(), -side * fork.branch().fall().percent()), 0, "%", found);
    }

    private void bent(final String name, final End one, final End other, final ForkWorks fork, final Rules rules,
                      final List<Finding> found) {
        final double least = Math.min(one.bend().value(), other.bend().value());
        final double most = Math.max(one.bend().value(), other.bend().value());
        if (most > least) {
            final double asks = new Spiral(new Curvature(least), new Curvature(most)).length(new Design(rules.motion()
                    .speed(), other.lanes().width()));
            under(name + " comes to its bend in", fork.spec().run().length() / METRE, asks / METRE, "m", found);
        }
    }

    private void over(final String what, final double is, final double may, final String unit,
                      final List<Finding> found) {
        if (is > may + HAIR) {
            found.add(new Finding(what, is, may, unit));
        }
    }

    private void under(final String what, final double is, final double needs, final String unit,
                       final List<Finding> found) {
        if (is < needs - HAIR) {
            found.add(new Finding(what, is, needs, unit));
        }
    }
}
