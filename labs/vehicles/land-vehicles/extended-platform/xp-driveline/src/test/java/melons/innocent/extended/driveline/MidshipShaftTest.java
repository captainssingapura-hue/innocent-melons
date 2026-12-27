package melons.innocent.extended.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.rear.Flange;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Shared;
import melons.innocent.vehiclelab.forms.Shapes;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The first of two shafts to an axle: each of its parts closed and none in another; and bent no more than it must. */
class MidshipShaftTest {

    private final MidshipShaft shaft = new MidshipShaft(new Flange(new Vec3(0, 10, 0), new Vec3(0, 0, -1)),
            new Vec3(0, 0, -100), new MidshipSize(new JointSize(8.3, 7.6, 1.9, 2.9, 1.6, 8.5, 7.4, 7.5),
            new Tubing(6.5, 0.5), 9, 3, 5.5, 7.6, 1.7, 0.6, 5.5), new Shapes(24));

    @Test
    void eachPartClosedAndNoneInAnother() {
        final List<Part> parts = List.of(shaft.bearing("bearing"), shaft.cushion("rubber"),
                shaft.hanger("hanger", 9.6));
        final Vec3 held = shaft.held();
        parts.forEach(p -> assertEquals(0, new Closing().open(p.form()), p.name()));
        assertEquals(0, new Closing().open(shaft.mesh(0.4)));
        assertEquals(new Vec3(0, 0, 0), parts.getFirst().point(MidshipShaft.BEARING).at());
        assertEquals(held.y() - 9.6, parts.getLast().point(MidshipShaft.BEARING).at().y(), 1e-9);
        assertTrue(new Shared(parts.get(0).form(), parts.get(1).form(), 0.1).volume() < 0.3);
    }

    @Test
    void bendsAsFarAsItFallsAndTheNextGoesOnFromIt() {
        assertEquals(Math.toDegrees(Math.atan(10 / 91.7)), shaft.bent(), 0.01);
        assertEquals(5.5, shaft.to().at().minus(shaft.held()).length(), 1e-9);
        assertTrue(shaft.whirls() > 20000, "so short, it whirls only at " + shaft.whirls());
    }
}
