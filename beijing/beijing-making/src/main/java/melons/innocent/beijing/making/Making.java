package melons.innocent.beijing.making;

import melons.innocent.beijing.roads.Rings;
import melons.innocent.road.mapping.Account;
import melons.innocent.road.mapping.Flanking;
import melons.innocent.road.mapping.Maker;
import melons.innocent.road.mapping.MappedRoads;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Makes the 2nd Ring from OpenStreetMap extracts of it and writes it as the text it is kept as; then lays it out
 * again from what that says and nothing else, and says how near it came and what is wrong with it.
 *
 * <pre>mvn -pl beijing-making exec:java -Dexec.args="second-ring.osm old-city.osm second-ring.txt"</pre>
 */
public final class Making {

    /** How many lanes the 2nd Ring has where the map does not say: as many as wherever it does. */
    private static final int LANES = 3;
    /** How near the ring the streets are that run beside it, in centimetres. */
    private static final double BESIDE = 12_000;
    /** How far outside of it the old city's main streets go on, to where others meet them about there. */
    private static final double OUTSIDE = 25_000;

    private Making() {
    }

    public static void main(final String[] args) throws Exception {
        final List<File> extracts = Arrays.stream(args).limit(args.length - 1).map(File::new).toList();
        new Making().made(extracts, Path.of(args[args.length - 1]));
    }

    private void made(final List<File> extracts, final Path kept) throws Exception {
        final List<String> unsaid = new ArrayList<>();
        final MappedRoads made = new Maker(Rings.MIDDLE, new RingTelling("二环", "2nd Ring", LANES), Rings.GOVERNED,
                new Flanking(BESIDE, OUTSIDE)).made(extracts, unsaid);
        final List<String> lines = new Rings().written(made);
        Files.write(kept, lines);
        new Account(new Standards(List.of(new CommonStandard()))).said(new Rings().second(lines), unsaid);
    }
}
