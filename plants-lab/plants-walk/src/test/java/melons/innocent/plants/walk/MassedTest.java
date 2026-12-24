package melons.innocent.plants.walk;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Reckoning;
import com.example.fxsuite.vulkan.term.Sample;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Worn;
import melons.innocent.plants.tree.Kind;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A block of wood as one mass: it stands as high as its trees and a little past their feet; and it hides what its trees
 * do, reckoned another way, bough by bough from straight above, and by the rule from anywhere, the more the lower it is
 * looked through, up to all of it from level, and little at its corners and its top.
 */
class MassedTest {

    private static final double ACROSS = 10_000;
    private static final double APART = 700;
    private final List<WoodDrawn.Grown> grown = List.of(new WoodDrawn.Grown(Kind.OAK, Kind.OAK.tree(1)));
    private final Massed massed = new Massed(grown, planted(), ACROSS, false);

    private List<WoodDrawn.Planted> planted() {
        final List<WoodDrawn.Planted> planted = new ArrayList<>();
        for (double x = APART / 2 - ACROSS / 2; x < ACROSS / 2; x += APART) {
            for (double z = APART / 2 - ACROSS / 2; z < ACROSS / 2; z += APART) {
                planted.add(new WoodDrawn.Planted(0, new Mat4(new Vec3(x, 0, z)), 1));
            }
        }
        return planted;
    }

    /** What it hides where the eye's line comes into it at {@code at} going {@code way}. */
    private double hides(final boolean even, final Vec3 at, final Vec3 way) {
        final Vec3 from = way.unit().times(50_000);
        final Sample sample = new Seen().sample(at, 0).with("from", from.x(), from.y(), from.z());
        return new Reckoning(massed.surface(even, false).veils().orElseThrow().node().folded()).at(new
                Worn().given(sample,
                massed.picture()))[0];
    }

    @Test
    void itStandsAsHighAsItsTreesAndPastTheirFeetByAsFarAsTheirWoodIsFromThem() {
        final double top = grown.getFirst().tree().boughs().stream().flatMap(bough ->
                bough.points().stream()).mapToDouble(
                Vec3::y).max().orElseThrow();
        final List<Vec3> points = massed.mesh().points();
        assertEquals(top, points.stream().mapToDouble(Vec3::y).max().orElseThrow(), 1e-6);
        assertEquals(0, points.stream().mapToDouble(Vec3::y).min().orElseThrow(), 1e-6);
        final double out = points.stream().mapToDouble(Vec3::x).max().orElseThrow() - ACROSS / 2;
        assertTrue(out > 50 && out < 500, out + " cm");
        assertEquals(10, massed.mesh().triangles());
    }

    @Test
    void fromStraightAboveItHidesWhatItsBoughsDoCountedOneByOneWhereTheyStand() {
        final double counted = 1 - Arrays.stream(massed.wood().over()).average().orElseThrow();
        assertEquals(counted, 1 - massed.lets(90), 0.06);
        assertEquals(1 - massed.lets(90), hides(true, new Vec3(0, massed.wood().top(), 0), new Vec3(0, -1, 0)), 0.02);
    }

    @Test
    void itHidesMoreTheLowerItIsLookedThroughAndAllOfWhatIsBehindItFromLevel() {
        double was = 0;
        for (final double up : new double[] {90, 60, 45, 30, 15}) {
            final double turned = Math.toRadians(up);
            final double now = hides(true, new Vec3(0, massed.wood().top(), 0), new Vec3(0, -Math.sin(turned), Math.cos(
                    turned)));
            assertEquals(1 - massed.lets(up), now, 0.03, up + " degrees up");
            assertTrue(now > was, up + " degrees up");
            was = now;
        }
        assertTrue(hides(true, new Vec3(0, 800, -massed.wood().half()), new Vec3(0, 0, 1)) > 0.9);
    }

    @Test
    void itsCornersAndItsTopAreThin() {
        final double half = massed.wood().half();
        final double corner = hides(true, new Vec3(half - 100, 800, -half), new Vec3(1, 0, 1));
        final double top = hides(true, new Vec3(0, massed.wood().top() - 10, -half), new Vec3(0, 0, 1));
        assertTrue(corner < 0.1, "a corner " + corner);
        assertTrue(top < hides(true, new Vec3(0, 800, -half), new Vec3(0, 0, 1)) - 0.2, "its top " + top);
    }

    @Test
    void crownsAndGapsAreToldAndComeToTheSameOnTheWhole() {
        double sum = 0;
        double least = 1;
        double most = 0;
        final int spots = 20;
        for (int spot = 0; spot < spots * spots; spot++) {
            final double one = hides(false, new Vec3((spot % spots * 97 + 13) - 1_000, massed.wood().top(), spot /
                    spots * 89
                    - 900), new Vec3(0, -1, 0));
            sum += one;
            least = Math.min(least, one);
            most = Math.max(most, one);
        }
        assertEquals(1 - massed.lets(90), sum / spots / spots, 0.06);
        assertTrue(least < 1 - massed.lets(90) - 0.1 && most > 1 - massed.lets(90) + 0.2, least + " to " + most);
    }
}
