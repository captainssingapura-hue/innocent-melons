package melons.innocent.road.sections;

import melons.innocent.math.exactness.Inexact;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.OptionalDouble;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A fork told from its specification alone: it meets what it touches with no step and no kink, has one height at every
 * place and no step anywhere, and every lane leads somewhere, whichever way it parts or joins.
 */
class ForkTest {

    private static final double MILLIMETRE = 0.1;

    private final Forks forks = new Forks();

    /** At each of its ends it is as high as a road going on from there, all across, and as steep. */
    @Test
    void meetsItsNeighbours() {
        final List<String> off = new ArrayList<>();
        for (final ForkSection fork : forks.all()) {
            final ForkWorks works = new ForkWorks(fork);
            final boolean parts = fork.kind() == ForkSection.Kind.PARTING;
            meets(fork.name() + ", in", works, works.in(), 1, off);
            meets(fork.name() + ", out", works, works.out(), -1, off);
            meets(fork.name() + ", branch", works, works.branch(), parts ? -1 : 1, off);
        }
        assertEquals(List.of(), off);
    }

    private void meets(final String name, final ForkWorks works, final End end, final int into,
                       final List<String> off) {
        final double way = Math.toRadians(end.at().heading());
        for (double across = 0.5; across < end.lanes().width(); across += 10) {
            final Pose at = end.across(across);
            for (final double far : new double[] {0.01, 50}) {
                final double x = at.x() + into * far * Math.sin(way);
                final double z = at.z() + into * far * Math.cos(way);
                final OptionalDouble high = works.height(x, z);
                if (high.isEmpty() || Math.abs(high.getAsDouble() - end.height(x, z)) > MILLIMETRE) {
                    off.add(String.format("%s: %.0f cm across, %.0f cm in, %s, not %.3f", name, across, far, high,
                            end.height(x, z)));
                    return;
                }
            }
        }
    }

    /** Nowhere on it does its height step, nor fall more steeply than its roads do; and off it there is none. */
    @Test
    void hasNoStep() {
        final List<String> steps = new ArrayList<>();
        for (final ForkSection fork : forks.all()) {
            final ForkWorks works = new ForkWorks(fork);
            for (final Way way : works.ways()) {
                final List<Pose> path = works.path(way, 200);
                for (int k = 1; k < path.size(); k++) {
                    final Pose on = path.get(k);
                    final Pose before = path.get(k - 1);
                    final double far = Math.hypot(on.x() - before.x(), on.z() - before.z());
                    OptionalDouble last = OptionalDouble.empty();
                    for (int cm = -170; cm <= 170; cm++) {
                        final double x = on.x() + cm * (on.z() - before.z()) / far;
                        final double z = on.z() - cm * (on.x() - before.x()) / far;
                        final OptionalDouble high = works.height(x, z);
                        if (high.isEmpty() && k < path.size() - 1 || high.isPresent() && last.isPresent() && Math.abs(
                                high.getAsDouble() - last.getAsDouble()) > 0.085) {
                            steps.add(fork.name() + ", " + way + " at " + k + ", " + cm + " cm: " + last + " to "
                                    + high);
                        }
                        last = high;
                    }
                }
            }
            // past the edge that the branch is not on
            final Pose off = works.in().across(fork.side() == Side.RIGHT ? -5 : works.in().lanes().width() + 5);
            assertTrue(works.height(off.x(), off.z()).isEmpty(), fork.name());
        }
        assertEquals(List.of(), steps.stream().limit(5).toList());
    }

    /** Its edge goes from end to end, round the nose, and the two roads are as far apart there as is said. */
    @Test
    void hasAnEdgeAllTheWayRound() {
        for (final ForkSection fork : forks.all()) {
            final ForkWorks works = new ForkWorks(fork);
            final List<Pose> round = works.outline(500);
            for (final End end : List.of(works.in(), works.out(), works.branch())) {
                for (final double across : new double[] {0, end.lanes().width()}) {
                    final Pose corner = end.across(across);
                    assertTrue(round.stream().anyMatch(at -> Math.hypot(at.x() - corner.x(), at.z() - corner.z())
                            < MILLIMETRE && Math.abs(at.up() - corner.up()) < MILLIMETRE), fork.name()
                                    + " has no corner at " + corner);
                }
            }
            final boolean right = fork.side() == Side.RIGHT;
            final End alone = fork.kind() == ForkSection.Kind.PARTING ? works.out() : works.in();
            final Pose one = alone.across(right ? alone.lanes().width() : 0);
            final Pose other = works.branch().across(right ? 0 : works.branch().lanes().width());
            assertEquals(fork.nose(), Math.hypot(one.x() - other.x(), one.z() - other.z()), MILLIMETRE, fork.name());
        }
    }

