package melons.innocent.beijing.making;

import melons.innocent.beijing.roads.Rings;
import melons.innocent.road.mapping.Account;
import melons.innocent.road.mapping.Maker;
import melons.innocent.road.mapping.MappedRoads;
import melons.innocent.road.mapping.Middle;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Makes the 2nd Ring from an OpenStreetMap extract of it and writes it as the text it is kept as; then lays it out
 * again from what that says and nothing else, and says how near it came and what is wrong with it.
 *
 * <pre>mvn -pl beijing-making exec:java -Dexec.args="second-ring.osm second-ring.txt"</pre>
 */
public final class Making {

    /** The middle of the city, near the Forbidden City's south gate. */
    private static final Middle CITY = new Middle(39.904, 116.39, 11_103_500);
    /** How many lanes the 2nd Ring has where the map does not say: as many as wherever it does. */
    private static final int LANES = 3;

    private Making() {
    }

    public static void main(final String[] args) throws Exception {
        new Making().made(new File(args[0]), Path.of(args[1]));
    }

    private void made(final File extract, final Path kept) throws Exception {
        final List<String> unsaid = new ArrayList<>();
        final MappedRoads made = new Maker(CITY, new RingTelling("二环", "2nd Ring", LANES), Rings.GOVERNED)
                .made(extract, unsaid);
        final List<String> lines = new Rings().written(made);
        Files.write(kept, lines);
        new Account(new Standards(List.of(new CommonStandard()))).said(new Rings().second(lines), unsaid);
    }
}
