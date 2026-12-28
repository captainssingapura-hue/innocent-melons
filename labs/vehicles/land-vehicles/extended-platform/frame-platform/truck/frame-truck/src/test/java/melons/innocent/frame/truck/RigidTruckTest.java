package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.driveline.MidshipShaft;
import melons.innocent.extended.driveline.PropellerShaft;
import melons.innocent.frame.truck.spec.TruckKind;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A rigid truck's chassis: all the tractor's parts on a longer frame, every one reached and none in another; no
 * coupling; nothing over its rails where a body lies; and its three shafts far from whirling and bending little,
 * however its axle goes.
 */
@Tag("slow")
class RigidTruckTest {

    private static final double FINE = 0.5;
    /** The fastest its engine turns, and how far its rear axles are let go up and down. */
    private static final double FASTEST = 2100;
    private static final double TRAVEL = 8;
    /** How far back a body begins, for a cab without a bed. */
    private static final double BODY = -228;
    private static final TruckChassis.Made MADE = new TruckChassis(TruckKind.RIGID).made();

    @Test
    void allOfItReachedMeetingAndNothingInAnythingElse() {
        assertEquals("rigid truck", MADE.title());
        assertEquals(List.of(), MADE.platform().problems());
        assertEquals(List.of(), MADE.assembled().problems(1e-6));
        assertEquals(List.of(), MADE.overlaps());
    }

    @Test
    void nothingToDrawATrailerByAndNothingOverItsRailsWhereABodyLies() {
        assertTrue(MADE.truck().coupling().fifthWheel().isEmpty());
        final double top = MADE.frame().ground() + MADE.frame().rail().high();
        final double wide = MADE.frame().across().at(BODY).far();
        final List<String> over = MADE.assembled().placed().keySet().stream()
                .filter(p -> p.part().group() != Group.TYRES)
                .filter(p -> form(p).points().stream().anyMatch(v -> v.z() < BODY && v.y() > top + 2
                        && Math.abs(v.x()) < wide))
                .map(PartAt::said).toList();
        assertEquals(List.of(), over);
    }

    @Test
    void itsThreeShaftsFarFromWhirlingAndBendingLittle() {
        final List<MidshipShaft> hung = MADE.truck().shafts().midships();
        assertEquals(2, hung.size());
        for (final MidshipShaft one : hung) {
            assertTrue(one.whirls() > 2 * FASTEST, "whirls at " + one.whirls());
            assertTrue(one.bent() < 4.5, "bends " + one.bent());
        }
        final PropellerShaft last = MADE.truck().shafts().main();
        assertTrue(last.whirls() > 2 * FASTEST, "whirls at " + last.whirls());
        final Flange standing = MADE.truck().rolling().flange();
        for (final double up : new double[] {-TRAVEL, 0, TRAVEL}) {
            final Flange now = new Flange(standing.at().plus(new Vec3(0, up, 0)), standing.way());
            assertTrue(Math.abs(last.slid(now)) < 3, "it slides " + last.slid(now));
            for (final double bent : last.bent(now)) {
                assertTrue(bent < (up == 0 ? 4.5 : 8), up + " up, it bends " + bent);
            }
            final Mesh form = last.mesh(now);
            assertEquals(List.of(), MADE.assembled().placed().keySet().stream()
                    .filter(p -> p.part().group() == Group.FRAME)
                    .filter(p -> new Shared(form, form(p), FINE).volume() > 0).map(PartAt::said).toList());
        }
    }

    private Mesh form(final PartAt part) {
        final Vec3 at = MADE.assembled().at(part);
        final Mesh form = part.shape().form();
        return new Mesh(form.points().stream().map(p -> p.plus(at)).toList(), form.facings(), form.corners());
    }
}
