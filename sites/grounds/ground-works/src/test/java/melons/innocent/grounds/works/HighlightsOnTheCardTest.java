package melons.innocent.grounds.works;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import java.util.Arrays;
import java.util.List;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Marks drawn over a place with nothing in it, before a black sky, so that whatever is seen is of the marks. */
class HighlightsOnTheCardTest {

    private final Relief land = new Relief(new Heights() {

        @Override
        public double high(final double across, final double along) {
            return 0;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.SOIL;
        }
    }, 100_000, 100_000, 100_000, 2_500);
    private final Highlighted area = new Highlighted("Mud", new double[] {-2_000, 2_000, 2_000, -2_000},
            new double[] {-1_000, -1_000, 1_000, 1_000});
    private final Camera camera = new Orbit(new Vec3(0, 400, 0), 20, 20, 8_000).camera(48, 10);
    private final Dial own = new Dial("Its own", 0, 1, 0);

    /** Nothing, with a dial. */
    private final class Empty implements Place {

        @Override
        public Obstacles inTheWay() {
            return new Obstacles(List.of());
        }

        @Override
        public List<Dial> dials() {
            return List.of(own);
        }

        @Override
        public void drawn(final Pass pass, final Camera camera) {
        }

        @Override
        public void close() {
        }
    }

    private long seen(final Canvas canvas, final Laid laid, final Place marks) {
        canvas.drawn(new Vec3(0, 0, 0), new Framed(laid, camera, new Daylight().light()).filling(1.6), pass -> {
            marks.drawn(pass, camera);
            pass.laidOver();
            marks.laidOver(pass, camera);
        });
        return Arrays.stream(canvas.pixels()).filter(pixel -> (pixel & 0xffffff) != 0).count();
    }

    @Test
    void theirFencesAreTakenAwayFirstThenTheirNamesAndAllOfItComesBack() {
        final Laid laid = new Laid();
        try (Card card = new Card(); Canvas canvas = card.canvas(320, 200);
             Place marks = new HighlightsDrawn(card, laid, new Empty(), land, List.of(area))) {
            assertEquals(own, marks.dials().getFirst(), "the place's own dials are still there");
            final Dial shown = marks.dials().getLast();
            final long all = seen(canvas, laid, marks);
            shown.set(1);
            final long names = seen(canvas, laid, marks);
            shown.set(2);
            assertEquals(0, seen(canvas, laid, marks), "none");
            assertTrue(names > 0 && names < all, "names " + names + " of " + all);
            shown.set(0);
            assertEquals(all, seen(canvas, laid, marks));
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }
}
