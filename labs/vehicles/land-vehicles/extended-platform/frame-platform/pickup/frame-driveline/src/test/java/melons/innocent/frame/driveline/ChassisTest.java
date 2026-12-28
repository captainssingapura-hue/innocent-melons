package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import melons.innocent.extended.driveline.PropellerShaft;
import melons.innocent.frame.pickup.axles.RollingFrame;
import melons.innocent.frame.pickup.axles.SprungOn;
import melons.innocent.frame.pickup.model.FrameSoFar;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.pickup.spec.RearKind;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A pickup's chassis whichever way it is chosen, light or heavy, any engine with any of the springs it goes with: every
 * part reached and meeting where it is joined, and none where another is; its shafts held in their splines, bent alike
 * at both joints, clear and far from whirling as the axle goes up and down; and its steel made thicker without making
 * the rest again.
 */
@Tag("slow")
class ChassisTest {

    private final PickupFrame frame = new PickupFrame();

    @ParameterizedTest
    @CsvSource({"V6,COILS", "V6,AIR", "V6,LEAVES", "V8,COILS", "V8,AIR", "V8,LEAVES",
            "TRUCK_V8,LEAVES"})
    void allOfItMeetingWhereJoinedAndNothingWhereAnotherIs(final PickupEngine engine, final SprungOn springs) {
        final Chassis.Made made = new Chassis(new PickupFrame(engine.size()), engine, springs).made();
        assertEquals(List.of(), made.assembled().problems(1e-6));
        assertEquals(List.of(), made.overlaps().stream().map(p -> p.one().said() + " in " + p.other().said() + ": "
                + p.volume()).toList());
        final List<String> named = made.assembled().placed().keySet().stream().map(PartAt::said).toList();
        assertTrue(named.contains(engine.figures().name() + " block"), "its engine");
        assertTrue(named.contains(switch (springs) {
            case COILS -> "right rear coil spring";
            case AIR -> "right rear air spring";
            case LEAVES -> "right rear leaf spring";
        }), "its springs");
    }

    @ParameterizedTest
    @CsvSource({"V6,COILS", "V6,LEAVES", "V8,COILS", "V8,LEAVES"})
    void itsShaftsHeldBentAlikeAndFarFromWhirling(final PickupEngine engine, final SprungOn springs) {
        final DrivenFrame driven = new DrivenFrame(springs.under(frame), engine.figures());
        final PropellerShaft rear = driven.drive().shaft();
        for (int up = -10; up <= 10; up++) {
            final double[] bent = rear.bent(driven.rolling().rear().flange(up));
            assertTrue(Math.abs(rear.slid(driven.rolling().rear().flange(up))) < 3, "in its splines at " + up);
            assertEquals(bent[0], bent[1], 1.8, "bent alike at " + up);
            assertTrue(bent[0] < 13, "bent " + bent[0]);
        }
        final PropellerShaft front = driven.front().shaft();
        final double[] bent = front.bent(front.to());
        assertEquals(bent[0], bent[1], 0.7);
        assertTrue(bent[0] < 5.5, "bent " + bent[0]);
        final double turns = 50 / (Math.PI * 0.873) * 60 * 4.1;
        assertTrue(rear.whirls() > 1.15 * turns && front.whirls() > 1.15 * turns);
    }

    @ParameterizedTest
    @CsvSource({"-10", "-5", "5", "10"})
    void itsShaftClearWithTheLongerEngineAsTheAxleGoesUpAndDown(final double up) {
        final Chassis chassis = new Chassis(frame, PickupEngine.V8, SprungOn.LEAVES);
        final Mesh shaft = chassis.driven().drive().shaft().mesh(chassis.driven().rolling().rear().flange(up));
        final Map<String, Mesh> rest = new TreeMap<>();
        chassis.made().assembled().placed().forEach((p, at) -> rest.put(p.said(),
                new Merged(List.of(new Merged.Placed(p.shape().form(), new Mat4(at)))).mesh()));
        rest.remove(RearDrive.SHAFT);
        rest.remove("rear axle");
        assertEquals(List.of(), rest.entrySet().parallelStream().filter(e -> new Shared(shaft, e.getValue(), 0.25)
                .volume() > 0.05).map(Map.Entry::getKey).sorted().toList());
    }

    /** Its frame's own parts alone made again, as the bench does it, comes to the same as making all of it. */
    @Test
    void itsRailsMadeThickerAsIfAllWereMadeAgain() {
        final Chassis chassis = new Chassis(frame, PickupEngine.V8, SprungOn.LEAVES);
        final Assembled was = chassis.made().assembled();
        final PartAt rail = was.placed().keySet().stream().filter(p -> p.said().equals("right middle rail"))
                .findFirst().orElseThrow();
        final PickupFrame thicker = chassis.frame().thickened(rail.part().kind().orElseThrow(), 0.8);
        final Assembled quick = new FrameSoFar(thicker).in(was);
        final Assembled whole = new Chassis(thicker, PickupEngine.V8, SprungOn.LEAVES).made().assembled();
        assertEquals(said(whole), said(quick));
        final Weighing weighing = new Weighing();
        assertEquals(weighing.kilograms(whole), weighing.kilograms(quick), 1e-6);
        assertTrue(weighing.kilograms(quick) > weighing.kilograms(was) + 20);
    }

    private Map<String, String> said(final Assembled made) {
        final Map<String, String> all = new TreeMap<>();
        made.placed().forEach((p, at) -> all.put(p.said(), Math.round(at.x() * 1e6) / 1e6 + 0.0 + " "
                + (Math.round(at.y() * 1e6) / 1e6 + 0.0) + " " + (Math.round(at.z() * 1e6) / 1e6 + 0.0)));
        return all;
    }

    @Test
    void itsFrameMadeForTheAxleItsSpringsComeWith() {
        final Chassis chassis = new Chassis(frame.on(RearKind.LEAF), PickupEngine.V6, SprungOn.AIR);
        assertEquals(RearKind.INDEPENDENT, chassis.frame().kind());
        final RollingFrame rolling = SprungOn.LEAVES.under(chassis.frame());
        assertEquals(RearKind.LEAF, rolling.frame().kind());
    }

    /** The heavy one has its own V8 and leaf springs, and neither size has what the other alone is offered with. */
    @Test
    void eachSizeWithWhatItIsOfferedWith() {
        final PickupFrame heavy = new PickupFrame(FrameSize.HEAVY);
        assertEquals(List.of(PickupEngine.TRUCK_V8), new Offered(FrameSize.HEAVY).engines());
        assertEquals(List.of(PickupEngine.V6, PickupEngine.V8), new Offered(FrameSize.LIGHT).engines());
        assertThrows(IllegalArgumentException.class, () -> new Chassis(heavy, PickupEngine.V8, SprungOn.LEAVES));
        assertThrows(IllegalArgumentException.class, () -> new Chassis(heavy, PickupEngine.TRUCK_V8, SprungOn.COILS));
        assertThrows(IllegalArgumentException.class, () -> new Chassis(frame, PickupEngine.TRUCK_V8, SprungOn.AIR));
    }
}
