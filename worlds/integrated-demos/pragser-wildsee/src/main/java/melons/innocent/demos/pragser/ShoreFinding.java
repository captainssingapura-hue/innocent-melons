package melons.innocent.demos.pragser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.WaysByNumber;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.grounds.works.under.SupportingText;
import melons.innocent.maps.pragser.LakePath;
import melons.innocent.maps.pragser.PathFound;
import melons.innocent.maps.pragser.PathText;

/**
 * Finds the path round Pragser Wildsee on its land, along the ways the map has of it, and what is to be under it: what
 * is written down was found so, and is asked for here only to be written again.
 */
public record ShoreFinding() {

    private static final double METRE = 100;
    /** The ways the path is of, one after another round the lake from its outflow on. */
    private static final List<Long> WAYS = List.of(223_904_506L, 168_704_204L, 886_711_707L, 1_497_918_109L,
            168_704_205L, 1_104_076_225L, 1_104_076_224L, 289_513_066L, 26_322_376L, 134_684_035L, 134_684_039L,
            134_684_029L, 1_423_417_609L, 526_889_623L, 293_149_184L, 223_904_508L, 1_423_417_624L, 1_423_417_623L);
    private static final String PATH = "# The path round the lake, in metres: its corners, east and north of the middle"
            + " of the place, and then how high over\n# the sea it is so far along it. Found by ShoreFinding along the"
            + " path as OpenStreetMap has it, and kept.\n# The line it was found along: (c) OpenStreetMap contributors,"
            + " ODbL.\n";
    private static final String SAID = "Found along the path by ShoreFinding, and kept; its surface is from the path.";

    private WaysByNumber ways() {
        return new WaysByNumber(new PragserWildsee().place(), "pragser-wildsee");
    }

    /** Whether the map's file is there to find it by. */
    public boolean had() {
        return ways().had();
    }

    /** The path as the map has it. */
    public List<Spot> mapped() {
        return ways().along(WAYS);
    }

    private double datum(final RealLand land) {
        return land.heights().base() * METRE;
    }

    public LakePath path() {
        final RealLand land = new PragserWildsee().land();
        final double water = land.shape().lakes().orElseThrow().waters().getFirst().middle().up();
        return new PathFound(land.relief(), datum(land), water).path(mapped());
    }

    public List<Supporting> under(final LakePath path) {
        final RealLand land = new PragserWildsee().land();
        return path.found(land.relief(), datum(land));
    }

    /** Both written, into the folder that is told. */
    public static void main(final String[] args) throws IOException {
        final ShoreFinding finding = new ShoreFinding();
        final LakePath path = finding.path();
        final SupportingText text = new SupportingText();
        Files.writeString(Path.of(args[0], "lake-path.txt"), PATH + new PathText().written(path) + "\n");
        Files.writeString(Path.of(args[0], "lake-path-groundwork.txt"), String.join("\n", finding.under(path).stream()
                .map(one -> text.text(one, SAID)).toList()));
    }
}
