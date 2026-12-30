package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.growing.Claim;
import melons.innocent.grounds.core.growing.Grounds;
import melons.innocent.grounds.core.growing.Part;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What grows low about the eye: there near it, on a land that knows its woods, and gone with it. */
class LowGrowthOnTheCardTest {

    private final Sighted grove = new Sighted(land(true), 900, 3);
    private final Sighted bare = new Sighted(land(false), 900, 3);

    private Stacked land(final boolean wooded) {
        return new Stacked(new Relief(new Grove(wooded), 80_000, 80_000, 20_000, 2_500));
    }

    private Camera over(final double across) {
        return new Orbit(new Vec3(across, new Grove(true).high(across, 0), 0), 90, 20, 1_500).camera(48, 10);
    }

    private int[] drawn(final Canvas canvas, final Laid laid, final LowGrowth low, final Sighted land,
                        final Camera camera) {
        do {
            low.tended(camera.eye(), land);
        } while (!low.settled());
        canvas.drawn(new Vec3(0, 0, 0), new Framed(laid, camera, new Daylight().light()).filling(1.6), pass -> low.drawn(
                pass, camera));
        return canvas.pixels();
    }

    private double share(final int[] pixels) {
        int other = 0;
        for (final int pixel : pixels) {
            other += pixel == pixels[0] ? 0 : 1;
        }
        return (double) other / pixels.length;
    }

    @Test
    void itIsThereNearTheEyeAsFarAsIsSaidAndGoneWithTheWoods() {
        final Laid laid = new Laid();
        try (Card card = new Card(); Canvas canvas = card.canvas(320, 200); LowGrowth low = new LowGrowth(card, laid)) {
            final int[] here = drawn(canvas, laid, low, grove, over(5_000));
            assertTrue(share(here) > 0.01, "grass: " + share(here));
            assertTrue(share(drawn(canvas, laid, low, bare, over(5_000))) == 0, "a land with no woods has none");
            final List<Flat> all = List.of(new Flat(List.of(new Spot(-40_000, -1e6, -40_000), new Spot(40_000, -1e6,
                    -40_000), new Spot(40_000, -1e6, 40_000), new Spot(-40_000, -1e6, 40_000))));
            final Sighted dug = new Sighted(new Stacked(grove.land().relief(), new Grounds(Map.of("a road", new Claim()
                    .and(Part.Is.DUG, all)))), 900, 3);
            assertTrue(share(drawn(canvas, laid, low, dug, over(5_000))) == 0, "nor has ground that a road takes");
            assertTrue(share(drawn(canvas, laid, low, grove, over(25_000))) > 0.01, "nor is it only where it was");
            low.dial().set(0);
            assertEquals(0, share(drawn(canvas, laid, low, grove, over(5_000))), "none is asked for");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void aSquareHasWhatIsInItAndNotWhatIsOnItsFarSides() {
        final LowSquare square = new LowSquare(new LowSquare.At(-1, 2), (across, along) -> 700);
        assertEquals(-5_000, square.across());
        assertEquals(25_000, square.along());
        assertTrue(square.has(new Spot(-10_000, 0, 20_000)) && square.has(new Spot(-1, 0, 29_999)));
        assertTrue(!square.has(new Spot(0, 0, 25_000)) && !square.has(new Spot(-5_000, 0, 30_000)));
        assertEquals(0, square.away(new Vec3(-9_000, 700, 29_000)));
        assertEquals(3_000, square.away(new Vec3(3_000, 700, 25_000)));
        assertEquals(20_000, square.away(new Vec3(-5_000, 25_700, 25_000)), "and up");
    }
}
