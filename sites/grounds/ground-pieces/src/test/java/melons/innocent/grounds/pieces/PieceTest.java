package melons.innocent.grounds.pieces;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.TrueSize;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;
import melons.innocent.grounds.core.Growing;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Still;
import melons.innocent.grounds.real.LandCover;
import melons.innocent.grounds.real.MappedWaters;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Valley;
import melons.innocent.grounds.works.Opened;
import melons.innocent.testkit.umbrella.AtWork;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A piece cut from a real land, with no window: its ground, what grows on it and its water are the land's own there;
 * what is not chosen is not on it; and it is walked as a map is, up to an edge that stops whoever comes to it. Passed
 * over where the data is not in the cache.
 */
class PieceTest {

    private static final double TICK = 1.0 / 120;
    private static final double METRE = 100;

    @BeforeEach
    void theDataIsThere() {
        final Place valley = new Valley().place();
        Assumptions.assumeTrue(new MappedWaters(valley).had() && new LandCover().had(valley.north(), valley.east()),
                "the valley's data is not in the cache");
    }

    private Relief relief(final Piece piece) {
        return piece.walk().base().natural();
    }

    @Test
    void everyPieceIsTheLandItIsCutFromSpotForSpot() {
        final RealLand whole = new Valley().village().land(5);
        final Heights land = whole.shape();
        final List<Grown> all = land.grown(land::high);
        for (final Cutting of : Cutting.values()) {
            for (final int metres : new Piece(of).sizes()) {
                final Relief piece = relief(new Piece(of, metres, Set.of(Has.TREES, Has.LOW, Has.WATER)));
                final double east = of.cut(metres).east() * METRE - new Valley().village().east() * METRE;
                final double north = of.cut(metres).north() * METRE - new Valley().village().north() * METRE;
                final double half = metres * METRE / 2;
                for (double x = -half; x <= half; x += half / 7) {
                    for (double z = -half; z <= half; z += half / 7) {
                        assertEquals(land.high(x + east, z + north), piece.high(x, z), 1e-6, of + " at " + x + ", "
                                + z);
                        assertEquals(land.cover(x + east, z + north, 0, 1), piece.cover(x, z, 0, 1));
                    }
                }
                final List<Grown> grown = piece.heights().orElseThrow().grown(piece::high);
                final List<Spot> own = grown.stream().map(Grown::foot).sorted(order()).toList();
                if (Math.abs(east) + half <= whole.place().wide() * METRE / 2 && Math.abs(north) + half <= whole.place()
                        .deep() * METRE / 2) {
                    final List<Spot> there = all.stream().map(one -> one.foot().minus(new Spot(east, 0, north))).filter(
                            foot -> Math.abs(foot.across()) <= half && Math.abs(foot.along()) <= half).sorted(order())
                            .toList();
                    assertEquals(there.size(), own.size(), of + ", " + metres + " m: as many things grow on it");
                    for (int at = 0; at < own.size(); at++) {
                        assertEquals(0, own.get(at).minus(there.get(at)).length(), 1e-6);
                    }
                }
                assertTrue(own.size() > 1, of + " has something growing on it");
            }
        }
    }

    private Comparator<Spot> order() {
        return Comparator.comparingLong((Spot foot) -> Math.round(foot.across())).thenComparingLong(foot -> Math.round(
                foot.along()));
    }

    @Test
    void itsWaterIsTheLandsAndWhatIsNotChosenIsNotOnIt() {
        final Piece floor = new Piece(Cutting.FLOOR);
        final Relief land = relief(floor);
        final List<Still.Lying> waters = new Still(land).waters();
        final Heights whole = new Valley().village().land(5).shape();
        final List<Still.Lying> all = whole.waters(whole::high);
        final double east = -500 * METRE;
        long wet = 0;
        for (final Still.Lying water : waters) {
            for (final Still.Wet piece : water.pieces()) {
                final Spot corner = piece.corners().getFirst().plus(new Spot(east, 0, 0));
                assertTrue(all.stream().flatMap(one -> one.pieces().stream()).flatMap(one -> one.corners().stream())
                        .anyMatch(one -> one.minus(corner).length() < 1e-6), "the river is where it was: " + corner);
                wet++;
            }
        }
        assertTrue(wet > 100, "the river crosses it: " + wet);
        final Heights bare = relief(new Piece(Cutting.FLOOR, 500, Set.of())).heights().orElseThrow();
        assertEquals(List.of(), bare.waters(land::high));
        assertEquals(List.of(), bare.grown(land::high));
        final Heights wooded = relief(new Piece(Cutting.EDGE, 500, Set.of(Has.TREES))).heights().orElseThrow();
        assertTrue(wooded.grown(land::high).stream().map(Grown::sort).allMatch(Growing::tree));
        assertTrue(!wooded.grown(land::high).isEmpty());
        assertEquals(0, new Piece(Cutting.FLOOR, 500, Set.of()).walk().besides().size());
        assertThrows(IllegalArgumentException.class, () -> new Piece(Cutting.FLOOR, 300, Set.of()));
    }

