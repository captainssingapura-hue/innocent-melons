package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.spec.Thicknesses;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;

import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The middle rail: as wide, as deep and as long as the frame's figures; each channel of as much steel as its sheet
 * has, less its holes and those the crossmembers go through, so closed everywhere and no wall missing; one inside the
 * other, touching where they lap; its points on its skin; and weighing what that steel does, whatever its thickness.
 */
class MiddleRailTest {

    private final PickupFrame frame = new PickupFrame();
    private final MiddleRail rail = new MiddleRail(frame);

    @Test
    void asWideAsDeepAndAsLongAsTheFramesFigures() {
        final Mesh outer = rail.box().outside();
        final Mesh inner = rail.box().inside();
        assertEquals(5.1, most(outer, Vec3::x), 1e-9);
        assertEquals(-5.1, least(inner, Vec3::x), 1e-9);
        assertEquals(20.2, most(outer, Vec3::y) - least(outer, Vec3::y), 1e-9);
        assertEquals(0, most(outer, Vec3::z), 1e-9);
        assertEquals(-97.4, least(outer, Vec3::z), 1e-9);
    }

    @Test
    void eachChannelOfAsMuchSteelAsItsSheetHasLessItsHoles() {
        final double bends = Math.PI / 4 * (1 - 0.25) * 2;
        final double tubes = round(7.8) + slot(9.9, 7.8);
        final double holes = 0.5 * (2 * round(3.6) + slot(7, 5) + 2 * slot(3, 1.2) + tubes);
        assertEquals(97.4 * (0.5 * (18.2 + 2 * 5) + bends) - holes, volume(rail.box().outside()), 6, "the outer");
        final double through = 0.5 * (2 * round(2) + tubes);
        assertEquals(97.4 * (0.5 * (17.2 + 2 * 5) + bends) - through, volume(rail.box().inside()), 6, "the inner");
        assertEquals(97.4 * round(1) / 4, volume(rail.box().weld(1)), 0.4, "a weld, a quarter round");
        assertEquals(volume(rail.box().weld(1)), volume(rail.box().weld(-1)), 1e-6);
    }

    @Test
    void oneChannelInsideTheOtherTouchingWhereTheyLap() {
        final Mesh outer = rail.box().outside();
        final Mesh inner = rail.box().inside();
        assertEquals(most(outer, Vec3::y) - 0.5, most(inner, Vec3::y), 1e-9, "its top under the other's");
        assertEquals(1.8, most(inner, Vec3::x) - least(outer, Vec3::x), 1e-9, "lapped so far");
        assertEquals(least(outer, Vec3::x), most(rail.box().weld(1), Vec3::x), 1e-9,
                "welded along the outer sheet's edge");
        assertEquals(most(inner, Vec3::y), least(rail.box().weld(1), Vec3::y), 1e-9, "on the inner sheet");
    }

    @Test
    void weighingWhatItsSteelDoes() {
        final Weighing weighing = new Weighing();
        final double one = weighing.kilograms(rail.part());
        final double steel = volume(rail.box().outside()) + volume(rail.box().inside())
                + 2 * volume(rail.box().weld(1));
        assertEquals(steel * 7_850 / 1e6, one, 1e-6);
        assertEquals(22, one, 0.2);
    }

    @Test
    void thinnerLighterAndAsBigOutsideAsThickAsSteelMayBe() {
        double before = 0;
        for (final double thick : new double[] {Thicknesses.THINNEST, 0.2, 0.35, 0.5, 0.8, Thicknesses.THICKEST}) {
            final Part part = new MiddleRail(frame.thickened(new FrameParts.MiddleRail(), thick)).part();
            final double now = new Weighing().kilograms(part);
            assertTrue(now > before, thick + " cm thick heavier than thinner");
            assertEquals(20.2, most(part.form(), Vec3::y) - least(part.form(), Vec3::y), 1e-9);
            assertEquals(10.2, most(part.form(), Vec3::x) - least(part.form(), Vec3::x), 1e-9);
            before = now;
        }
    }

    @Test
    void itsPointsOnIt() {
        final Part part = rail.part();
        assertTrue(part.is(new FrameParts.Rails()));
        for (final Point p : part.points()) {
            assertTrue(Math.abs(p.at().x()) < 5.1 + 1e-9 && p.at().z() < 1e-9 && p.at().z() > -97.4 - 1e-9, p.name());
        }
    }

    private double round(final double across) {
        return Math.PI * across * across / 4;
    }

    private double slot(final double length, final double high) {
        return round(high) + (length - high) * high;
    }

    /** How much a closed form holds: right only if it is closed and faces out everywhere. */
    private double volume(final Mesh mesh) {
        return new Weighing().volume(mesh);
    }

    private double most(final Mesh mesh, final ToDoubleFunction<Vec3> way) {
        return mesh.points().stream().mapToDouble(way).max().orElseThrow();
    }

    private double least(final Mesh mesh, final ToDoubleFunction<Vec3> way) {
        return mesh.points().stream().mapToDouble(way).min().orElseThrow();
    }
}
