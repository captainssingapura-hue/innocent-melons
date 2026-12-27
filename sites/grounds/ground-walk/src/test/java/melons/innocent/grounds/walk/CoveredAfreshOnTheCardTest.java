package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A land covered otherwise while it is drawn: it is as it was until each block is made again, and nothing is missing. */
class CoveredAfreshOnTheCardTest {

    /** A gentle slope, all of one ground. */
    private record Sloping(Ground all) implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 5_000 + across / 20;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return all;
        }
    }

    private final Stacked meadow = new Stacked(new Relief(new Sloping(Ground.GRASS), 80_000, 80_000, 20_000, 2_500));
    private final Camera camera = new Orbit(new Vec3(0, 5_000, 0), 30, 50, 40_000).camera(48, 10);

    private int[] drawn(final Canvas canvas, final Laid laid, final LandPlace land) {
        canvas.drawn(new Vec3(0, 0, 0), new Framed(laid, camera, new Daylight().light()).filling(1.6), pass -> land.drawn(
                pass, camera));
        return canvas.pixels();
    }

    private void settled(final LandPlace land) {
        land.loaded(camera);
        while (!land.settled()) {
            Thread.onSpinWait();
            land.loaded(camera);
        }
    }

    @Test
    void itIsAsItWasTillItIsMadeAgainAndThenAsItIsCoveredNow() {
        final Laid laid = new Laid();
        try (Card card = new Card(); Canvas canvas = card.canvas(320, 200);
             LandPlace land = new LandPlace(card, laid, meadow, Optional.empty(), "a slope")) {
            settled(land);
            final int[] green = drawn(canvas, laid, land);

            land.covered(meadow.having(new Sloping(Ground.SNOW)));
            assertFalse(land.settled());
            assertArrayEquals(green, drawn(canvas, laid, land), "nothing is taken away before there is something else");

            settled(land);
            final int[] white = drawn(canvas, laid, land);
            assertTrue(red(white) > red(green), "the snow is whiter than the grass");

            land.covered(meadow);
            settled(land);
            assertArrayEquals(green, drawn(canvas, laid, land), "put back, it is the very land it was");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** How red a picture is, at its middle. */
    private int red(final int[] picture) {
        return picture[picture.length / 2 + 160] >> 16 & 0xff;
    }
}