    @Test
    void itIsWalkedAsAMapIsUpToItsEdgeAndNoFurther() {
        for (final Cutting of : Cutting.values()) {
            final Piece piece = new Piece(of);
            final Opened opened = piece.walk().opened();
            final InScene setting = opened.setting();
            // the walls stand from the first picture on, and with no picture are asked for here
            new melons.innocent.grounds.walk.Edge(opened.composed().sited().land(), setting).told();
            final Roaming going = new AtWork(setting, opened.walking(), scene -> { }).told(new Flying(new Underneath(
                    setting, -30_000), opened.base().start(), new KeptOut(setting), opened.walking())).roaming(
                            new Scripted("CONTROL:1;W:6;@170:2;W:12"), Optional.empty(), new Skies(new Asked(0)));
            final double[] took = new double[4_000];
            int ticks = 0;
            while (!going.over()) {
                final long began = System.nanoTime();
                going.stepped(TICK);
                took[ticks++] = (System.nanoTime() - began) / 1e6;
            }
            final double[] sorted = Arrays.stream(took, 240, ticks).sorted().toArray();
            final double mean = Arrays.stream(sorted).average().orElseThrow();
            final Spot feet = setting.scene().frame(new Path("the figure")).at();
            System.out.printf(Locale.ENGLISH, "PIECE %s: a step %.3f ms, 99 in 100 under %.3f, %.3f at worst, of %d;"
                    + " the figure at %s%n", piece.said(), mean, sorted[(int) (sorted.length * 0.99)], sorted[sorted.length
                            - 1], sorted.length, feet);
            assertTrue(feet.along() > -250 * METRE && feet.along() < -200 * METRE, "stopped at the south edge: "
                    + feet);
            assertTrue(Math.abs(feet.up() - relief(piece).high(feet.across(), feet.along())) < 100, "on the ground");
            assertTrue(mean < 1.5, "a step took " + mean);
        }
    }

    @Test
    void aPieceIsLookedAtFromAsFarAndAsHighAsIsSaid() {
        final Relief land = relief(new Piece(Cutting.EDGE, 250, Set.of()));
        final TrueSize size = new TrueSize();
        final Vec3 middle = new Vec3(0, land.high(0, 0) + 400, 0);
        final Camera low = new Vantage(1_000, 5, 0).camera(land, size, 720, 1);
        assertEquals(100_000, low.eye().minus(middle).length(), 1e-3);
        assertEquals(100_000 * Math.sin(Math.toRadians(5)), low.eye().y() - middle.y(), 1e-3);
        assertTrue(low.eye().z() < 0, "from the south, facing north");
        assertEquals(size.field(720, 1), low.fieldOfView(), 1e-9);
        assertEquals(0.85 * 960, size.pixels(250, 8_000) * new Vantage(8_000, 45, 0).filling(size, 250, 960), 1e-6);
        assertEquals(2, new Vantage(100, 45, 0).filling(size, 250, 960), "never less than twice as large");
        assertThrows(IllegalArgumentException.class, () -> new Vantage(0, 5, 0));
    }

    @Test
    void theTechniquesAreOfferedTheTrueOneFirst() {
        final Techniques all = new Techniques();
        assertEquals("real", all.all().getFirst().name());
        assertEquals(all.all().size(), all.all().stream().map(Technique::name).distinct().count());
        assertEquals("baked", all.named(" BAKED").name());
        assertThrows(IllegalArgumentException.class, () -> all.named("painted"));
    }
}
