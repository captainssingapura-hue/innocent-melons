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

import java.util.Optional;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A round tunnel under a ridge, with a box at either end: hollow within its lining, and the land over it untouched. */
class RoundTunnelTest {

    /** A ridge across the road's way, so high over it where it is highest. */
    private record Ridge(double high) implements Heights {

        @Override
        public double high(final double across, final double along) {
            return high - 0.5 * Math.abs(along);
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    private final List<Part> part = List.of(new Part("a road", 20, 60));
    private final RoundTunnel tunnel = new RoundTunnel("under the ridge", part, 5, 2.5, 0.5, 0.5, new RoundTunnel.Mouth(
            5.7, 0.5));

    /** The underside of a road, from so far along to so far. */
    private List<Strip> road(final int from, final int to) {
        final List<Spot> left = new ArrayList<>();
        final List<Spot> right = new ArrayList<>();
        for (int z = from; z <= to; z += 400) {
            left.add(new Spot(0, -50, z));
            right.add(new Spot(705, -50, z));
        }
        return List.of(new Strip(left, right));
    }

    private Relief land(final double high) {
        return new Relief(new Ridge(high), 400_000, 400_000, 100_000, 1_000);
    }

    private BuiltRound built() {
        return new BuiltRound(tunnel, new Bed(tunnel, road(-2_000, 2_000)).strip());
    }

    @Test
    void oneFitsWhereThereIsRockOverItAndIsReadAsItIsWritten() {
        assertEquals(List.of(), new FittedRound(tunnel, road(-2_000, 2_000), land(2_200), 0).problems());
        assertEquals(tunnel, new SupportingText().read(new SupportingText().text(tunnel, "found")));
        assertTrue(new FittedRound(tunnel, road(-2_000, 2_000), land(1_800), 0).problems().getFirst().startsWith(
                "there is only"));
        final RoundTunnel narrow = new RoundTunnel("narrow", part, 4, 1.5, 0.5, 0.5, tunnel.mouth());
        assertTrue(new FittedRound(narrow, road(-2_000, 2_000), land(2_200), 0).problems().getFirst().contains(
                "lorry"));
        assertThrows(IllegalArgumentException.class, () -> new RoundTunnel("sunk", part, 5, 6, 0.5, 0.5, tunnel
                .mouth()));
        assertThrows(IllegalArgumentException.class, () -> new RoundTunnelText().read(
                "round one\nsupports 0 1 a road"));
    }

    @Test
    void itIsHollowWithinItsLiningAndOnItsFloor() {
        final List<Umbrella> solids = built().solid().solids();
        final double middle = -20 + 250;
        for (int degrees = 0; degrees < 360; degrees += 5) {
            final double x = Math.sin(Math.toRadians(degrees));
            final double y = Math.cos(Math.toRadians(degrees));
            assertTrue(in(solids, new Spot(352.5 + 525 * x, middle + 525 * y, 130)), "its lining, all round");
            final boolean floor = middle + 480 * y < -20 && middle + 480 * y > -70;
            if (middle + 480 * y > -20 || middle + 480 * y < -71) {
                assertFalse(in(solids, new Spot(352.5 + 480 * x, middle + 480 * y, 130)), "nothing within it");
            }
            assertTrue(!floor || in(solids, new Spot(352.5 + 480 * x, middle + 480 * y, 130)), "but its floor");
        }
        assertTrue(in(solids, new Spot(352.5 + 430, middle, 1_980)), "a wall beside where it opens");
        assertFalse(in(solids, new Spot(352.5 + 390, middle, 1_980)), "and it is open");
    }

    @Test
    void allThatIsInItIsGoneAndNothingOverIt() {
        final List<Dug> dug = built().dug().lengths();
        assertEquals(built().solid().solids().size(), dug.size(), "length by length, as it is itself");
        assertTrue(gone(dug, new Spot(352.5, 230, 0)));
        assertFalse(gone(dug, new Spot(352.5, 230 + 551, 0)));
        assertTrue(gone(dug, new Spot(352.5, 230, 2_010)), "and on into what it opens into");
        dug.forEach(one -> assertEquals(Double.POSITIVE_INFINITY, one.high(352.5, 0), "the land's top is as it was"));
    }

    @Test
    void theBoxAtItsEndIsDugOutOverItAndHighEnoughToHideIt() {
        final BoxTunnel.Behind last = new BoxTunnel.Behind(false, true);
        final List<Strip> under = road(-4_000, -2_000);
        final BoxTunnel box = new ProposedBox("at its mouth", List.of(new Part("a road", 0, 20)), last, under, land(
                2_200), 0).found();
        assertEquals(List.of(), new FittedBox(box, under, land(2_200), 0).problems());
        assertTrue(box.windows().isEmpty());
        assertTrue(box.top() > tunnel.middle() + tunnel.bored(), "what is dug begins over the lining");
        assertEquals(box, new SupportingText().read(new SupportingText().text(box, "found")));
        final List<Dug> dug = new BuiltBox(box, new Bed(box, under).strip()).dug().lengths();
        final double behind = dug.stream().mapToDouble(one -> one.high(352.5, -2_000 + 50)).min().orElseThrow();
        assertEquals(-20 + 100 * box.top() + 50, behind, 1, "up and away from its end");
        assertEquals(Double.POSITIVE_INFINITY, dug.stream().mapToDouble(one -> one.high(352.5, -4_050)).min()
                .orElseThrow(), "and not where the road comes in");
    }

    private boolean gone(final List<Dug> dug, final Spot spot) {
        return dug.stream().anyMatch(one -> one.gone(spot));
    }

    private boolean in(final List<Umbrella> solids, final Spot spot) {
        return solids.stream().anyMatch(one -> one.form().orElseThrow().off(spot).far() <= 0);
    }

    @Test
    void whatIsOverItIsTheLandsAndOnlyAWallThatComesOutOfItIsNot() {
        final Grounds grounds = new GroundBlocks(land(2_200), Map.of("it", built().takes())).grounds();
        for (int along = -1_990; along < 2_000; along += 199) {
            assertEquals(Optional.empty(), grounds.at(352.5, along, land(2_200).natural(352.5, along)));
        }
        assertEquals("it", grounds.at(352.5, 1_990, 700).orElseThrow().of(), "land too low to hide the wall");
        assertEquals(Optional.empty(), grounds.at(352.5, 0, 700), "and yet only the wall");
    }
}
