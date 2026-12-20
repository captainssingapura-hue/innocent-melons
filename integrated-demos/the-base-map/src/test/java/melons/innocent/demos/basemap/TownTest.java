package melons.innocent.demos.basemap;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Place;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.works.Borne;
import melons.innocent.grounds.works.Furniture;
import melons.innocent.grounds.works.Sited;
import melons.innocent.testkit.umbrella.AtWork;
import melons.innocent.towers.core.Tower;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The town on the base map, with no window: what stands where, and how far the land falls under each; no two
 * groundworks overlapping; nothing in the river's channel; every bearing borne; everything let; every lamp on the
 * paving, before no way in and overlapping nothing; the base and its scene made, and the bot walked along a street
 * and into a shop, timed.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TownTest {

    /** A step of the engine, of a second. */
    private static final double TICK = 1.0 / 120;
    /** How far from the channel's middle line its cut reaches, centimetres: the relief's own valley half-width. */
    private static final double CHANNEL = 12_000;

    private OnTheBaseMap built;
    private Sited sited;
    private Scene scene;

    @BeforeAll
    void sitedOnce() {
        final long began = System.nanoTime();
        built = new OnTheBaseMap(new Tower());
        sited = new Sited(built.rim().natural(), built.kinds(), built.composed(), built.lettings(),
                built.furniture());
        final long made = System.nanoTime();
        scene = sited.scene();
        System.out.printf(Locale.ROOT, "TOWN sited in %.0f ms, its scene made in %.0f ms, %d things%n",
                (made - began) / 1e6, (System.nanoTime() - made) / 1e6, scene.things().size());
    }

    /** Where a plot's groundwork lies on the land. */
    private Bounds laid(final Sited.Plot plot) {
        final Bounds block = sited.block(plot);
        final Spot at = new Spot(plot.site().across(), 0, plot.site().along());
        return new Bounds(block.least().plus(at), block.most().plus(at));
    }

    @Test
    void whatStandsWhereAndHowFarTheLandFallsUnderEach() {
        assertEquals(1 + 12 + 12, sited.plots().size(), "the rim's house, twelve rows and twelve towers");
        for (final Sited.Plot plot : sited.plots()) {
            final Bounds laid = laid(plot);
            double least = Double.MAX_VALUE;
            double most = -Double.MAX_VALUE;
            for (double x = laid.least().across(); x <= laid.most().across(); x += 100) {
                for (double z = laid.least().along(); z <= laid.most().along(); z += 100) {
                    least = Math.min(least, built.rim().natural().natural(x, z));
                    most = Math.max(most, built.rim().natural().natural(x, z));
                }
            }
            System.out.printf(Locale.ROOT, "TOWN %-48s at %7.1f %7.1f m, %5.1f by %5.1f m, land %6.2f to %6.2f m,"
                    + " foot %6.2f m, fill to %4.2f m%n", plot.name(), plot.site().across() / 100,
                    plot.site().along() / 100, (laid.most().across() - laid.least().across()) / 100,
                    (laid.most().along() - laid.least().along()) / 100, least / 100, most / 100,
                    plot.site().foot() / 100, (plot.site().foot() - least) / 100);
            // the rim's house stands on piers over a slope, as it always has
            assertTrue(plot.name().equals("the house on the rim") || plot.site().foot() - least < 400,
                    plot.name() + " wants no more than 4 m of fill");
        }
    }

    @Test
    void noTwoGroundworksOverlap() {
        final List<Sited.Plot> all = sited.plots();
        for (int one = 0; one < all.size(); one++) {
            for (int other = one + 1; other < all.size(); other++) {
                final Bounds a = laid(all.get(one));
                final Bounds b = laid(all.get(other));
                final boolean apart = a.most().across() <= b.least().across() || b.most().across() <= a.least()
                        .across() || a.most().along() <= b.least().along() || b.most().along() <= a.least().along();
                assertTrue(apart, all.get(one).name() + " and " + all.get(other).name());
            }
        }
    }

    @Test
    void nothingStandsInTheRiversChannel() {
        for (final Sited.Plot plot : sited.plots()) {
            final Bounds laid = laid(plot);
            for (final double x : List.of(laid.least().across(), laid.most().across())) {
                for (final double z : List.of(laid.least().along(), laid.most().along())) {
                    assertTrue(Math.abs(x - z) / Math.sqrt(2) > CHANNEL, plot.name() + " reaches into the channel");
                }
            }
        }
    }

    @Test
    void everyBearingIsBorneAndEverythingIsLet() {
        for (final Sited.Plot plot : sited.plots()) {
            assertEquals(List.of(), new Borne(sited.bears(plot), sited.anchors(plot), sited.relief(), plot.site())
                    .problems(), plot.name());
        }
        final int let = built.lettings().all().size();
        assertEquals(let, sited.tenants().orElseThrow().all().size(), "every letting set in its row");
        assertEquals(let, built.town().addresses().stream().distinct().count(), "no address said twice");
    }

    @Test
    void everyLampStandsOnThePavingBeforeNoWayInAndOverlappingNothing() {
        final List<Furniture.Standing> lamps = built.furniture().standing();
        assertTrue(lamps.size() >= 12, "lamps: " + lamps.size());
        for (final Furniture.Standing lamp : lamps) {
            final Spot foot = new Spot(lamp.across(), lamp.foot(), lamp.along());
            assertTrue(sited.plots().stream().anyMatch(plot -> meets(plot.work(), foot.plus(new Spot(0, -3, 0)))),
                    lamp.name() + " on a street's paving");
            final double reach = lamp.name().contains("north") ? -150 : 150;
            for (final Bounds box : List.of(box(lamp, -7, 7, 1, 630, -7, 7), box(lamp, -34, 34, 601, 611,
                    reach - 19, reach + 19))) {
                for (final Path other : scene.solids(new Place(box), 0)) {
                    if (!other.thing().equals(lamp.name())) {
                        assertFalse(scene.standing(other).meets(box), lamp.name() + " meets " + other);
                    }
                }
            }
        }
    }

    private boolean meets(final String thing, final Spot spot) {
        final Bounds box = new Bounds(spot.minus(new Spot(1, 1, 1)), spot.plus(new Spot(1, 1, 1)));
        return scene.solids(new Place(box), 0).stream().filter(path -> path.thing().equals(thing))
                .anyMatch(path -> scene.standing(path).meets(box));
    }

    private Bounds box(final Furniture.Standing lamp, final double west, final double east, final double low,
                       final double high, final double south, final double north) {
        return new Bounds(new Spot(lamp.across() + west, lamp.foot() + low, lamp.along() + south),
                new Spot(lamp.across() + east, lamp.foot() + high, lamp.along() + north));
    }

    @Test
    void theBotWalksTheLowerStreetAndIntoATeaShopTimed() {
        // the lower street's gap runs east from -790 m at -1040 m; its north rows' fronts are at -1033 m
        final List<Long> along = walked("-785,-1040,90,1", "SHIFT+W:6;:0.5");
        final List<Long> into = walked("-787.75,-1036.5,0,1", "SHIFT+W:3;:0.5");
        say("along the lower street", along);
        say("into its first tea shop", into);
    }

    private void say(final String what, final List<Long> nanos) {
        final List<Long> sorted = nanos.stream().sorted().toList();
        System.out.printf(Locale.ROOT, "TOWN a step %s: median %.3f ms, a tenth over %.3f ms, most %.3f ms%n", what,
                sorted.get(sorted.size() / 2) / 1e6, sorted.get(sorted.size() * 9 / 10) / 1e6, sorted.getLast() / 1e6);
    }

    private List<Long> walked(final String start, final String script) {
        final InScene setting = new InScene(scene, false);
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        final Roaming going = new AtWork(setting, engines, done -> { }).told(new Flying(new Underneath(setting,
                -1_000_000), start, new KeptOut(setting), engines)).roaming(new Scripted(script), Optional.empty(),
                new Skies(new Asked(0)));
        final List<Long> nanos = new ArrayList<>();
        Spot at = new Spot(0, 0, 0);
        while (!going.over()) {
            final long began = System.nanoTime();
            going.stepped(TICK);
            nanos.add(System.nanoTime() - began);
            at = setting.scene().frame(new Path("the figure")).at();
        }
        final Optional<Path> in = setting.scene().space(at.plus(new Spot(0, 100, 0)));
        System.out.printf(Locale.ROOT, "TOWN the bot ends at %.1f %.1f %.1f m, in %s%n", at.across() / 100,
                at.up() / 100, at.along() / 100, in.map(Path::toString).orElse("nothing"));
        return nanos;
    }
}
