package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.pickup.spec.ArmBracket;
import melons.innocent.frame.pickup.spec.FrontMounts;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.spec.Crossmember;
import melons.innocent.frame.spec.Thicknesses;
import melons.innocent.parts.checks.Closed;
import melons.innocent.parts.checks.CutAcross;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Side;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What carries the front suspension: each closed everywhere, however thick; a bolt straight through both cheeks of each
 * bracket and room between them; room under the tower for a coil; the lower brackets under the crossmembers that tie
 * them; and all of them where their figures say once the frame is put together, and mirrored on the left.
 */
class FrontMountsTest {

    private static final double COIL = 12;

    private final PickupFrame frame = new PickupFrame();
    private final FrontMounts mounts = frame.suspension();

    @Test
    void eachClosedEverywhereHoweverThick() {
        for (final double thick : new double[] {Thicknesses.THINNEST, 0.35, 0.5, Thicknesses.THICKEST}) {
            final PickupFrame made = new PickupFrame(frame.wheelbase(), frame.ground(), frame.pressed(),
                    new Thicknesses(thick));
            new Closed(new CoilTower(made).arch()).checked();
            new Closed(new CoilTower(made).wall()).checked();
            for (final ArmBracket b : mounts.brackets()) {
                new Closed(new Clevis(made, b).form()).checked();
                assertTrue(new Weighing().volume(new Clevis(made, b).form()) > 0, b.name());
            }
        }
    }

    @Test
    void aBoltStraightThroughBothCheeksAndRoomBetweenThem() {
        for (final ArmBracket b : mounts.brackets()) {
            final Mesh form = new Clevis(frame, b).form();
            final double cheek = b.between() / 2 + 0.25;
            for (final double ahead : new double[] {cheek, -cheek}) {
                final CutAcross cut = new CutAcross(form, ahead);
                assertTrue(!cut.steel(0.01, 0.01) && !cut.steel(b.bolt() / 2 - 0.05, 0.01), b.name() + ": the hole");
                assertTrue(cut.steel(b.bolt() / 2 + 0.1, 0.01) && cut.steel(0.01, b.bolt() / 2 + 0.1)
                        && cut.steel(0.01, -b.bolt() / 2 - 0.1), b.name() + ": steel round it");
            }
            for (double ahead = 0.1 - b.between() / 2; ahead < b.between() / 2 - 0.1; ahead += 0.3) {
                final CutAcross cut = new CutAcross(form, ahead);
                for (double out = 0.01 - b.round() * 0.9; out < b.round(); out += 0.2) {
                    assertTrue(!cut.steel(out, 0.01), b.name() + ": room for the bush");
                }
            }
        }
    }

    @Test
    void roomUnderTheTowerForACoilLeaningClearOfTheRail() {
        final Vec3 top = new CoilTower(frame).at();
        final double lean = Math.toRadians(18);
        final CutAcross tower = new CutAcross(new CoilTower(frame).part().form(), 0.003);
        for (double down = 1; down < 40; down += 1) {
            final double middle = down * Math.tan(lean);
            for (final double side : new double[] {-1, 1}) {
                final double x = middle + side * COIL / 2 / Math.cos(lean);
                assertTrue(!tower.steel(x, -down), "clear of the tower, " + down + " down");
            }
            final double rail = frame.upright().at(top.z()).far();
            if (top.y() - down < rail) {
                assertTrue(top.x() + middle - COIL / 2 / Math.cos(lean) > frame.across().at(top.z()).far(),
                        "clear of the rail, " + down + " down");
            }
        }
        assertTrue(mounts.tower().wide() - 1 > COIL + 4, "and between its legs");
    }

    @Test
    void theLowerBracketsByTheCrossmembersThatTieThem() {
        final Crossmember front = frame.frontCrossmembers().get(0);
        final Crossmember engine = frame.frontCrossmembers().get(1);
        assertEquals(front.along(), mounts.lower().getFirst().along(), front.wide() / 2);
        assertEquals(engine.along(), mounts.lower().getLast().along(), engine.wide() / 2);
        assertTrue(mounts.upper().getLast().up() < mounts.upper().getFirst().up(), "lower behind, against diving");
    }

    @Test
    void whereTheirFiguresSayOnceTheFrameIsPutTogetherAndMirroredOnTheLeft() {
        final Map<PartAt, Vec3> placed = new FrameSoFar(frame).assembled().placed();
        int found = 0;
        for (final ArmBracket b : mounts.brackets()) {
            for (final PartAt p : placed.keySet()) {
                if (p.part().name().equals(b.name())) {
                    final double side = p.side() == Side.RIGHT ? 1 : -1;
                    assertEquals(0, placed.get(p).minus(new Vec3(side * b.out(), b.up(), b.along())).length(), 1e-9);
                    assertTrue(p.part().is(new FrameParts.FrontSuspensionMounts()));
                    found++;
                }
            }
        }
        assertEquals(8, found);
    }
}
