package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.driveline.MidshipShaft;
import melons.innocent.extended.driveline.PropellerShaft;
import melons.innocent.extended.rear.Flange;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Carrying;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.ToDoubleFunction;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The truck driven: all of it reached and meeting where it is joined; nothing of the engine, the gearbox or the shafts
 * in the frame, in the axles or in each other; the front axle clear of the oil pan when it is up against its stops; and
 * the shafts far from whirling, and bending little.
 */
@Tag("slow")
class DrivenTruckTest {

    /** How much two parts may seem to share, in cubic centimetres, looked at so finely. */
    private static final double TOUCHING = 0.5;
    private static final double FINE = 0.5;
    /** The fastest its engine turns, held back by its governor, its top gear straight through. */
    private static final double FASTEST = 2100;
    /** How far its rear axles are let go up and down. */
    private static final double TRAVEL = 8;

    private final DrivenTruck truck = new DrivenTruck();
    private final Assembled built = truck.assembled();
    private final Map<PartAt, Vec3> placed = built.placed();

    @Test
    void allOfItReachedAndMeetingClosedAndOfAKind() {
        assertEquals(List.of(), built.problems(1e-6));
        for (final PartAt part : placed.keySet()) {
            assertTrue(part.part().kind().isPresent(), part.said() + " of no kind");
            if (ours(part) && !part.said().startsWith("Diesel")) {
                assertEquals(0, new Closing().open(part.shape().form()), part.said() + " open");
            }
        }
    }

    @Test
    void nothingThatDrivesItInAnythingElse() {
        final List<PartAt> all = new ArrayList<>(placed.keySet());
        final List<String> wrong = IntStream.range(0, all.size()).parallel().boxed().flatMap(i ->
                IntStream.range(i + 1, all.size()).filter(j -> apart(all.get(i), all.get(j))
                        && meet(all.get(i), all.get(j))).mapToObj(j -> said(all.get(i), all.get(j)))
                        .filter(said -> !said.isEmpty())).sorted().toList();
        assertEquals(List.of(), wrong);
    }

    @Test
    void theFrontAxleClearOfTheOilPanUpAgainstItsStops() {
        final double rail = truck.rolling().frame().ground();
        final double top = placed.keySet().stream().filter(p -> p.said().endsWith("front bump stop"))
                .mapToDouble(p -> most(p, Vec3::y)).max().orElseThrow();
        final double beam = highest("front axle beam", 21) + rail - top;
        final PartAt pan = placed.keySet().stream().filter(p -> p.said().endsWith("six oil pan")).findFirst()
                .orElseThrow();
        final double low = pan.shape().form().points().stream().map(v -> v.plus(placed.get(pan)))
                .filter(v -> v.z() < 15).mapToDouble(Vec3::y).min().orElseThrow();
        assertTrue(low > beam + 0.5, "the pan at " + low + ", the beam up to " + beam);
    }

    @Test
    void itsShaftsFarFromWhirlingAndBendingLittle() {
        final MidshipShaft first = truck.shafts().midships().getFirst();
        final PropellerShaft second = truck.shafts().main();
        assertTrue(first.whirls() > 2 * FASTEST && second.whirls() > 2 * FASTEST,
                first.whirls() + " and " + second.whirls());
        assertTrue(first.bent() < 4, "the first bends " + first.bent());
        final Flange standing = truck.rolling().flange();
        for (final double bent : second.bent(standing)) {
            assertTrue(bent < 6, "the second bends " + bent);
        }
    }

    /** As far up as its stops let the rear axle come, and as far down. */
    @Test
    void theLongShaftClearOfTheFrameAndInItsSplinesHoweverTheAxleGoes() {
        final PropellerShaft shaft = truck.shafts().main();
        final Flange standing = truck.rolling().flange();
        for (final double up : new double[] {-TRAVEL, TRAVEL}) {
            final Flange now = new Flange(standing.at().plus(new Vec3(0, up, 0)), standing.way());
            assertTrue(Math.abs(shaft.slid(now)) < 3, "it slides " + shaft.slid(now));
            final Mesh form = shaft.mesh(now);
            final List<String> wrong = placed.keySet().stream().filter(p -> p.part().group() == Group.FRAME)
                    .filter(p -> new Shared(form, moved(p), FINE).volume() > 0).map(PartAt::said).toList();
            assertEquals(List.of(), wrong, "the axle " + up + " up");
        }
    }

    private String said(final PartAt a, final PartAt b) {
        final double shared = new Shared(moved(a), moved(b), FINE).volume();
        return shared > TOUCHING ? a.said() + " in " + b.said() + " " + shared : "";
    }

    private Mesh moved(final PartAt part) {
        return new Carrying(new Mat4(placed.get(part))).carried(part.shape()).form();
    }

    /** Whether the two are not both the engine's, both the gearbox's, or both the frame's and its axles'. */
    private boolean apart(final PartAt a, final PartAt b) {
        return whose(a) != whose(b) || whose(a) == 3;
    }

    private int whose(final PartAt part) {
        if (part.said().startsWith("Diesel six")) {
            return 1;
        }
        if (part.said().startsWith("Truck gearbox")) {
            return 2;
        }
        return ours(part) ? 3 : 0;
    }

    private boolean ours(final PartAt part) {
        return part.part().group() == Group.ENGINE || part.part().group() == Group.COOLING
                || part.part().group() == Group.EXHAUST || part.part().is(new FrameParts.ExhaustBracket())
                || part.part().group() == Group.FUEL || part.part().is(new FrameParts.FuelTankBracket())
                || part.part().is(new FrameParts.AirTankBracket()) || part.part().is(new FrameParts.BatteryBearer())
                || part.part().is(new FrameParts.BatteryTray())
                || part.part().group() == Group.COUPLING || part.part().is(new FrameParts.CouplingAngle())
                || part.part().is(new FrameParts.CouplingPlate())
                || part.part().is(new FrameParts.ExhaustFluidTankBracket()) || part.said().startsWith("Truck gearbox")
                || part.said().startsWith("Diesel six") || part.said().startsWith(TruckShafts.MIDSHIP)
                || part.said().startsWith(TruckShafts.MAIN);
    }

    private boolean meet(final PartAt a, final PartAt b) {
        for (final ToDoubleFunction<Vec3> way : List.<ToDoubleFunction<Vec3>>of(Vec3::x, Vec3::y, Vec3::z)) {
            final ToDoubleFunction<Vec3> other = v -> -way.applyAsDouble(v);
            if (-most(a, other) > most(b, way) - 0.02 || -most(b, other) > most(a, way) - 0.02) {
                return false;
            }
        }
        return true;
    }

    private double most(final PartAt part, final ToDoubleFunction<Vec3> way) {
        final Vec3 at = placed.get(part);
        return part.shape().form().points().stream().map(v -> v.plus(at)).mapToDouble(way).max().orElseThrow();
    }

    private double highest(final String name, final double within) {
        final PartAt part = placed.keySet().stream().filter(p -> p.said().equals(name)).findFirst().orElseThrow();
        return part.shape().form().points().stream().map(v -> v.plus(placed.get(part)))
                .filter(v -> Math.abs(v.x()) < within).mapToDouble(Vec3::y).max().orElseThrow();
    }
}
