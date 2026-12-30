package melons.innocent.grounds.walk;

import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.core.Pad;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.growing.Grounds;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/** Far off a land is cut by what is dug in it as whoever digs it tells it from there, and near by as it is. */
class CutFarTest {

    private static final double FAR = 900;

    private final Dug fine = pad(9_000);
    private final Dug coarse = pad(8_900);
    private final List<Double> asked = new ArrayList<>();

    private Dug pad(final double level) {
        return new Pad(-10_000, 5_000, 1_500, 1_500, level, 0.7, 600);
    }

    private Stacked land(final boolean wooded) {
        final DoubleFunction<List<Dug>> told = off -> {
            asked.add(off);
            return List.of(coarse);
        };
        return new Stacked(new Relief(new Grove(wooded), 80_000, 80_000, 20_000, 2_500).with(List.of(fine)),
                new Grounds(), told);
    }

    private Block block(final int finer) {
        return finer == 0 ? new Block(1, -20_000, 0, 20_000, 0) : new Block(block(finer - 1), -20_000, 0);
    }

    @Test
    void aFarBlockIsCutByWhatIsToldFromThereAndANearOneByWhatIsDug() {
        for (final boolean wooded : new boolean[] {true, false}) {
            final Sighted seen = new Sighted(land(wooded), FAR, 3);
            assertEquals(List.of(coarse), List.copyOf(seen.shape(block(0)).pads()));
            assertEquals(List.of(coarse), List.copyOf(seen.shape(block(1)).pads()));
            assertEquals(List.of(fine), List.copyOf(seen.shape(block(2)).pads()), "near the eye it is as it is dug");
        }
    }

    @Test
    void itIsAskedOnceAndNotAgainWhenTheLandIsCoveredOtherwise() {
        final Stacked land = land(true);
        assertEquals(List.of(), asked, "not before far land is drawn");
        land.far();
        land.far();
        assertEquals(List.of(coarse), List.copyOf(land.having(new Grove(false)).far().pads()));
        assertEquals(1, asked.size());
    }

    @Test
    void aLandOfWhichNobodyTellsItOtherwiseIsCutAsItIs() {
        final Relief relief = land(true).relief();
        assertSame(relief.pads(), new Stacked(relief).far().pads());
    }
}
