package melons.innocent.demos.aotai.road;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Scene;
import melons.innocent.demos.aotai.AoTaiBase;
import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.Earthly;
import melons.innocent.grounds.works.Sited;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.grounds.works.under.BoxTunnel;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.grounds.works.under.RoundTunnel;
import melons.innocent.grounds.works.under.SpiralTower;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.maps.aotai.road.RidgeGroundworks;
import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A variant of the ridge's base is the ridge as it was but where a section of the road lies, from what it is made of to
 * the scene that is walked in; and where one lies it is the road, its groundwork, or the land as they leave it. Passed
 * over where the elevation files have not been fetched.
 */
@Tag("slow")
class AoTaiRoadBaseTest {

    /** How many spots are looked at by each length of a groundwork. */
    private static final int MANY = 4;

    // known to fail: something 7 m over the ground, where only the road, its kerb or its barrier may be
    @Tag("failing")
    @Test
    void itIsTheRidgeAsItWasButWhereTheRoadLies() {
        final Path cache = Path.of(System.getProperty("elevation.cache", System.getProperty("user.home")
                + "/.innocent-melons/elevation/copernicus-glo30"));
        for (final String file : new String[] {"N33", "N34"}) {
            Assumptions.assumeTrue(Files.isRegularFile(cache.resolve("Copernicus_DSM_COG_10_" + file
                    + "_00_E107_00_DEM.tif")), "the elevation cache has not the files");
        }
        final Base ridge = new AoTaiBase().base();
        final Base road = new AoTaiRoadBase(ridge).base();
        assertNotEquals(ridge.title(), road.title());
        assertSame(ridge.natural(), road.natural());
        assertEquals(ridge.kinds(), road.kinds());
        assertEquals(ridge.composed(), road.composed());
        final Sited was = sited(ridge);
        final Composed composed = new Composed(road);
        final Sited is = composed.sited();
        assertEquals(was.plots(), is.plots());
        assertEquals(was.land().tiles(), is.land().tiles());
        for (double across = -3_100_000; across <= 3_100_000; across += 77_000) {
            for (double along = -1_500_000; along <= 1_500_000; along += 77_000) {
                final double x = across;
                final double z = along;
                // but where something is dug for the road
                if (is.relief().pads().stream().noneMatch(dug -> dug.holds(x, z))) {
                    assertEquals(was.relief().high(x, z), is.relief().high(x, z));
                }
            }
        }
        walked(composed);
        gone(composed, road.called().datum());
        joined(composed, road.called().datum());
        wound(composed, road.called().datum());
    }

    /** That what is stood on by each of its groundworks is what is answered there, those asked before the land. */
    private void walked(final Composed composed) {
        final Scene scene = composed.scene();
        final Underneath all = new Underneath(new InScene(scene, false), -1e6);
        Changes without = scene.changes();
        for (final Stretch one : composed.stretches()) {
            for (final Stretch.Laid laid : one.laid()) {
                without = without.gone(laid.name());
            }
        }
        final InScene unpaved = new InScene(without.scene(), false);
        final Underneath bare = new Underneath(unpaved, -1e6);
        final Earthly earthly = composed.earthly();
        final Random chance = new Random(4);
        int on = 0;
        // length by length along each: the box round all of it is mostly mountain
        final List<Bounds> lengths = composed.stretches().stream().flatMap(one -> one.dug().stream()).map(Dug::round)
                .toList();
        for (int k = 0; k < MANY * lengths.size(); k++) {
            final Bounds round = lengths.get(k % lengths.size());
            final double x = round.least().across() - 500 + chance.nextDouble() * (round.most().across() - round.least()
                    .across() + 1_000);
            final double z = round.least().along() - 500 + chance.nextDouble() * (round.most().along() - round.least()
                    .along() + 1_000);
            final double top = bare.under(x, z);
            assertTrue(earthly.at(new Spot(x, top - 1, z)).solid(), "ground just under what is stood on");
            if (earthly.at(new Spot(x, top + 1, z)).solid()) {
                // within the side of a pier, which leans too little to be stood on: whoever walks is kept out of it
                assertFalse(unpaved.barring(unpaved.figure(new Spot(x, top + 12, z))).isEmpty(), "nothing over it");
                continue;
            }
            final double over = all.under(x, z) - top;
            // none, or the road 20 cm over it, or that and the kerb or the barrier along it
            assertTrue(Math.abs(over) < 0.1 || over > 18.5 && over < 115, "the road over it or none: " + over);
            on += Math.abs(over - 20) < 1.5 ? 1 : 0;
        }
        assertTrue(on > lengths.size() * MANY / 8, "and it was looked at on the road: " + on);
    }

