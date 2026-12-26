package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A land's edge, stiff, stops a flight at each of its four sides and lets it slide along; open, the flight goes on
 * past it; and changing the one for the other puts the walls into the scene or takes them out, and nothing else.
 */
class EdgeTest {

    private final Stacked land = new Stacked();
    private final InScene setting = new InScene(land.scene(), false);
    private final Edge edge = new Edge(land, setting);
    private final Bounds all = land.umbrella().bounds();

    @Test
    void stiffAFlightIsStoppedAtEachSideAndSlidesAlongItAndOpenItGoesOnPast() {
        edge.told();
        assertTrue(edge.stiff());
        assertEquals(5, setting.scene().things().size(), "the land and its four walls");
        final KeptOut kept = new KeptOut(setting);
        final double high = all.most().up() + 20_000;
        final Vec3 east = new Vec3(all.most().across() - 150, high, 0);
        final Vec3 on = kept.allowed(east, east.plus(new Vec3(400, 0, 300)));
        assertEquals(east.x(), on.x(), 1e-6, "stopped going east");
        assertEquals(300, on.z(), 1e-6, "and still going north along the edge");
        final Vec3 north = new Vec3(0, high, all.most().along() - 150);
        assertEquals(north.z(), kept.allowed(north, north.plus(new Vec3(0, 0, 400))).z(), 1e-6);
        final Vec3 west = new Vec3(all.least().across() + 150, high, 0);
        assertEquals(west.x(), kept.allowed(west, west.plus(new Vec3(-400, 0, 0))).x(), 1e-6);
        final Vec3 south = new Vec3(0, high, all.least().along() + 150);
        assertEquals(south.z(), kept.allowed(south, south.plus(new Vec3(0, 0, -400))).z(), 1e-6);
        edge.dial().chosen(1);
        edge.told();
        assertFalse(edge.stiff());
        assertEquals(1, setting.scene().things().size(), "the land alone");
        assertEquals(east.x() + 400, new KeptOut(setting).allowed(east, east.plus(new Vec3(400, 0, 300))).x(), 1e-6);
        edge.dial().chosen(0);
        edge.told();
        assertEquals(5, setting.scene().things().size());
    }
}
