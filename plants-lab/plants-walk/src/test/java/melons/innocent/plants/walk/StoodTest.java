package melons.innocent.plants.walk;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Reckoning;
import com.example.fxsuite.vulkan.term.Sample;
import melons.innocent.plants.tree.Kind;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.IntBuffer;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A wood of bare trees and pines together, reckoned: at a spot where all is the one or the other it is what that kind
 * is by itself, and between, as much of each as stands there; pines drawn by something else are none of what is hidden,
 * and of the shade they are still; and the picture of a land says at each spot how much of what stands there is pine.
 */
@Tag("slow")
class StoodTest {

    private static final double STRAIGHT = 1;
    private final WoodDrawn.Grown oak = new WoodDrawn.Grown(Kind.OAK, Kind.OAK.tree(1));
    private final WoodDrawn.Grown pine = new WoodDrawn.Grown(Kind.PINE, Kind.PINE.tree(1));
    private final Grove oaks = new Grove(List.of(oak), List.of(1.0));
    private final Grove pines = new Grove(List.of(pine), List.of(1.0));
    private final Stood both = new Stood(Optional.of(oaks), Optional.of(pines), false);

    private double worked(final Real real) {
        return new Reckoning(real.node().folded()).at(new Sample())[0];
    }

    private double filled(final Stood stood, final double high, final double share) {
        return worked(stood.filled(new Real(high), new Real(STRAIGHT), new Real(share)).all());
    }

    @Test
    void aSpotIsWhatStandsThere() {
        for (final double high : new double[] {200, 700, 1_200, 1_600}) {
            final double bare = filled(new Stood(Optional.of(oaks), Optional.empty(), false), high, 0);
            final double green = filled(new Stood(Optional.empty(), Optional.of(pines), false), high, 0);
            assertEquals(bare, filled(both, high, 0), 1e-12);
            assertEquals(green, filled(both, high, 1), 1e-12);
            assertEquals(0.7 * bare + 0.3 * green, filled(both, high, 0.3), 1e-12);
            assertEquals(0.3 * green, worked(both.filled(new Real(high), new Real(STRAIGHT), new Real(0.3)).green()),
                    1e-12);
        }
    }

    @Test
    void pinesDrawnApartHideNothingAndShadeStill() {
        final Stood apart = new Stood(both.bare(), both.green(), true);
        assertEquals(0, filled(apart, 1_000, 1), 1e-12, "where all is pine, nothing");
        assertEquals(0.5 * filled(both, 1_000, 0), filled(apart, 1_000, 0.5), 1e-12, "and else the bare trees' part");
        for (final double share : new double[] {0, 0.5, 1}) {
            assertEquals(worked(both.over(new Real(500), new Real(STRAIGHT), new Real(share))),
                    worked(apart.over(new Real(500), new Real(STRAIGHT), new Real(share))), 1e-12);
        }
    }

    @Test
    void aPineIsGreenAndABareTreeIsNot() {
        assertTrue(pines.hue().y() > 1.15 * pines.hue().x() && pines.hue().y() > 1.15 * pines.hue().z(),
                "green: " + pines.hue());
        assertTrue(oaks.hue().x() > oaks.hue().y(), "brown: " + oaks.hue());
    }

    @Test
    void thePictureOfALandSaysWhichSpotsArePine() {
        final double wide = 50_000;
        final IntBuffer picture = new Strewn(List.of(oak, pine), wide, wide, 1_000).picture(List.of(
                new WoodDrawn.Planted(0, new Mat4(new Vec3(-10_000, 0, 100)), 1),
                new WoodDrawn.Planted(1, new Mat4(new Vec3(10_000, 0, 100)), 1)), (x, z) -> 500).points(0);
        final int across = (int) (wide / 250);
        final int row = (int) ((100 + wide / 2) / 250) * across;
        final int atOak = picture.get(row + (int) ((-10_000 + wide / 2) / 250));
        final int atPine = picture.get(row + (int) ((10_000 + wide / 2) / 250));
        assertEquals(0, atOak >>> 24, "an oak is none of it pine");
        assertEquals(255, atPine >>> 24, "and a pine all");
        assertTrue((atOak >> 16 & 0xff) < 240 && (atPine >> 16 & 0xff) < 200, "both hide something");
    }
}
