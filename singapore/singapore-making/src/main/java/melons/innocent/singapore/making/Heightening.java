package melons.innocent.singapore.making;

import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.rising.FlatLand;
import melons.innocent.road.rising.Levels;
import melons.innocent.road.rising.Raising;
import melons.innocent.road.rising.Stated;
import melons.innocent.road.rising.Unsaid;
import melons.innocent.road.spec.Network;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.survey.Spacing;
import melons.innocent.singapore.roads.Done;
import melons.innocent.singapore.roads.Expressways;
import melons.innocent.singapore.roads.RoadText;
import melons.innocent.singapore.roads.StatedText;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Set;

/**
 * Makes the specification of the expressways done so far ({@link Done}) that is kept and built from, and writes it:
 * what the map leaves wrong between them put right ({@link Spacing}), and how high every road is worked out: on flat
 * ground, a little over it on earth of their own, more where one passes over another, and under it in tunnels. *
 * <pre>mvn -pl singapore-making exec:java -Dexec.mainClass=melons.innocent.singapore.making.Heightening
 *     -Dexec.args="raised.txt"</pre>
 */
public final class Heightening {

    /** How much higher a road passing over another is, in metres: a deck, and headroom for a lorry under it. */
    private static final double CLEAR = 6.6;
    /** How high over the ground one lies of itself, on earth made up under it. */
    private static final double RAISED = 1.2;

    private Heightening() {
    }

    public static void main(final String[] args) throws IOException {
        new Heightening().made(Path.of(args[0]));
    }

    private void made(final Path kept) throws IOException {
        final Standards standards = new Standards(List.of(new CommonStandard()));
        final Expressways expressways = new Expressways();
        final Network done = new Done().of(expressways, new Layout(expressways.network(), standards));
        final Unsaid unsaid = new Unsaid(done, standards);
        final Spacing spacing = new Spacing(across(done, unsaid.said(), standards), standards, new StatedText()
                .asides());
        final Network level = spacing.network();
        final Raising.Raised raised = new Raising(standards, new Levels(CLEAR, RAISED)).raised(level,
                unsaid.guessed(), new Stated(new StatedText().elevations(), new FlatLand()));
        Files.write(kept, new RoadText().written(raised.network()));
        System.out.printf("%d roads, %d forks, %d crossings, of which left level %s; not as high as is said %s%n",
                level.roads().size(), level.forks().size(), level.separations().size(), raised.left(), raised.unmet());
        // what whoever builds it would have to put right, and will not
        System.out.println("not brought to where they are to be: " + spacing.unmet() + "; wrong between them: "
                + new Soundness(standards).faults(raised.network()).stream().collect(
                Collectors.groupingBy(Fault::kind, TreeMap::new, Collectors.counting())));
    }

    /** {@code said} without what it says is over another and {@code network} does not, where they only touch. */
    private Network across(final Network network, final Network said, final Standards standards) {
        final Set<Set<String>> across = new Soundness(standards).faults(network).stream().filter(fault -> fault.kind()
                == Fault.Kind.UNSAID).map(fault -> Set.of(fault.road(), fault.other())).collect(Collectors.toSet());
        return new Network(said.governed(), said.roads(), said.junctions(), said.forks(), said.separations().stream()
                .filter(over -> network.separations().contains(over) || across.contains(Set.of(over.upper(),
                        over.lower()))).toList(), said.landmarks());
    }
}
