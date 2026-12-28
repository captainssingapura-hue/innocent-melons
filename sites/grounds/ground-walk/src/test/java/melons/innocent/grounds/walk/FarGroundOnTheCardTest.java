package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bench.Dial;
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

/** Land drawn by one picture of its ground is much as it is patch by patch; and put back, it is the very same. */
class FarGroundOnTheCardTest {

    /** A gentle slope of one ground, but for one corner of it, which is of another. */
    private record Cornered(Ground all, Ground corner) implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 5_000 + across / 20;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return all;
        }

        @Override
        public Ground cover(final double across, final double along, final double high, final double upward) {
            return across > 5_000 && along > 10_000 ? corner : all;
        }
    }

    private final Stacked land = new Stacked(new Relief(new Cornered(Ground.FOREST, Ground.SNOW), 80_000, 80_000,
            20_000, 2_500));
    private final Camera camera = new Orbit(new Vec3(0, 5_000, 0), 30, 50, 60_000).camera(48, 10);

    private int[] drawn(final Canvas canvas, final Laid laid, final LandPlace place) {
        place.loaded(camera);
        while (!place.settled()) {
            Thread.onSpinWait();
            place.loaded(camera);
        }
        canvas.drawn(new Vec3(0, 0, 0), new Framed(laid, camera, new Daylight().light()).filling(1.6), pass -> place
                .drawn(pass, camera));
        return canvas.pixels();
    }

    /** How far two pictures' greens are apart, on the mean, of 255. */
    private double apart(final int[] one, final int[] other) {
        double sum = 0;
        for (int pixel = 0; pixel < one.length; pixel++) {
            sum += Math.abs((one[pixel] >> 8 & 0xff) - (other[pixel] >> 8 & 0xff));
        }
        return sum / one.length;
    }

    @Test
    void itIsMuchAsPatchByPatchAndPutBackItIsTheVerySame() {
        final Laid laid = new Laid();
        try (Card card = new Card(); Canvas canvas = card.canvas(320, 200);
             LandPlace place = new LandPlace(card, laid, land, Optional.empty(), "a slope")) {
            final Dial dial = place.dials().stream().filter(one -> one.name().equals("Ground far off")).findFirst()
                    .orElseThrow();
            dial.set(0);
            final int[] patches = drawn(canvas, laid, place);

            dial.set(1);
            final int[] picture = drawn(canvas, laid, place);
            assertFalse(apart(patches, picture) == 0, "it is drawn another way");
            assertTrue(apart(patches, picture) < 6, "apart by " + apart(patches, picture));

            place.covered(land.having(new Cornered(Ground.SNOW, Ground.FOREST)));
            assertTrue(apart(picture, drawn(canvas, laid, place)) > 40, "covered otherwise, its picture is another");

            place.covered(land);
            dial.set(0);
            assertArrayEquals(patches, drawn(canvas, laid, place), "put back, it is the very land it was");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }
}
