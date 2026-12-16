package melons.innocent.singapore.making;

import melons.innocent.road.design.Layout;
import melons.innocent.road.rising.Levels;
import melons.innocent.road.rising.Raising;
import melons.innocent.road.rising.Unsaid;
import melons.innocent.road.spec.Network;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.singapore.roads.Entire;
import melons.innocent.singapore.roads.Expressways;
import melons.innocent.singapore.roads.RoadText;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/**
 * Works out how high every road of some of the expressways is, all of each, and writes them as the text they are kept
 * as: on flat ground, a little over it on earth of their own, more where one passes over another, and under it in
 * tunnels. Another expressway is added by being called too.
 *
 * <pre>mvn -pl singapore-making exec:java -Dexec.mainClass=melons.innocent.singapore.making.Heightening
 *     -Dexec.args="raised.txt CTE"</pre>
 */
public final class Heightening {

    /** How much higher a road passing over another is, in metres: a deck, and headroom for a lorry under it. */
    private static final double CLEAR = 6.6;
    /** How high over the ground one lies of itself, on earth made up under it. */
    private static final double RAISED = 1.2;

    private Heightening() {
    }

    public static void main(final String[] args) throws IOException {
        new Heightening().made(Path.of(args[0]), Arrays.asList(args).subList(1, args.length));
    }

    private void made(final Path kept, final List<String> called) throws IOException {
        final Standards standards = new Standards(List.of(new CommonStandard()));
        final Expressways expressways = new Expressways();
        final Network level = new Unsaid(new Entire(called).of(expressways, new Layout(expressways.network(),
                standards)), standards).said();
        final Raising.Raised raised = new Raising(standards, new Levels(CLEAR, RAISED)).raised(level);
        Files.write(kept, new RoadText().written(raised.network()));
        System.out.printf("%s: %d roads, %d forks, %d crossings, of which left level %s%n", called,
                level.roads().size(), level.forks().size(), level.separations().size(), raised.left());
    }
}
