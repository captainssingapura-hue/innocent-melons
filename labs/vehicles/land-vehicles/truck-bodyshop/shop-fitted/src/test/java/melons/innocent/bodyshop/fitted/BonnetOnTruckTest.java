package melons.innocent.bodyshop.fitted;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.BonnetParts;
import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.bodyshop.spec.Bonnet;
import melons.innocent.frame.truck.TruckChassis;
import melons.innocent.frame.truck.spec.TruckKind;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A bonnet on a whole truck with its cab: everything reached; nothing in it nor in the cab's front wall, shut or on its
 * way open; the front tyres clear of it and of the steps however they are turned and risen; and the engine and the cab
 * free to rock without the engine's cover being touched.
 */
@Tag("slow")
class BonnetOnTruckTest {

    private static final double FINE = 0.4;
    private static final double NONE = 0.3;
    /** What the front wheels turn about: how far out over the road, how it leans in and back, in degrees. */
    private static final double PIN = 90.805;
    private static final double LEAN = 6.25;
    private static final double CASTER = 3.5;
    /** How high the wheel's middle is; how far it rises, and how much room is wanted over that, for its chains. */
    private static final double MIDDLE = 50.7;
    private static final double RISES = 9.5;
    private static final double ROOM = 3;
    /** Where a cab turns on its front mounts, about, and by how much with its back 5 cm up or down. */
    private static final double MOUNTS_UP = 110;
    private static final double MOUNTS_ALONG = -46;
    private static final double NODS = 5.0 / 160;
    /** How far the engine rocks, in centimetres. */
    private static final double ROCKS = 1.2;

    @ParameterizedTest
    @CsvSource({"TRACTOR, 0", "TRACTOR, 15", "TRACTOR, 35", "TRACTOR, 60", "RIGID, 0", "RIGID, 60"})
    void everythingReachedAndNothingInIt(final TruckKind kind, final double tipped) {
        final Assembled made = made(kind, tipped);
        assertEquals(List.of(), made.problems(1e-6));
        final Predicate<PartAt> its = p -> p.part().kind().map(k -> k.parent() instanceof CabParts.FrontWall
                || new BonnetParts().tree().leaves().contains(k)).orElse(false);
        assertEquals(14 + 4, made.placed().keySet().stream().filter(its).count());
        assertEquals(List.of(), met(forms(made, its, p -> p), forms(made, its.negate(), p -> p)));
    }

    @Test
    void theTyresClearOfItTurnedAndRisen() {
        final Assembled made = made(TruckKind.TRACTOR, 0);
        final Map<String, Mesh> round = forms(made, p -> p.said().equals("right bonnet wing")
                || p.said().equals("right headlamp housing") || p.said().equals("right front step hanger")
                || p.said().equals("right lower step") || p.said().equals("right upper step")
                || p.said().equals("bonnet shell") || p.said().equals("right front wall sheet, side"), p -> p);
        for (int degrees = -45; degrees <= 45; degrees += 15) {
            for (final double up : new double[] {0, RISES + ROOM}) {
                final double turned = Math.toRadians(degrees);
                assertEquals(List.of(), met(forms(made, p -> p.said().equals("right front tyre"),
                        p -> steered(p, turned).plus(new Vec3(0, up, 0))), round), degrees + " degrees, " + up + " up");
            }
        }
    }

    @Test
    void theEngineAndTheCabRockWithoutItsCoverTouched() {
        final Assembled made = made(TruckKind.TRACTOR, 0);
        final Predicate<PartAt> engine = p -> p.said().startsWith("Diesel six ")
                || p.said().startsWith("Truck gearbox ");
        for (final double nods : new double[] {-NODS, 0, NODS}) {
            final Map<String, Mesh> cover = forms(made, p -> p.part().is(new CabParts.EngineCover()),
                    p -> p.plus(new Vec3(0, (p.z() - MOUNTS_ALONG) * nods, (MOUNTS_UP - p.y()) * nods)));
            assertEquals(1, cover.size());
            for (final Vec3 way : List.of(new Vec3(0, ROCKS, 0), new Vec3(ROCKS, 0, 0), new Vec3(-ROCKS, 0, 0))) {
                assertEquals(List.of(), met(cover, forms(made, engine, p -> p.plus(way))), nods + " and " + way);
            }
        }
    }

    private Assembled made(final TruckKind kind, final double tipped) {
        final TruckChassis.Made truck = new TruckChassis(kind).made();
        return new BonnetOnTruck(truck.frame(), new Bonnet().tipped(tipped))
                .on(new StepsOnTruck(truck.frame()).joined(new CabOnFrame(truck.frame()).joined(truck.platform())));
    }

    /** Where {@code place} of the right front wheel is, that turned so many radians on its king pin. */
    private Vec3 steered(final Vec3 place, final double turned) {
        final double in = Math.tan(Math.toRadians(LEAN));
        final Vec3 pin = new Vec3(-in, 1, -Math.tan(Math.toRadians(CASTER))).unit();
        final Vec3 on = new Vec3(PIN - in * MIDDLE, MIDDLE, 0);
        final Vec3 off = place.minus(on);
        return on.plus(off.times(Math.cos(turned))).plus(pin.cross(off).times(Math.sin(turned)))
                .plus(pin.times(pin.dot(off) * (1 - Math.cos(turned))));
    }

    private Map<String, Mesh> forms(final Assembled made, final Predicate<PartAt> which,
                                    final UnaryOperator<Vec3> moved) {
        final Map<String, Mesh> all = new HashMap<>();
        made.placed().forEach((part, at) -> {
            if (which.test(part)) {
                final Mesh form = part.shape().form();
                all.put(part.said(), new Mesh(form.points().stream().map(p -> moved.apply(p.plus(at))).toList(),
                        form.facings(), form.corners(), form.ons()));
            }
        });
        return all;
    }

    private List<String> met(final Map<String, Mesh> some, final Map<String, Mesh> others) {
        return some.entrySet().parallelStream().flatMap(a -> others.entrySet().stream()
                .filter(b -> new Shared(a.getValue(), b.getValue(), FINE).volume() > NONE)
                .map(b -> a.getKey() + " in " + b.getKey())).toList();
    }
}
