package melons.innocent.demos.silverstone;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.real.KeptLand;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Composed;
import melons.innocent.maps.silverstone.SilverstoneCircuit;
import melons.innocent.road.sections.Works;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The circuit as it stands on its land: whoever goes round it is on it all the way, and nothing is in their way. */
class SilverstoneCircuitBaseTest {

    private static final double APART = 500;
    /** Where across it that is looked at, as shares of how wide it is. */
    private static final List<Double> ACROSS = List.of(0.05, 0.5, 0.95);
    private static final double STEP = 12;

    @Test
    void theWholeLapIsTheTracksOwnSurfaceAndClear() {
        Assumptions.assumeTrue(new KeptLand(new SilverstoneLand().place()).had(), "its leaves have not been filled");
        final Base base = new SilverstoneCircuitBase().base();
        final double datum = base.called().datum();
        final InScene setting = new InScene(new Composed(base).scene(), false);
        final Works works = new SilverstoneCircuit().map().sections().getFirst().section().works();
        final List<List<Pose>> sides = works.sides(APART);
        int looked = 0;
        for (int k = 0; k < Math.min(sides.getFirst().size(), sides.getLast().size()); k++) {
            final Pose left = sides.getFirst().get(k);
            final Pose right = sides.getLast().get(k);
            for (final double share : ACROSS) {
                final double x = left.x() + share * (right.x() - left.x());
                final double z = left.z() + share * (right.z() - left.z());
                final double up = left.up() + share * (right.up() - left.up()) - datum;
                assertEquals(up, new Underneath(setting, -1e6).under(x, z, up + 100), 1, x + " " + z);
                assertTrue(setting.barring(setting.figure(new Spot(x, up + STEP, z))).isEmpty(), "in the way at " + x
                        + " " + z);
                looked++;
            }
        }
        assertTrue(looked > 3_000, looked + " places");
    }
}