    /** Every lane at every end is on some way through, and each way goes from one lane's middle to another's. */
    @Test
    void everyLaneLeadsSomewhere() {
        for (final ForkSection fork : forks.all()) {
            final ForkWorks works = new ForkWorks(fork);
            final boolean parts = fork.kind() == ForkSection.Kind.PARTING;
            final Set<String> used = new HashSet<>();
            for (final Way way : works.ways()) {
                final End in = way.comes() == Way.Road.MAIN ? works.in() : works.branch();
                final End out = way.goes() == Way.Road.MAIN ? works.out() : works.branch();
                final List<Pose> path = works.path(way, 1_000);
                near(in.across(in.lanes().middle(way.in())), path.getFirst(), fork.name() + way);
                near(out.across(out.lanes().middle(way.out())), path.getLast(), fork.name() + way);
                used.add("in " + way.comes() + way.in());
                used.add("out " + way.goes() + way.out());
            }
            assertEquals(works.in().lanes().count() + works.out().lanes().count() + works.branch().lanes().count(),
                    used.size(), fork.name() + used);
            assertEquals(parts ? works.in().lanes().count() + fork.shared() : works.out().lanes().count() + fork
                    .shared(), works.ways().size(), fork.name());
        }
    }

    private void near(final Pose one, final Pose other, final String what) {
        assertTrue(Math.hypot(one.x() - other.x(), one.z() - other.z()) < MILLIMETRE && Math.abs(one.up() - other.up())
                < MILLIMETRE, what + ": " + one + " and " + other);
    }

    /** The branch is banked as is said, though it heads off the road that leads; the rest of its end follows. */
    @Test
    void theBranchIsBankedAsSaid() {
        for (final ForkSection fork : forks.all()) {
            assertEquals(fork.banked().percent(), new ForkWorks(fork).branch().fall().percent(), 1e-9, fork.name());
        }
    }

    /** The branch heads and bends at the nose as its edge does that comes there, so what goes on from it has no kink.
     */
    @Test
    void theBranchGoesOnAsItCame() {
        for (final ForkSection fork : forks.all()) {
            if (fork.kind() == ForkSection.Kind.PARTING) {
                final Parted parted = new Parted(fork.from(), fork.run(), fork.main(), fork.side(), fork.branch(), fork
                        .banked(), fork.nose());
                final End branch = new ForkWorks(fork).branch();
                final End near = fork.side() == Side.RIGHT ? branch : branch.along(branch.lanes().width());
                final double length = fork.run().length();
                // it bends ever more, evenly: measured at two places short of the nose, and carried on to it
                final double one = bend(parted, length - 415);
                final double other = bend(parted, length - 15);
                final double bend = other + (other - one) * 15 / 400;
                final double[] last = heading(parted, length - 10);
                assertEquals(Math.toRadians(near.at().heading()), last[0] + bend * last[1], 1e-6, fork.name());
                assertEquals(near.bend().value(), bend, 1e-9, fork.name());
            }
        }
    }

    /** How sharply the branch's near edge bends about a place along. */
    private double bend(final Parted parted, final double s) {
        final double[] before = heading(parted, s - 5);
        final double[] after = heading(parted, s + 5);
        return Math.IEEEremainder(after[0] - before[0], 2 * Math.PI) / after[1];
    }

    /** Which way its near edge heads about a place along, over 10 cm of the spine; and how far it goes in that. */
    private double[] heading(final Parted parted, final double s) {
        final Spine.Spot one = parted.across(s - 5, 0);
        final Spine.Spot other = parted.across(s + 5, 0);
        return new double[] {Math.atan2(other.x() - one.x(), other.z() - one.z()), Math.hypot(other.x() - one.x(),
                other.z() - one.z())};
    }

    /** Roads that come together lie as the same roads do that part, gone along the other way. */
    @Test
    void joiningIsPartingBackward() {
        for (final Forks.Shape shape : forks.shapes()) {
            final ForkSection parting = forks.fork(shape, Side.RIGHT, ForkSection.Kind.PARTING, 150);
            final ForkWorks one = new ForkWorks(parting);
            final End in = one.in();
            final ForkSection joining = new ForkSection(shape.name(), ForkSection.Kind.JOINING, one.out().reversed(),
                    new Run(parting.run().length(), new Curvature(-in.bend().value()), new Grade(-in.slope().percent()),
                            new Crossfall(-in.fall().percent())), in.lanes().reversed(), Side.LEFT, parting.branch()
                                    .reversed(), new Crossfall(-parting.banked().percent()), parting.nose());
            final ForkWorks other = new ForkWorks(joining);
            near(one.branch().reversed().at(), other.branch().at(), shape.name());
            for (final Way way : one.ways()) {
                for (final Pose at : one.path(way, 500).subList(1, 29)) {
                    assertEquals(at.up(), other.height(at.x(), at.z()).orElseThrow(), 1e-3, shape.name());
                }
            }
        }
    }

    /** Nothing it calls may come out otherwise on another machine. */
    @Test
    void theSameEverywhere() {
        assertEquals(List.of(), new Inexact().in(ForkWorks.class));
    }
}
