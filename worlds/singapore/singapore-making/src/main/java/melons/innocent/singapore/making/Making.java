package melons.innocent.singapore.making;

import melons.innocent.road.mapping.Account;
import melons.innocent.road.mapping.Maker;
import melons.innocent.road.mapping.MappedRoads;
import melons.innocent.road.mapping.Middle;
import melons.innocent.singapore.roads.Expressways;
import melons.innocent.singapore.roads.RoadText;
import melons.innocent.singapore.roads.SingaporeDefaults;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Makes the expressways from an OpenStreetMap extract of them and writes them as the text they are kept as; then lays
 * them out again from what that says and nothing else, and says how near they came and what is wrong with them.
 *
 * <pre>mvn -pl singapore-making exec:java -Dexec.args="singapore-expressways.osm expressways.txt"</pre>
 */
public final class Making {

    /** The island's middle. */
    private static final Middle ISLAND = new Middle(1.35, 103.82, 11_057_400);

    private Making() {
    }

    public static void main(final String[] args) throws Exception {
        new Making().made(new File(args[0]), Path.of(args[1]));
    }

    /** Its expressways are motorways on the map, by the names they are signed with: all it says is meant so. */
    private void made(final File extract, final Path kept) throws Exception {
        final List<String> unsaid = new ArrayList<>();
        final MappedRoads made = new Maker(ISLAND, Optional::of, Expressways.GOVERNED).made(List.of(extract), unsaid);
        final RoadText text = new RoadText();
        final List<String> lines = text.written(new Expressways(made));
        Files.write(kept, lines);
        new Account(new SingaporeDefaults().standards()).said(text.read(lines).mapped(), unsaid);
    }
}
