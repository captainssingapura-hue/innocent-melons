package melons.innocent.extended.engine;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Weighing;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What is outside an engine, each part made to its figures: closed, of its kind and not inside out, wherever and
 * whichever way it stands; and figures that cannot be made, refused.
 */
class OutsidePartsTest {

    private static final Vec3 AT = new Vec3(-20, 15, 3);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final Made IRON = new Made(Material.IRON, true);

    @Test
    void aFlywheelAndItsRing() {
        final GearWheel.Holes bolts = new GearWheel.Holes(8, 5, 0.5);
        final StarterRing ring = new StarterRing(120, 0.25, 1.2, 0.02, IRON);
        final Flywheel wheel = new Flywheel(14, 3, new Spot(6.5, 1), 3, new Spot(9, 1.5), bolts,
                new GearWheel.Holes(6, 12, 0.4), ring, 0.5, 48, IRON);
        final Part made = wheel.part("flywheel", -4);
        final double solid = Math.PI * (6.5 * 6.5 - 9 + (81 - 9) * 1.5 + (196 - 81) * 3) * 7.2e-3;
        assertEquals(solid, sound(made, new EngineParts.Flywheel()), 0.03 * solid, "less its bolts' holes");
        assertEquals(-8, made.point("clutch").at().z(), 1e-9);
        final Part toothed = wheel.ring("ring", -4);
        sound(toothed, new EngineParts.StarterRing());
        assertEquals(made.point("ring").at().z(), toothed.point("front").at().z(), 1e-9);
        assertEquals(0.25 * 122 / 2, ring.reach(), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> new Flywheel(14, 3, new Spot(6.5, 1), 3, new Spot(9, 3),
                bolts, bolts, ring, 0.5, 48, IRON));
    }

    @Test
    void aStarterWhereverItsRingIs() {
        final StarterMotor.Ears ears = new StarterMotor.Ears(6, 0.6, 1.4, 1.5);
        final StarterRing ring = new StarterRing(120, 0.25, 1.2, 0.02, IRON);
        final StarterMotor.Gear gear = new StarterMotor.Gear(10, 0.25, 1.5, 4);
        final StarterMotor starter = new StarterMotor(new Spot(5, 20), 1, new Spot(2, 10), new Spot(4, 1), 0.7, ears,
                gear, 24, IRON);
        assertEquals(130 * 0.25 / 2, starter.from(ring), 1e-9);
        for (final Spot up : List.of(new Spot(0, 1), new Spot(-0.6, 0.8))) {
            final Part made = starter.part("starter", new Spot(12, -9), -3, up);
            sound(made, new EngineParts.StarterMotor());
            assertEquals(new Vec3(12, -9, -3), made.point("flange").at());
            assertEquals(-3 - 4 + 0.75, made.point("gear").at().z(), 1e-9);
        }
        assertThrows(IllegalArgumentException.class, () -> new StarterMotor(new Spot(5, 20), 1, new Spot(2, 10),
                new Spot(1.4, 1), 0.7, ears, gear, 24, IRON), "a gear wider than its nose");
    }

    @Test
    void whatAnEngineDrivesWhicheverWayItStands() {
        for (final Vec3 up : List.of(new Vec3(0, 1, 0), new Vec3(-1, 0.3, 0), new Vec3(1, 1, 0))) {
            final AirCompressor air = new AirCompressor(8, 5, new Spot(0.8, 1), 5, 12, new Spot(1, 1), 11,
                    new Spot(0.5, 4), new Spot(1.5, 2), 1, 24, IRON);
            final Part pressed = air.part("compressor", AT, AHEAD, up, 4, 7);
            sound(pressed, new EngineParts.AirCompressor());
            assertEquals(4, AT.z() - pressed.point("gear").at().z(), 1e-9);
            assertEquals(Math.PI * 16 * 5, air.swept(), 1e-9);
            final Part fuel = new FuelPump(5, 12, 1, new Spot(1, 1), List.of(4.0, 9.0), new Spot(2, 10),
                    new Spot(3, 4), 1, 24, IRON).part("fuel pump", AT, AHEAD, up, 4, 7);
            sound(fuel, new EngineParts.FuelPump());
            assertTrue(fuel.has("fuel 1") && fuel.has("fuel 2"));
        }
        sound(new GearPump(4, new Spot(-5, 1), new Spot(1, 1), 1, 24, IRON).part("oil pump", AT, 6, 8, 11),
                new EngineParts.OilPump());
    }

    @Test
    void anOilPanLevelOrDeepAtOneEndWithARimOrNone() {
        final List<Spot> deep = List.of(new Spot(0, 6), new Spot(20, 6), new Spot(30, 18), new Spot(70, 18));
        final double none = sound(new OilTray(30, -10, deep, 0.4, Optional.empty(), IRON).part("pan", List.of()),
                new EngineParts.OilSump());
        final double rimmed = sound(new OilTray(30, -10, deep, 0.4, Optional.of(new OilTray.Rim(2, 1,
                List.of(10.0, 40.0), 0.4)), IRON).part("pan", List.of()), new EngineParts.OilSump());
        assertEquals(2 * 2 * 70 * 7.2e-3, rimmed - none, 0.02);
        sound(new OilTray(30, -10, List.of(new Spot(0, 8), new Spot(70, 8)), 0.4, Optional.empty(), IRON)
                .part("pan", List.of()), new EngineParts.OilSump());
        assertThrows(IllegalArgumentException.class,
                () -> new OilTray(30, -10, deep.reversed(), 0.4, Optional.empty(), IRON));
    }

    @Test
    void aCoverHoledOrWhole() {
        final List<Spot> section = List.of(new Spot(8, 0), new Spot(8, 5), new Spot(-8, 5), new Spot(-8, 0));
        final Mesh whole = new FoldedCover(section, section, 2, 40, 0.4, Optional.empty()).mesh(new Straight(), 16);
        final Mesh holed = new FoldedCover(section, section, 2, 40, 0.4, 1, List.of(new Outlines(16)
                .circle(new Spot(8, 20), 2)), Optional.empty()).mesh(new Straight(), 16);
        final Mesh filled = new FoldedCover(section, section, 2, 40, 0.4, Optional.of(
                new FoldedCover.Filler(new Spot(0, 5), 10, 2, 1))).mesh(new Straight(), 16);
        final List<Double> weighs = List.of(whole, holed, filled).stream().map(form -> sound(new Part("cover",
                Group.COVERS, false, List.of(), form, IRON).as(new EngineParts.HeadCover()),
                new EngineParts.HeadCover())).toList();
        assertTrue(weighs.get(1) < weighs.get(0) && weighs.get(0) < weighs.get(2));
    }

    /** As it is drawn. */
    private record Straight() implements FoldedCover.Laid {
        @Override
        public Vec3 at(final Spot spot, final double along) {
            return new Vec3(spot.u(), spot.v(), along);
        }

        @Override
        public Vec3 way(final Spot spot) {
            return new Vec3(spot.u(), spot.v(), 0);
        }
    }

    /** What it weighs, once seen to be closed, of {@code kind} and not inside out. */
    private double sound(final Part part, final Leaf<?> kind) {
        assertTrue(part.is(kind), part.name() + " of its kind");
        assertEquals(0, new Closing().open(part.form()), part.name() + " open");
        final double weighs = new Weighing().kilograms(part);
        assertTrue(weighs > 0, part.name() + " inside out");
        return weighs;
    }
}
