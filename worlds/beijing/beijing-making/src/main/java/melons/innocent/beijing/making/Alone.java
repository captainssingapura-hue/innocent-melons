package melons.innocent.beijing.making;

import melons.innocent.beijing.roads.BeijingDefaults;
import melons.innocent.beijing.roads.Rings;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.rising.FlatLand;
import melons.innocent.road.rising.Levels;
import melons.innocent.road.rising.Raising;
import melons.innocent.road.rising.Stated;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.survey.Knitting;
import melons.innocent.road.survey.Redrawing;
import melons.innocent.road.survey.Spacing;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Makes the specification of one of the ring's interchanges, by what it is kept as, with only what is round it,
 * each road as high as it lies, for it to be built and looked at by itself before the rest of the city is.
 *
 * <pre>mvn -pl beijing-making exec:java -Dexec.mainClass=melons.innocent.beijing.making.Alone
 *     -Dexec.args="chaoyangmen chaoyangmen.txt"</pre>
 */
public final class Alone {

    /** How much higher a road passing over another is, in metres, and how high over the ground one lies of itself. */
    private static final double CLEAR = 6.6;
    private static final double RAISED = 1.2;
    private static final double METRE = 100;

    private final Standards standards = new BeijingDefaults().standards();

    private Alone() {
    }

    public static void main(final String[] args) throws IOException {
        new Alone().made(new Rounds().one(args[0]), new Rings().second().network(), Path.of(args[1]));
    }

    private void made(final Rounded rounded, final Network was, final Path written) throws IOException {
        final Network with = rounded.network(was);
        final Layout layout = new Layout(with, standards);
        final Knitting knitting = new Knitting(layout);
        final Around around = new Around(rounded);
        around.wanted(with).forEach(road -> {
            final double[] part = around.near(layout.lines().get(road));
            if (around.some(part)) {
                knitting.with(road, part[0], part[1]);
            }
        });
        rounded.leaves().forEach(one -> knitting.leaving(one.road(), one.off(), one.on() * METRE));
        rounded.joins().forEach(one -> knitting.joining(one.road(), one.onto()));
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

}
