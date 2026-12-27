package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A land with much dug in it is as high at every spot as if each cut were asked in turn. */
class CutsTest {

    private final Relief natural = new Relief();

    /** Pits turned every way, over each other here and there, across the middle of the land and its squares. */
    private List<Dug> pits() {
        final List<Dug> pits = new ArrayList<>();
        for (int k = 0; k < 60; k++) {
            final double turn = 0.37 * k;
            pits.add(new Pad(-60_000 + 2_100 * k, 9_000 * Math.sin(turn), 700 + 40 * k, 400, -300 - 10 * k, 1.5, 250,
                    new Facing(Math.sin(turn), Math.cos(turn))));
        }
        return pits;
    }

    /** A cutting that climbs, of flat pieces end to end. */
    private Dug cutting(final double from) {
        final List<Flat> pieces = new ArrayList<>();
        for (int k = 0; k < 6; k++) {
            final double here = from + 1_300 * k;
            final double next = here + 1_300;
            pieces.add(new Flat(List.of(new Spot(here, -500 + 20 * k, -200), new Spot(next, -480 + 20 * k, -200),
                    new Spot(next, -480 + 20 * k, 200), new Spot(here, -500 + 20 * k, 200))));
        }
        return new Trench(pieces);
    }

    private double inTurn(final List<Dug> cuts, final double across, final double along) {
        return cuts.stream().mapToDouble(cut -> cut.high(across, along)).reduce(natural.natural(across, along),
                Math::min);
    }

    @Test
    void theLandIsAsHighAsIfEveryCutWereAsked() {
        final List<Dug> cuts = pits();
        cuts.add(cutting(-9_000));
        cuts.add(new Pool(new Pad(31_000, -4_000, 2_000, 3_000, -700, 1, 0), -500));
        final Relief land = natural.with(cuts);

        int lower = 0;
        for (double across = -70_000; across <= 80_000; across += 625) {
            for (double along = -12_500; along <= 12_500; along += 625) {
                assertEquals(inTurn(cuts, across, along), land.high(across, along));
                lower += land.high(across, along) < land.natural(across, along) ? 1 : 0;
            }
        }
        assertTrue(lower > 500, "many of the spots are in a cut: " + lower);
    }

    @Test
    void soItIsOnTheVeryEdgeOfEachCut() {
        final List<Dug> cuts = pits();
        final Relief land = natural.with(cuts);

        for (final Dug cut : cuts) {
            final Bounds round = cut.round();
            final List<Spot> edge = new ArrayList<>(List.of(round.least(), round.most()));
            cut.flats().forEach(flat -> edge.addAll(flat.corners()));
            for (final Spot at : edge) {
                assertEquals(inTurn(cuts, at.across(), at.along()), land.high(at.across(), at.along()));
            }
        }
    }

    @Test
    void whatIsDugIsStillAllThereInItsOrder() {
        final List<Dug> cuts = pits();

        assertEquals(cuts, natural.with(cuts).pads());
        assertEquals(natural.with(cuts), natural.with(cuts));
    }
}