    /** That whoever goes through a tunnel of either kind has the road under them all the way, and room. */
    private void gone(final Composed composed, final double datum) {
        final InScene scene = new InScene(composed.scene(), false);
        final Underneath below = new Underneath(scene, -1e6);
        final Map<String, PlainWorks> works = works();
        int tunnels = 0;
        for (final Supporting one : new RidgeGroundworks().all()) {
            if (!(one instanceof BoxTunnel || one instanceof RoundTunnel)) {
                continue;
            }
            tunnels++;
            final Part part = one.supports().getFirst();
            for (double s = part.from() + 0.5; s < part.to() - 1; s += 2) {
                final List<List<Pose>> sides = works.get(part.of()).sides(100, s * 100, s * 100 + 50);
                final Pose left = sides.getFirst().getFirst();
                final Pose right = sides.getLast().getFirst();
                final double x = (left.x() + right.x()) / 2;
                final double z = (left.z() + right.z()) / 2;
                final double road = (left.up() + right.up()) / 2 - datum;
                assertEquals(road, below.under(x, z, road + 100), 1.5, "the road under them, in " + one.name());
                assertTrue(scene.barring(scene.figure(new Spot(x, road + 12, z))).isEmpty(), "room in " + one.name());
                assertTrue(below.under(x, z) > road + 500, "and something over them");
            }
        }
        assertEquals(30, tunnels);
    }

    /** That nothing is in the way from one groundwork to the next, all across the road: not by a hand's breadth. */
    private void joined(final Composed composed, final double datum) {
        final InScene scene = new InScene(composed.scene(), false);
        final Map<String, PlainWorks> works = works();
        final List<Supporting> all = new RidgeGroundworks().all();
        int joints = 0;
        for (int k = 0; k + 1 < all.size(); k++) {
            final Part one = all.get(k).supports().getFirst();
            final Part next = all.get(k + 1).supports().getFirst();
            if (!one.of().equals(next.of()) || Math.abs(one.to() - next.from()) > 0.01) {
                continue;
            }
            joints++;
            for (double s = one.to() - 1; s <= one.to() + 1; s += 0.1) {
                final List<List<Pose>> sides = works.get(one.of()).sides(100, s * 100, s * 100 + 10);
                final Pose left = sides.getFirst().getFirst();
                final Pose right = sides.getLast().getFirst();
                for (final double share : new double[] {0.15, 0.5, 0.85}) {
                    final Spot feet = new Spot(left.x() + share * (right.x() - left.x()), left.up() + share * (right
                            .up() - left.up()) - datum + 12, left.z() + share * (right.z() - left.z()));
                    assertTrue(scene.barring(scene.figure(feet)).isEmpty(), "the way out of " + one.name());
                }
            }
        }
        assertTrue(joints > 200, "and there are many: " + joints);
    }

    /** That whoever goes up or down a spiral tower has their own floor under them all the way, and room on it. */
    private void wound(final Composed composed, final double datum) {
        final InScene scene = new InScene(composed.scene(), false);
        final Underneath below = new Underneath(scene, -1e6);
        final Map<String, PlainWorks> works = works();
        int floors = 0;
        for (final Supporting one : new RidgeGroundworks().all()) {
            for (final Part part : one instanceof SpiralTower ? one.supports() : List.<Part>of()) {
                floors++;
                for (double s = part.from() + 0.05; s < part.to() - 0.2; s += 0.7) {
                    final List<List<Pose>> sides = works.get(part.of()).sides(100, s * 100, s * 100 + 10);
                    final Pose left = sides.getFirst().getFirst();
                    final Pose right = sides.getLast().getFirst();
                    // in the middle; or in either lane, where the road is for both ways and has nobody in its middle
                    for (final double share : part.of().startsWith("Both ways") ? new double[] {0.28, 0.72}
                            : new double[] {0.5}) {
                        final double x = left.x() + share * (right.x() - left.x());
                        final double z = left.z() + share * (right.z() - left.z());
                        final double road = left.up() + share * (right.up() - left.up()) - datum;
                        assertEquals(road, below.under(x, z, road + 100), 2, "the floor under them, of " + part.name());
                        assertTrue(scene.barring(scene.figure(new Spot(x, road + 12, z))).isEmpty(), "room on " + part
                                .name());
                    }
                }
            }
        }
        // none, for no tower is left: the road winds up and down the mountain's side instead
        assertEquals(0, floors);
    }

    /** The plain sections' works: forks have no tunnels. */
    private Map<String, PlainWorks> works() {
        return new RidgeRoads().map().sections().stream().filter(one -> one.section().works() instanceof PlainWorks)
                .collect(Collectors.toMap(one -> one.section().name(), one -> (PlainWorks) one.section().works()));
    }

    private Sited sited(final Base base) {
        return new Sited(base.natural(), base.kinds(), base.composed(), base.lettings());
    }
}
