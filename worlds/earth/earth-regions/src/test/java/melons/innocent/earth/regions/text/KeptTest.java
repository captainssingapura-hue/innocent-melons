package melons.innocent.earth.regions.text;

import melons.innocent.earth.globe.Relief;
import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.regions.Made;
import melons.innocent.earth.regions.OnLand;
import melons.innocent.earth.studies.Region;
import melons.innocent.earth.studies.Study;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Regions are found once, and again only when they may lie elsewhere now. */
class KeptTest {

    private static final String SIGN = "mark ";

    @TempDir
    private Path folder;
    private final Made made = new Made();
    private final Study study = made.study();
    private Kept kept;
    private Path file;

    @BeforeEach
    void once() {
        kept = new Kept(folder.resolve("regions"));
        kept.of(study, made);
        file = kept.file(study);
    }

    private Study with(final List<Region> regions) {
        return new Study(study.name(), study.said(), study.middle(), study.wide(), study.borders(), regions, study
                .places(), study.read());
    }

    private Region first(final String ground, final Spot seed) {
        final Region was = study.regions().getFirst();
        return new Region(was.name(), was.after(), List.of(seed), ground, was.climate(), was.ice(), was.typical(), was
                .inPlaces(), was.colour());
    }

    private String mountains(final OnLand land) {
        return land.at(new Spot(1.5, 9.6)).orElseThrow().name();
    }

    @Test
    void whatIsKeptIsUsed() throws IOException {
        final Asked first = new Asked(made, new LongAdder());
        final Asked again = new Asked(made, new LongAdder());
        new Kept(folder.resolve("other")).of(study, first);
        assertEquals("mountains", mountains(kept.of(study, again)));
        // to know that it is the same land some of it is looked at, but by far not all
        assertTrue(50 * again.times().sum() < first.times().sum(), again.times() + " of " + first.times());
        final long written = Files.getLastModifiedTime(file).toMillis();
        kept.of(study, made);
        assertEquals(written, Files.getLastModifiedTime(file).toMillis());
        try (Stream<Path> files = Files.list(folder.resolve("regions"))) {
            assertEquals(List.of(file), files.toList());
        }
    }

    /** What is only told otherwise is told so, and nothing is found again: borders that were fitted stay as kept. */
    @Test
    void whatIsToldIsAsTheStudyTellsNow() throws IOException {
        final String before = Files.readString(file);
        final Study told = with(Stream.concat(Stream.of(first("slate", study.regions().getFirst().seeds().getFirst())),
                study.regions().stream().skip(1)).toList());
        assertEquals("slate", kept.of(told, made).at(new Spot(1.5, 9.6)).orElseThrow().ground());
        assertEquals(before.replaceFirst("  ground none", "  ground slate"), Files.readString(file));
    }

    @Test
    void anotherSeedOrOtherLandIsFoundAgain() throws IOException {
        final String mark = Files.readString(file).lines().filter(line -> line.startsWith(SIGN)).findFirst()
                .orElseThrow();
        kept.of(with(Stream.concat(Stream.of(first("none", new Spot(1.1, 9))), study.regions().stream().skip(1))
                .toList()), made);
        assertFalse(Files.readString(file).contains(mark));
        kept.of(study, made);
        assertTrue(Files.readString(file).contains(mark));
        kept.of(study, new Higher(made));
        assertFalse(Files.readString(file).contains(mark));
    }

    @Test
    void aBrokenFileIsMadeAnew() throws IOException {
        final String whole = Files.readString(file);
        Files.writeString(file, whole.substring(0, whole.length() / 2));
        assertEquals("mountains", mountains(kept.of(study, made)));
        assertEquals(whole, Files.readString(file));
    }

    /** With no folder to be had the regions are found all the same. */
    @Test
    void withNowhereToKeepThemTheyAreFound() throws IOException {
        final Path taken = Files.createFile(folder.resolve("taken"));
        assertEquals("mountains", mountains(new Kept(taken).of(study, made)));
    }

    /** The same land, with how many times it was asked how high it is. */
    private record Asked(Relief land, LongAdder times) implements Relief {

        @Override
        public double metres(final double north, final double east, final double apart) {
            times.increment();
            return land.metres(north, east, apart);
        }

        @Override
        public boolean known() {
            return true;
        }

        @Override
        public int finest() {
            return land.finest();
        }
    }

    /** The same land, a metre higher. */
    private record Higher(Relief low) implements Relief {

        @Override
        public double metres(final double north, final double east, final double apart) {
            return low.metres(north, east, apart) + 1;
        }

        @Override
        public boolean known() {
            return true;
        }

        @Override
        public int finest() {
            return low.finest();
        }
    }
}
