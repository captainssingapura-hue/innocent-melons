package melons.innocent.testkit;

import com.example.fxsuite.texture.materials.Materials;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Sites laid out round small things and great ones: all on the map, the thing on ground of its own, its front clear.
 */
class LaidOutTest {

    private static final double REACH = 100_000;
    private final List<Plot> things = List.of(new Plot(-120, 120, -95, 95), new Plot(-6_720, 6_720, -1_025, 180),
            new Plot(-1_550, 4_600, -3_000, 3_000), new Plot(-3_000, 1_900, -16_930, 16_930));

    @Test
    void whateverIsLaidIsOnTheMapAndTheSameEachTime() {
        for (final Site site : Site.values()) {
            for (final Plot thing : things) {
                final List<LaidOut.Layer> layers = new LaidOut(site, thing, 0, REACH).layers();
                layers.forEach(layer -> layer.plots().forEach(plot -> assertTrue(plot.reach() < REACH
                        && plot.left() < plot.right() && plot.back() < plot.front(), site + ": " + plot)));
                assertEquals(layers, new LaidOut(site, thing, 0, REACH).layers());
            }
        }
    }

    @Test
    void aThingInACityIsOnPavementAndNoStreetLineRunsUnderAnyBlock() {
        for (final Plot thing : things) {
            final List<LaidOut.Layer> layers = new LaidOut(Site.CITY, thing, 0, REACH).layers();
            final List<Plot> blocks = layers.get(1).plots();
            assertEquals(1, blocks.stream().filter(block -> block.meets(thing)).count());
            assertTrue(blocks.stream().anyMatch(block -> block.left() < thing.left() && block.right() > thing.right()
                    && block.back() < thing.back() && block.front() > thing.front() + 700), thing + "");
            assertTrue(layers.getFirst().plots().stream().noneMatch(line -> blocks.stream().anyMatch(line::meets)));
            layers.stream().skip(3).forEach(layer -> assertTrue(layer.plots().stream().noneMatch(thing::meets)));
        }
    }

    @Test
    void noFieldOfAVillageIsPloughedUpToTheHouse() {
        for (final Plot thing : things) {
            final LaidOut.Layer earth = new LaidOut(Site.VILLAGE, thing, 0, REACH).layers().getFirst();
            assertTrue(earth.of() instanceof Materials.Topsoil && earth.plots().size() > 20, "" + earth.plots().size());
            assertEquals(1, earth.plots().stream().filter(thing::meets).count(), "the yard alone");
        }
    }
}
