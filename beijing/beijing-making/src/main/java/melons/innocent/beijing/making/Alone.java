package melons.innocent.beijing.making;

import melons.innocent.beijing.roads.BeijingDefaults;
import melons.innocent.beijing.roads.Rings;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.rising.FlatLand;
import melons.innocent.road.rising.Levels;
import melons.innocent.road.rising.Raising;
import melons.innocent.road.rising.Stated;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.survey.Knitting;
import melons.innocent.road.survey.Redrawing;
import melons.innocent.road.survey.Spacing;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Makes the specification of one of the ring's interchanges with only what is round it, each road as high as it lies,
 * for it to be built and looked at by itself before the rest of the city is.
 *
 * <pre>mvn -pl beijing-making exec:java -Dexec.mainClass=melons.innocent.beijing.making.Alone
 *     -Dexec.args="chaoyangmen.txt"</pre>
 */
public final class Alone {

    /** How much higher a road passing over another is, in metres, and how high over the ground one lies of itself. */
    private static final double CLEAR = 6.6;
    private static final double RAISED = 1.2;
    /** How far round it roads are made, in centimetres. */
    private static final double ROUND = 45_000;
    private static final double EVERY = 500;
    private static final double METRE = 100;

    private final Standards standards = new BeijingDefaults().standards();

    private Alone() {
    }

    public static void main(final String[] args) throws IOException {
        final Network was = new Rings().second().network();
        final Rounds rounds = new Rounds();
        new Alone().made(rounds.chaoyangmen(), new Network(was.governed(), Stream.concat(was.roads().stream(), rounds
                .missing().stream()).toList(), was.junctions(), was.forks(), was.separations(), was.landmarks()),
                Path.of(args[0]));
    }

    private void made(final Rounded rounded, final Network was, final Path written) throws IOException {
        final Network with = rounded.network(was);
        final Layout layout = new Layout(with, standards);
        final Knitting knitting = new Knitting(layout);
        final Pose middle = rounded.over().middle();
        wanted(rounded, with).forEach(road -> {
            final double[] part = near(layout.lines().get(road), middle);
            knitting.with(road, part[0], part[1]);
        });
        rounded.leaves().forEach(one -> knitting.leaving(one.road(), one.off(), one.on() * METRE));
        final Spacing spacing = new Spacing(new Widening().widening(new Camber().unsaid(knitting.network())),
                standards);
        final Network level = new Redrawing(new Layout(spacing.network(), standards), (road, s) -> 0).network();
        final Set<String> bridges = rounded.over().bridges().stream().map(Road::name).collect(Collectors.toCollection(
                TreeSet::new));
        final Raising.Raised raised = new Raising(standards, new Levels(CLEAR, RAISED)).raised(level, Set.of(),
                new Stated(new Dipping(new Layout(level, standards), Set.copyOf(rounded.under()), bridges, Set.of())
                        .elevations(), new FlatLand()));
        Files.write(written, new Rings().raised(raised.network()));
        System.out.printf("%d roads; not as high as is said %s; left level %s; not where they are to be %s%n", level
                .roads().size(), raised.unmet(), raised.left(), spacing.unmet());
        new Soundness(standards).faults(raised.network()).stream().map(Fault::said).forEach(System.out::println);
        System.out.println("that is all that is wrong");
    }

    /** What it is made of and what comes to it, what goes on under it, and what all those leave and join. */
    private Set<String> wanted(final Rounded rounded, final Network with) {
        final Set<String> wanted = new TreeSet<>(rounded.under());
        rounded.over().bridges().forEach(bridge -> wanted.add(bridge.name()));
        rounded.comes().forEach(come -> wanted.add(come.road()));
        List.copyOf(wanted).stream().map(road -> with.road(road).orElseThrow()).flatMap(road -> Stream.of(road.start(),
                road.finish())).filter(End.Gate.class::isInstance).map(End.Gate.class::cast).forEach(gate -> with.fork(
                        gate.piece()).ifPresent(fork -> wanted.add(fork.road())));
        return wanted;
    }

    /** From where to where along {@code line} it is near {@code middle}, about where it is nearest. */
    private double[] near(final Alignment line, final Pose middle) {
        final double length = line.road().length();
        double best = 0;
        for (double s = 0; s <= length; s += EVERY) {
            best = far(line, s, middle) < far(line, best, middle) ? s : best;
        }
        double from = best;
        double to = best;
        while (from > 0 && far(line, from, middle) < ROUND) {
            from = Math.max(0, from - EVERY);
        }
        while (to < length && far(line, to, middle) < ROUND) {
            to = Math.min(length, to + EVERY);
        }
        return new double[] {from, to};
    }

    private double far(final Alignment line, final double s, final Pose middle) {
        return Math.hypot(line.at(s).x() - middle.x(), line.at(s).z() - middle.z());
    }
}
