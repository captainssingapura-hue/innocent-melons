package melons.innocent.beijing.making;

import melons.innocent.beijing.roads.Rings;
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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/**
 * Makes the specification of the 2nd Ring that is kept and built from, and writes it: the ring and the streets that
 * cross it ({@link Crossed}), what the map leaves wrong between them put right, and how high each lies worked out.
 *
 * <pre>mvn -pl beijing-making exec:java -Dexec.mainClass=melons.innocent.beijing.making.Heightening
 *     -Dexec.args="second-ring-raised.txt"</pre>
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
        final Rings rings = new Rings();
        final Crossed crossed = new Crossed(new Layout(rings.second().network(), standards), Set.of());
        final Unsaid unsaid = new Unsaid(crossed.network(), standards);
        final Spacing spacing = new Spacing(unsaid.across(), standards);
        final Network level = spacing.network();
        final Raising.Raised raised = new Raising(standards, new Levels(CLEAR, RAISED)).raised(level,
                unsaid.guessed(), new Stated(new Dipping(new Layout(level, standards), crossed.ring(),
                        crossed.level(), Set.of()).elevations(), new FlatLand()));
        Files.write(kept, rings.raised(raised.network()));
        System.out.printf("%d roads, %d crossings, of which left level %s; not as high as is said %s%n",
                level.roads().size(), level.separations().size(), raised.left(), raised.unmet());
        System.out.println("the ring goes down under " + String.join(", ", crossed.level()));
        // what whoever builds it would have to put right, and will not
        System.out.println("not brought to where they are to be: " + spacing.unmet() + "; wrong between them: "
                + new Soundness(standards).faults(raised.network()).stream().map(Fault::said).toList());
    }
}
