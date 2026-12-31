package melons.innocent.grounds.kept;

import melons.innocent.grounds.climate.Climate;
import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.climate.Months;
import melons.innocent.grounds.leaves.CoverGrid;
import melons.innocent.grounds.leaves.CropsKind;
import melons.innocent.grounds.leaves.Extent;
import melons.innocent.grounds.leaves.Figures;
import melons.innocent.grounds.leaves.FinerHeights;
import melons.innocent.grounds.leaves.HeightGrid;
import melons.innocent.grounds.leaves.KnownClimate;
import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.leaves.NamedPeak;
import melons.innocent.grounds.leaves.NamedPeaks;
import melons.innocent.grounds.leaves.NaturalLand;
import melons.innocent.grounds.leaves.Numbers;
import melons.innocent.grounds.leaves.PlaceCharacter;
import melons.innocent.grounds.leaves.PlantedArea;
import melons.innocent.grounds.leaves.PlantedAreas;
import melons.innocent.grounds.leaves.Points;
import melons.innocent.grounds.leaves.Rock;
import melons.innocent.grounds.leaves.RunningWater;
import melons.innocent.grounds.leaves.RunningWaters;
import melons.innocent.grounds.leaves.StandingWater;
import melons.innocent.grounds.leaves.StandingWaters;
import melons.innocent.grounds.leaves.Tarn;
import melons.innocent.grounds.leaves.TreeTops;
import melons.innocent.grounds.leaves.WoodsKind;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Leaves kept in files and read again: they are what they were, or they are refused. */
class KeptLeavesTest {

    private static final String NAME = "Somewhere \"high\" up";

    @TempDir
    private Path folder;
    private KeptLeaves kept;
    private Path text;

    @BeforeEach
    void keep() {
        kept = new KeptLeaves(folder);
        kept.keep(leaves(0));
        text = kept.of(NAME).resolve("land.txt");
    }

    private HeightGrid heights(final double from, final double apart, final double more) {
        final float[] high = new float[40 * 40];
        for (int at = 0; at < high.length; at++) {
            high[at] = (float) (Math.round(5_000 + 900 * Math.sin(at / 9.0)) + more);
        }
        return new HeightGrid(new Points(from, from, apart, 40, 40), 2_000, new Figures(high));
    }

    /** Leaves with something of everything; the ground {@code more} centimetres higher. */
    private LandLeaves leaves(final double more) {
        final NaturalLand land = new NaturalLand();
        final List<Location> round = List.of(new Location(46.1, 12.1), new Location(46.2, 12.123_456_789), new Location(
                -46.2, -12.2));
        final byte[] cover = new byte[300 * 200];
        for (int at = 0; at < cover.length; at++) {
            cover[at] = (byte) (at % 7 == 0 ? 95 : at / 300 < 90 ? 10 : 30);
        }
        final TreeTops trees = new TreeTops(new Points(-60_000, -60_000, 1_562.5, 40, 40), heights(0, 1, 0).high());
        final StandingWaters standing = new StandingWaters(List.of(new StandingWater("", round, 36)), List.of(new Tarn(
                "大爷海", round.getFirst(), 230, 90, 45, 3_590, 21)));
        final NamedPeaks peaks = new NamedPeaks(List.of(new NamedPeak(round.getFirst(), "", "拔仙台", OptionalDouble.of(
                3_767.2)), new NamedPeak(round.getLast(), "NOBODY S", "", OptionalDouble.empty())));
        final Climate climate = new Climate(new Months(-9.5, 12.25), 1_490, new Months(40, 120));
        return place(NAME).with(land.ground(), heights(-60_937.5, 3_125, 0.123 + more)).with(land.finer(),
                new FinerHeights(List.of(heights(-8_000, 195.312_5, 0), heights(1_000, 195.312_5, 7)))).with(land
                        .cover(), new CoverGrid(-144_000, 552_000, 300, 200, new Numbers(cover))).with(land.trees(),
                                trees).with(land.standing(), standing).with(land.running(), new RunningWaters(List.of(
                                        new RunningWater(RunningWater.Runs.DITCH, "a b ", round)))).with(land.planted(),
                                                new PlantedAreas(List.of(new PlantedArea(PlantedArea.Planting.OIL_PALMS,
                                                        round)))).with(land.peaks(), peaks).with(land.climate(),
                                                                new KnownClimate(Optional.of(climate)));
    }

    /** Of which nothing is known but where it is, how large and of what character. */
    private LandLeaves place(final String name) {
        return new LandLeaves(new Location(46.15, 12.1), new Extent(name, 1_200, 1_200.5), new PlaceCharacter(9_999,
                2_400, 2_000, Rock.DOLOMITE, WoodsKind.ALPINE, CropsKind.ENGLISH));
    }

