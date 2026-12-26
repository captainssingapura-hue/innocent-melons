package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.spec.SafetyCell;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The lamps on a truck's front as high as the American rule on lamps, 49 CFR 571.108, lets them be, and those on its
 * roof as far apart; all in the truck's frame, the ground at nought.
 */
class LampsTest {

    /** A headlamp's height, 22 to 54 inches; a front turn lamp's, 15 to 83. */
    private static final double HEAD_LOW = 55.9;
    private static final double HEAD_HIGH = 137.2;
    private static final double TURN_LOW = 38.1;
    private static final double TURN_HIGH = 210.8;
    /** How far apart the middle roof lamps are, 6 to 12 inches. */
    private static final double CLOSE = 15.2;
    private static final double FAR = 30.5;

    @Test
    void theHeadlampsAndTheTurnLampsAsHighAsTheyMayBe() {
        final Map<String, Mesh> bonnet = new Stood(new BonnetMade().assembled()).forms();
        final Vec3 near = middle(bonnet.get("low beam"));
        final Vec3 far = middle(bonnet.get("high beam"));
        final Vec3 turn = middle(bonnet.get("front turn lamp"));
        assertTrue(near.y() > HEAD_LOW && near.y() < HEAD_HIGH, "low beam " + near.y());
        assertTrue(far.y() > HEAD_LOW && far.y() < HEAD_HIGH, "high beam " + far.y());
        assertTrue(turn.y() > TURN_LOW && turn.y() < TURN_HIGH, "turn lamp " + turn.y());
        assertTrue(near.x() > far.x(), "the low beam further out");
    }

    @Test
    void theRoofLampsApartAsTheyMayBeAndAllAsHigh() {
        final Map<String, Mesh> cab = new Stood(new CabMade(new SafetyCell(), true).assembled()).forms();
        final Vec3 middle = middle(cab.get("middle roof lamp"));
        final Vec3 beside = middle(cab.get("roof lamp beside it"));
        final Vec3 edge = middle(cab.get("roof lamp at the edge"));
        assertEquals(0, middle.x(), 1e-6);
        assertTrue(beside.x() > CLOSE && beside.x() < FAR, "beside it " + beside.x());
        assertTrue(edge.x() > beside.x() + FAR, "at the edge " + edge.x());
        assertTrue(middle.y() - edge.y() < 8, "as high, but for the roof's own round");
    }

    private Vec3 middle(final Mesh mesh) {
        final double[] low = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
        final double[] high = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        for (final Vec3 p : mesh.points()) {
            final double[] at = {p.x(), p.y(), p.z()};
            for (int k = 0; k < at.length; k++) {
                low[k] = Math.min(low[k], at[k]);
                high[k] = Math.max(high[k], at[k]);
            }
        }
        return new Vec3((low[0] + high[0]) / 2, (low[1] + high[1]) / 2, (low[2] + high[2]) / 2);
    }
}
