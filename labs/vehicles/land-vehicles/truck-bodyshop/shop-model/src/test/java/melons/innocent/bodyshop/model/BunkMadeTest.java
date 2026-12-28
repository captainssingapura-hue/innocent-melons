package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.frame.truck.spec.CabKind;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.forms.Blocks;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A sleeper's bed as the law wants one, measured in the cab as it is built. */
class BunkMadeTest {

    private static final double INCH = 2.54;
    private static final double FINE = 0.5;
    private final Map<String, Mesh> cab = new Stood(new CabMade(new SafetyCell(CabKind.SLEEPER), true).assembled())
            .forms();
    private final Mesh mattress = cab.get(BunkMade.MATTRESS);

    @Test
    void aMattressLongWideAndThickEnough() {
        assertTrue(most(0) - least(0) > 75 * INCH, "long");
        assertTrue(most(2) - least(2) > 24 * INCH, "wide");
        assertTrue(most(1) - least(1) > 4 * INCH, "thick");
    }

    @Test
    void roomOverItThatNothingIsIn() {
        final double middle = (most(2) + least(2)) / 2;
        final Mesh room = new Blocks().box(-37.5 * INCH, 37.5 * INCH, most(1) + 0.01, most(1) + 24 * INCH,
                middle - 12 * INCH, middle + 12 * INCH);
        assertEquals(List.of(), in(room, true));
    }

    /** The net and its straps let go: 36 in wide and 18 high, out over the front of the mattress. */
    @Test
    void aWayOutToTheSeats() {
        final Mesh way = new Blocks().box(-18 * INCH, 18 * INCH, most(1) + 0.01, most(1) + 18 * INCH, most(2) - 20, 5);
        assertEquals(List.of(), in(way, false));
    }

    /** What is in {@code room}; what keeps whoever sleeps there in too, if that is {@code done} up. */
    private List<String> in(final Mesh room, final boolean done) {
        return cab.keySet().stream().filter(name -> done || !name.contains("bunk strap")
                        && !name.equals(BunkStraps.NET))
                .filter(name -> new Shared(room, cab.get(name), FINE).volume() > 0).toList();
    }

    private double most(final int way) {
        return mattress.points().stream().mapToDouble(p -> on(p, way)).max().orElseThrow();
    }

    private double least(final int way) {
        return mattress.points().stream().mapToDouble(p -> on(p, way)).min().orElseThrow();
    }

    private double on(final Vec3 p, final int way) {
        return way == 0 ? p.x() : way == 1 ? p.y() : p.z();
    }
}