    private long grids() throws IOException {
        try (Stream<Path> files = Files.list(kept.of(NAME))) {
            return files.filter(file -> file.toString().endsWith(".grid")).count();
        }
    }

    private void refused(final List<String> lines, final String why) throws IOException {
        Files.write(text, lines);
        assertThrows(IllegalArgumentException.class, () -> kept.leaves(NAME), why);
    }

    @Test
    void whatIsReadIsWhatWasKept() {
        assertEquals(leaves(0), kept.leaves(NAME));
        assertFalse(leaves(0).equals(leaves(1)));
    }

    @Test
    void aLandOfWhichLittleIsKnownIsReadToo() {
        final NaturalLand land = new NaturalLand();
        final LandLeaves little = place("little").with(land.ground(), heights(0, 3_125, 0.5));
        kept.keep(little);
        assertEquals(little, kept.leaves("little"));
        assertFalse(kept.had("less"));
        assertThrows(IllegalArgumentException.class, () -> kept.leaves("less"));
    }

    @Test
    void keptAgainItsOldGridsGoAndNothingElseDoes() throws IOException {
        final Path other = Files.writeString(kept.of(NAME).resolve("somebody's.grid"), "not ours");
        final long before = grids();
        kept.keep(leaves(1));
        assertEquals(before, grids());
        assertTrue(Files.exists(other));
        assertEquals(leaves(1), kept.leaves(NAME));
        try (Stream<Path> files = Files.list(kept.of(NAME))) {
            assertTrue(files.noneMatch(file -> file.toString().endsWith(".part")));
        }
    }

    @Test
    void aTextWithAnyLineGoneTwiceOrCutShortIsRefused() throws IOException {
        final List<String> lines = Files.readAllLines(text);
        for (int at = 0; at < lines.size(); at++) {
            final List<String> gone = new ArrayList<>(lines);
            gone.remove(at);
            refused(gone, "without " + lines.get(at));
            final List<String> twice = new ArrayList<>(lines);
            twice.add(at, lines.get(at));
            refused(twice, "with twice " + lines.get(at));
            refused(lines.subList(0, at), "ending before " + lines.get(at));
        }
    }

    @Test
    void nothingInItSpeaksOfAnotherFileOrTakesAllMemory() throws IOException {
        final List<String> lines = Files.readAllLines(text);
        final int at = lines.indexOf(lines.stream().filter(line -> line.startsWith("kept ")).findFirst().orElseThrow());
        final List<String[]> wrong = List.of(new String[] {"kept ", "kept 10 ../../land.txt"}, new String[] {"kept ",
                "kept 10 " + "0".repeat(64)}, new String[] {"points ", "points 0 0 1 16000 16000"}, new String[] {
                        "points ", "points 1e300 0 1 40 40"}, new String[] {"points ", "points NaN 0 1 40 40"},
                new String[] {"spots ", "spots 2000000000"}, new String[] {"rock ", "rock java.lang.Runtime"},
                new String[] {"written ", "written 1"}, new String[] {"squares ", "squares 0"});
        assertTrue(at > 0);
        for (final String[] one : wrong) {
            final List<String> changed = new ArrayList<>(lines);
            for (int line = 0; line < lines.size(); line++) {
                if (lines.get(line).startsWith(one[0])) {
                    changed.set(line, one[1]);
                    break;
                }
            }
            refused(changed, one[1]);
        }
    }

    @Test
    void aGridThatIsNotWhatWasWrittenIsRefused() throws IOException {
        final String called = Files.readAllLines(text).stream().filter(line -> line.startsWith("kept ")).findFirst()
                .orElseThrow();
        final Path grid = kept.of(NAME).resolve(called.substring(called.lastIndexOf(' ') + 1) + ".grid");
        final byte[] bytes = Files.readAllBytes(grid);
        bytes[bytes.length / 2] ^= 1;
        Files.write(grid, bytes);
        assertThrows(IllegalArgumentException.class, () -> kept.leaves(NAME));
        Files.delete(grid);
        assertThrows(IllegalArgumentException.class, () -> kept.leaves(NAME));
    }

    @Test
    void whatCannotBeWrittenTrulyIsNotWritten() {
        final NaturalLand land = new NaturalLand();
        final LandLeaves between = leaves(0).with(land.finer(), new FinerHeights(List.of(heights(0, 195, 0.25))));
        assertThrows(IllegalArgumentException.class, () -> kept.keep(between));
        assertEquals(leaves(0), kept.leaves(NAME), "what was kept is still there");
        final LandLeaves whole = new WholeCentimetres(between).leaves();
        kept.keep(whole);
        assertEquals(whole, kept.leaves(NAME));
        final LandLeaves torn = leaves(0).with(land.running(), new RunningWaters(List.of(new RunningWater(
                RunningWater.Runs.RIVER, "two\nlines", List.of()))));
        assertThrows(IllegalArgumentException.class, () -> kept.keep(torn));
    }
}
