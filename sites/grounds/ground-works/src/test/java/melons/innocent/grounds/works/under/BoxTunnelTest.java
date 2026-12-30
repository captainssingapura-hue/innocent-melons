package melons.innocent.grounds.works.under;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.core.growing.GroundBlocks;
import melons.innocent.grounds.core.growing.Grounds;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A box tunnel in a hillside: there is room in it, light comes in on the valley's side, and the land is kept out. */
class BoxTunnelTest {

    /** A hillside that falls by so much for each metre to the right, nine metres over the road's middle. */
    private record Hillside(double falls) implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 900 - falls * (across - 350);
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.FOREST;
        }
    }

    private static final BoxTunnel.Behind CUTTING = new BoxTunnel.Behind(false, false);

    private final List<Part> part = List.of(new Part("a road", 0, 40));
    private final List<Strip> under = List.of(road());

    /** The underside of forty metres of road, half a metre in the ground. */
    private Strip road() {
        final List<Spot> left = new ArrayList<>();
        final List<Spot> right = new ArrayList<>();
        for (int z = -2_000; z <= 2_000; z += 400) {
            left.add(new Spot(0, -50, z));
            right.add(new Spot(700, -50, z));
        }
        return new Strip(left, right);
    }

    private Relief land(final double falls) {
        return new Relief(new Hillside(falls), 400_000, 400_000, 100_000, 1_000);
    }

    private BoxTunnel found(final double falls) {
        return new ProposedBox("in the hillside", part, CUTTING, under, land(falls), 0).found();
    }

    private List<String> problems(final BoxTunnel box) {
        return new FittedBox(box, under, land(0.5), 0).problems();
    }

    @Test
    void oneIsProposedWithWindowsToTheValleyThatFitsAndIsReadAsItIsWritten() {
        final BoxTunnel box = found(0.5);
        assertEquals(List.of(), problems(box));
        assertTrue(box.windows().orElseThrow().right());
        assertEquals(9, box.windows().orElseThrow().many(), "each of three metres and one to the next");
        assertEquals(Ground.FOREST, box.cover().with());
        assertEquals(box, new SupportingText().read(new SupportingText().text(box, "found")));
        assertEquals(List.of(box, box), new SupportingText().all(new SupportingText().text(box, "one") + "\n"
                + new SupportingText().text(box, "and another")));
        assertFalse(found(-0.5).windows().orElseThrow().right(), "and on the left, where the valley is there");
        assertEquals(Optional.empty(), found(0).windows(), "none, where the land is as high on either side");
    }

    @Test
    void itIsWhatItIsSaidToBe() {
        final BoxTunnel box = found(0.5);
        final Strip bed = new Bed(box, under).strip();
        final BuiltBox built = new BuiltBox(box, bed);
        final var solids = built.solid().solids();
        // its surface is 20 cm under the road, and a verge wider on either side
        final double floor = -20;
        final double middle = 2_000 - 100 * (box.windows().orElseThrow().from() + 1.5);
        for (final double high : new double[] {1, 200, 569}) {
            assertFalse(in(solids, new Spot(350, floor + high, middle)), "room for who goes through it");
        }
        assertTrue(in(solids, new Spot(350, floor - 10, middle)), "its floor");
        assertTrue(in(solids, new Spot(350, floor + 600, middle)), "its roof");
        assertTrue(in(solids, new Spot(350, floor + 700, middle)), "the earth on that");
        assertFalse(in(solids, new Spot(350, floor + 740, middle)), "and no more");
        assertTrue(in(solids, new Spot(-75, floor + 300, middle)), "its wall to the hill");
        assertFalse(in(solids, new Spot(775, floor + 300, middle)), "a window in the other");
        assertTrue(in(solids, new Spot(775, floor + 100, middle)), "with a wall under it");
        assertTrue(in(solids, new Spot(775, floor + 500, middle)), "and over it");
        assertTrue(in(solids, new Spot(775, floor + 300, middle - 200)), "and one to the next");
    }

    @Test
    void theLandIsDugToItsFloorAndNoFurtherThanItHasToBe() {
        final BoxTunnel box = found(0.5);
        final BuiltBox built = new BuiltBox(box, new Bed(box, under).strip());
        final List<Dug> dug = built.dug().lengths();
        assertEquals(built.solid().solids().size(), dug.size(), "length by length, as it is itself");
        assertEquals(-70, high(dug, 350, 0), 0.01, "under its floor");
        assertEquals(-20 + 110 + 0.02 * 100, high(dug, 800 + 100, 0), 0.5, "a ledge under its windows");
        assertEquals(-20 + 730 + 100, high(dug, -100 - 100, 0), 0.5, "up the hill from the top of it");
        assertEquals(Double.POSITIVE_INFINITY, high(dug, 5_000, 0), "nothing far off");
    }

    @Test
    void oneThatDoesNotFitIsSaidNotTo() {
        final BoxTunnel box = found(0.5);
        final BoxTunnel.Beside near = new BoxTunnel.Beside(box.left().high(), List.of(new BoxTunnel.Slope(0, 1, 0.5)));
        assertTrue(problems(with(box, near, box.right())).getFirst().startsWith("where the land is dug away on its"));
        final BoxTunnel.Beside high = new BoxTunnel.Beside(3, box.right().slopes());
        assertTrue(problems(with(box, box.left(), high)).contains("there is land before its windows"));
        assertThrows(IllegalArgumentException.class, () -> new BoxTunnel("low", part, 4, box.concrete(), box.cover(),
                box.windows(), box.left(), box.right(), CUTTING));
        assertThrows(IllegalStateException.class, () -> found(8), "a cliff");
    }

    private BoxTunnel with(final BoxTunnel box, final BoxTunnel.Beside left, final BoxTunnel.Beside right) {
        return new BoxTunnel(box.name(), part, box.high(), box.concrete(), box.cover(), box.windows(), left, right,
                box.behind());
    }

    private double high(final List<Dug> dug, final double across, final double along) {
        return dug.stream().mapToDouble(one -> one.high(across, along)).min().orElseThrow();
    }

    private boolean in(final List<Umbrella> solids, final Spot spot) {
        return solids.stream().anyMatch(one -> one.form().orElseThrow().off(spot).far() <= 0);
    }

    @Test
    void theEarthOnItsRoofIsDeepEnoughForWhatGrowsLowAndAllElseThatIsDugForItIsBare() {
        final BoxTunnel box = found(0.5);
        final Relief land = land(0.5);
        final Grounds grounds = new GroundBlocks(land, Map.of("it", new BuiltBox(box, new Bed(box, under).strip())
                .takes())).grounds();
        final Grounds.Owned roof = grounds.at(350, 0, land.natural(350, 0)).orElseThrow();
        assertEquals(-20 + 100 * box.top(), roof.left().up(), 0.01);
        assertFalse(roof.left().woods());
        assertEquals(Double.POSITIVE_INFINITY, roof.left().under(), "under the open sky");
        for (final double across : new double[] {-75, -200, 775, 900}) {
            final Grounds.Owned beside = grounds.at(across, 0, land.natural(across, 0)).orElseThrow();
            assertTrue(beside.left().under() <= beside.left().up(), "bare " + across);
        }
        assertEquals(Optional.empty(), grounds.at(5_000, 0, land.natural(5_000, 0)));
    }
}
