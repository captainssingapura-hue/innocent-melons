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
 * Whether a section can be driven as its roads' standards have it: how steep it is along each way through it, whether
 * its slopes and its bends change over length enough, how far it is banked, whether its bends can be held, and whether
 * water runs off it.
 *
 * @param main   what its road keeps to, the one that leads at a fork
 * @param branch what the branch does, if it has one
 */
public record WorksChecks(Rules main, Rules branch) implements Scalar {

    private static final double METRE = 100;
    private static final double PERCENT = 100;
    /** How far apart a way is looked at, and over how long its slope there is told, in centimetres. */
    private static final double APART = 100;
    private static final int ABOUT = 4;
    /** So little over is nothing: what is worked out is so near. */
    private static final double HAIR = 1e-3;
    /** A slope changing by less than so many percent does not change. */
    private static final double SAME = 0.05;
    /**
     * A change of slope of a hundred percent: what it asks for, a smaller one asks for its share of. A curve by itself
     * is to have some length however little it changes; but a section's may go on in the next.
     */
    private static final VerticalCurve MANY = new VerticalCurve(new Grade(0), new Grade(PERCENT));

    /** Everything found wrong with {@code works}; nothing, if it is sound. */
    public List<Finding> of(final Works works) {
        final List<Finding> found = new ArrayList<>();
        if (works instanceof PlainWorks plain && plain.singly().size() > 1) {
            plain.singly().forEach(one -> of(one.works()).forEach(finding -> found.add(new Finding(one.name() + ", "
                    + finding.what(), finding.is(), finding.may(), finding.unit()))));
            return List.copyOf(found);
        }
        for (final Way way : works.ways()) {
            final int lane = way.comes().equals(Way.BRANCH) ? way.in() : way.out();
            sloped((way.turns() ? "the branch, lane " : "the road, lane ") + lane, works, way, way.turns() ? branch
                    : main, found);
        }
        banked("the road where it comes in", works.in(Way.MAIN), main, found);
        banked("the road where it goes out", works.out(Way.MAIN), main, found);
        bent("the road", works.in(Way.MAIN), works.out(Way.MAIN), works, main, found);
        if (works instanceof ForkWorks fork) {
            banked("the branch at the nose", fork.branch(), branch, found);
            drained(fork, found);
            bent("the branch", fork.spec().kind() == ForkSection.Kind.JOINING ? fork.out() : fork.in(), fork.branch(),
                    fork, branch, found);
        }
        return List.copyOf(found);
    }

    private void sloped(final String name, final Works works, final Way way, final Rules rules,
                        final List<Finding> found) {
        final List<Pose> path = works.path(way, APART);
        final End in = works.in(way.comes());
        final End out = works.out(way.goes());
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
            final Design design = new Design(rules.motion().speed(), out.lanes().width());
            final double asks = (highest < lowest ? MANY.crest(design) : MANY.sag(design)) * (most - least) / PERCENT;
            under(name + (highest < lowest ? " goes over a crest in" : " goes through a dip in"), changing(works)
                    / METRE, asks / METRE, "m", found);
        }
    }

    /** Over how much length its slopes change: its own, or that of the leaning over that it was cut from. */
    private double changing(final Works works) {
        return works instanceof PlainWorks plain ? plain.leaning() : works.length(Way.MAIN, Way.MAIN);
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

    private void bent(final String name, final End one, final End other, final Works works, final Rules rules,
                      final List<Finding> found) {
        final double least = Math.min(one.bend().value(), other.bend().value());
        final double most = Math.max(one.bend().value(), other.bend().value());
        if (most > least) {
            final double asks = new Spiral(new Curvature(least), new Curvature(most)).length(new Design(rules.motion()
                    .speed(), other.lanes().width()));
            under(name + " comes to its bend in", works.length(Way.MAIN, Way.MAIN) / METRE, asks / METRE, "m", found);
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
