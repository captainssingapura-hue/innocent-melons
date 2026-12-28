package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The forms a mock is made of are closed and face out: each holds as much as it should, wherever it is. */
class FormsTest {

    private final Forms forms = new Forms();
    private final Vec3 there = new Vec3(300, 40, -700);

    /** How much a closed form holds, which comes out less than nothing where it is inside out. */
    private double holds(final Mesh mesh) {
        double sum = 0;
        for (int triangle = 0; triangle < mesh.triangles(); triangle++) {
            sum += mesh.corner(triangle, 0).dot(mesh.corner(triangle, 1).cross(mesh.corner(triangle, 2))) / 6;
        }
        return sum;
    }

    @Test
    void aBarHoldsItsThicknessByItsLengthWhicheverWayItGoes() {
        for (final Vec3 way : List.of(new Vec3(50, 0, 0), new Vec3(-50, 0, 0), new Vec3(0, 50, 0), new Vec3(0, -50, 0),
                new Vec3(0, 0, 50), new Vec3(0, 0, -50), new Vec3(30, -40, 0))) {
            assertEquals(50 * 4 * 6, holds(forms.bar(there, there.plus(way), 4, 6)), 0.01, way.toString());
        }
        assertEquals(10 * 20 * 30, holds(forms.box(there, there.plus(new Vec3(-10, 20, -30)))), 0.01);
    }

    @Test
    void aPaneHoldsItsThicknessByItsSizeWhicheverWayRoundItsCornersAre() {
        final Vec3 across = there.plus(new Vec3(40, 0, 0));
        final Vec3 up = new Vec3(0, 30, 0);
        assertEquals(40 * 30 * 2, holds(forms.pane(2, there, across, across.plus(up), there.plus(up))), 0.01);
        assertEquals(40 * 30 * 2, holds(forms.pane(2, there.plus(up), across.plus(up), across, there)), 0.01);
    }

    @Test
    void aGuardHoldsItsShareOfItsRing() {
        final double ring = Math.PI * (55 * 55 - 50 * 50) * 20;
        assertEquals(ring / 2, holds(forms.guard(there, 50, new double[] {20, 5}, 0, 180)), ring / 50);
        assertEquals(ring / 2, holds(forms.guard(there, 50, new double[] {20, 5}, -180, 0)), ring / 50);
    }

    @Test
    void whatIsTurnedHoldsWhatADrumDoesWhicheverWayItLies() {
        final double drum = Math.PI * 30 * 30 * 12;
        for (final Turned.About about : Turned.About.values()) {
            assertEquals(drum, holds(forms.moved(new Turned(about, 30, 12).mesh(), there)), drum / 50, about.name());
        }
    }

    @Test
    void aLoftWithAStepInItHoldsBothItsParts() {
        assertEquals(20 * 10 * 50 + 20 * 25 * 30, holds(new Loft(new Rib(-50, 0, 10, 10), new Rib(0, 0, 10, 10),
                new Rib(0, 0, 25, 10), new Rib(30, 0, 25, 10)).mesh()), 0.01);
    }

    /** An arch takes half a disc out of a body, right through it. */
    @Test
    void anArchIsCutThroughABody() {
        final Mesh cut = new Shell(-100, 100, new Line(20), new Line(100), new Line(40), 1, List.of(
                new Shell.Arch(0, 20, 30))).mesh();
        assertEquals(200 * 80 * 80 - Math.PI * 30 * 30 / 2 * 80, holds(cut), 3_000);
    }
}
