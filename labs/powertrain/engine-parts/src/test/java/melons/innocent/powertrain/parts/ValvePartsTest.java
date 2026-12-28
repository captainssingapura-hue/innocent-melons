package melons.innocent.powertrain.parts;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.core.Weighing;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.existences.EngineParts;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What is in and on a head, each part made to its figures: closed, of its kind and not inside out; a valve with either
 * neck, a bucket on it or none; a seat its valve fits in; a rocker's arm one plate or a fork; a cam cut to carry its
 * roller where it is asked to.
 */
class ValvePartsTest {

    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 ALONG = new Vec3(0, 0, 1);
    private static final Vec3 AT = new Vec3(3, 40, 7);
    private static final Made STEEL = new Made(Material.STEEL, true);

    @Test
    void aValveWithEitherNeckAndABucketOrNone() {
        final List<Double> weighs = new ArrayList<>();
        for (final PoppetValve.Neck neck : List.of(new PoppetValve.Step(1, 0.4),
                new PoppetValve.Swept(List.of(new Spot(0.4, 1.6), new Spot(0.8, 0.8), new Spot(1.8, 0.4))))) {
            for (final boolean bucket : List.of(true, false)) {
                final Part valve = new PoppetValve(2, 0.25, neck, 0.4, 12, new PoppetValve.Collar(11, 11.3, 1.4),
                        bucket ? Optional.of(new PoppetValve.Collar(11.7, 12.4, 1.5)) : Optional.empty(), 24, STEEL)
                        .part("valve", s -> AT.plus(UP.times(s)));
                weighs.add(sound(valve, new EngineParts.Valve()));
            }
        }
        assertTrue(weighs.get(0) > weighs.get(1) && weighs.get(2) > weighs.get(3), "a bucket weighs something");
    }

    @Test
    void whatAValveShutsOnSlidesInAndIsShutBy() {
        final ValveSeat seat = new ValveSeat(2, 0.25, 0.02, new Spot(0.15, 0.35), 0.4, 1, 24, STEEL);
        assertTrue(seat.inner() < 2 && seat.outer() > 2);
        sound(seat.part("seat", AT, UP), new EngineParts.ValveSeat());
        sound(new ValveGuide(4, 9, 0.7, 0.42, 24, STEEL).part("guide", AT, UP), new EngineParts.ValveGuide());
        sound(new ValveSpring(1.2, 0.2, 6, 5, STEEL).part("spring", s -> AT.plus(UP.times(s)), 7, UP),
                new EngineParts.ValveSpring());
    }

    @Test
    void whatIsOnAHead() {
        final Part bridge = new ValveBridge(2.5, 0.9, 1, 0.8, 24, STEEL).part("bridge", AT, 1.6, ALONG, UP);
        sound(bridge, new EngineParts.ValveBridge());
        assertEquals(0, bridge.point("tip").at().minus(new Vec3(3, 38.4, 9.5)).length(), 1e-9);
        sound(new RockerShaft(1.2, 0.5, 0.8, 2, 24, STEEL).part("shaft", AT, AT.plus(ALONG.times(40)),
                List.of(AT.plus(ALONG.times(10))), List.of(), UP, List.of(new Point("middle", AT))),
                new EngineParts.RockerShaft());
        sound(new HeadBolt(1.2, 1.4, 0.7, 20, 24, STEEL).part("bolt", AT, UP), new EngineParts.HeadBolt());
    }

    @Test
    void aRockersArmOnePlateOrAForkAsHeavyIfAsThickInAll() {
        final double one = sound(rocker(1.2, 0), new EngineParts.RockerArm());
        final double fork = sound(rocker(0.6, 1.1), new EngineParts.RockerArm());
        assertEquals(one, fork, 1e-9);
    }

    private Part rocker(final double thick, final double off) {
        return new RockerArm(new RockerArm.Hub(new Spot(0, 0), 1.6, 1.1, 3), List.of(
                new RockerArm.Arm(new Spot(4, 0.5), 0.7, thick, off)), List.of(
                new RockerArm.Roller(new Spot(4, 0.5), 0.9, 0.5)), 24, STEEL)
                .part("rocker", s -> AT.plus(ACROSS.times(s.u())).plus(UP.times(s.v())), ACROSS, UP);
    }

    @Test
    void aCamCarriesItsRollerWhereItIsAskedTo() {
        final List<Spot> middles = new ArrayList<>();
        for (int j = 0; j < 180; j++) {
            final double a = 2 * Math.PI * j / 180;
            final double r = 3 + 0.4 * (1 + Math.cos(a)) / 2;
            middles.add(new Spot(r * Math.sin(a), r * Math.cos(a)));
        }
        final List<Spot> cut = new Rolled(1).under(middles);
        for (final Spot middle : middles) {
            assertEquals(1, cut.stream().mapToDouble(middle::distance).min().orElseThrow(), 1e-3);
        }
        sound(new Camshaft(new Camshaft.Length(0, 30, 1.2), Optional.empty(), List.of(new Camshaft.Length(1, 3, 1.8)),
                List.of(new Camshaft.Lobe(8, 1.5, cut)), 24, STEEL).part("cam", z -> AT.plus(ALONG.times(z)),
                List.of(new Point("middle", AT)), new EngineParts.Camshaft()), new EngineParts.Camshaft());
    }

    /** What {@code part} weighs, once it is seen to be closed, of kind {@code kind} and not inside out. */
    private double sound(final Part part, final Leaf<?> kind) {
        assertEquals(0, new Closing().open(part.form()), part.name() + " open");
        assertTrue(part.is(kind), part.name() + " of its kind");
        final double weighs = new Weighing().kilograms(part);
        assertTrue(weighs > 0, part.name() + " inside out");
        return weighs;
    }
}
