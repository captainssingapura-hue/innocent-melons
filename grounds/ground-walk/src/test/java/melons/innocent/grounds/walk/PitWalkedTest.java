package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Pad;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.TileAt;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pits dug in each other where four tiles of a land meet: one shape, drawn and walked on. */
class PitWalkedTest {

    private final Relief natural = new Relief();
    private final double deep = natural.made(60_000, 120_000) - 700;
    private final Relief relief = natural.with(List.of(new Pad(60_150, 120_230, 1_330, 970, deep, 1, 6_000), new Pad(
            61_900, 120_100, 400, 1_210, deep - 300, 1, 6_000)));
    private final Stacked land = new Stacked(relief);

    private double said(final double across, final double along) {
        return relief.pads().stream().mapToDouble(pad -> pad.high(across, along)).reduce(natural.made(across, along),
                Math::min);
    }

    @Test
    void whatIsWalkedOnIsTheLandLessWhatIsDug() {
        final Underneath below = new Underneath(new InScene(land.scene(), false), -100_000);
        final Random chance = new Random(5);
        int dug = 0;
        for (int k = 0; k < 4_000; k++) {
            final double x = 60_000 + 4_000 * (2 * chance.nextDouble() - 1);
            final double z = 120_000 + 4_000 * (2 * chance.nextDouble() - 1);
            assertEquals(said(x, z), below.under(x, z), 0.5, "at " + x + ", " + z);
            dug += said(x, z) < natural.made(x, z) - 1 ? 1 : 0;
        }
        assertTrue(dug > 400, "and it was asked over the pits: " + dug);
    }

    @Test
    void whatIsDrawnIsTheSameAndNothingStandsOverIt() {
        for (final int times : new int[] {1, 2}) {
            for (final TileAt at : land.blocks(times).tiles()) {
                final Spot corner = land.blocks(times).corner(at);
                final double size = relief.tile() * times;
                if (Math.abs(corner.across() + size / 2 - 60_000) > size || Math.abs(corner.along() + size / 2
                        - 120_000) > size) {
                    continue;
                }
                for (final Sheet sheet : land.faces(at, times).sheets()) {
                    for (final Patch patch : sheet.patches()) {
                        for (final Spot own : patch.corners()) {
                            final Spot spot = own.plus(corner);
                            final double most = relief.pads().stream().mapToDouble(pad -> pad.high(spot.across(), spot
                                    .along())).min().orElseThrow();
                            assertTrue(spot.up() <= most + 1e-4, "over what is dug there, " + spot);
                            if (times == 1) {
                                // a skirt goes no lower than its tile's foot, though the surface may
                                assertTrue(spot.up() <= Math.max(corner.up(), said(spot.across(), spot.along())) + 1e-4,
                                        "over it, " + spot);
                            }
                        }
                    }
                }
            }
        }
    }
}
