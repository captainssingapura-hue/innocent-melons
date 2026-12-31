package melons.innocent.demos.pragser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import java.util.ArrayList;
import java.util.List;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.real.KeptLand;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Composed;
import melons.innocent.maps.pragser.LakePath;
import melons.innocent.maps.pragser.PathText;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** The path round the lake on its land. Passed over where the elevation files have not been fetched. */
class PragserShoreTest {

    private static final double METRE = 100;
    /** How far the survey's and the map's own errors let it be off, in metres. */
    private static final double OFF_THE_MAP = 7;

    private Base base;
    private List<Spot> middle;

    @BeforeEach
    void fetched() {
        Assumptions.assumeTrue(new KeptLand(new PragserWildsee().place()).had(),
                "the lake's leaves have not been filled");
        base = new PragserShoreBase().base();
        final Lengthwise works = (Lengthwise) new LakePath().trace().whole().works();
        final List<List<Pose>> edges = works.lines(METRE, 0, works.length());
        middle = new ArrayList<>();
        for (int k = 0; k < edges.getFirst().size(); k++) {
            middle.add(spot(edges.getFirst().get(k)).plus(spot(edges.getLast().get(k))).times(0.5));
        }
    }

    private Spot spot(final Pose at) {
        return new Spot(at.x(), at.up() - base.called().datum(), at.z());
    }

    @Test
    void itLiesOnTheLandAndOverTheWater() {
        final Relief land = new PragserWildsee().land().relief();
        final double water = new PragserWildsee().land().shape().lakes().orElseThrow().waters().getFirst().middle()
                .up();
        double off = 0;
        for (final Spot one : middle) {
            final double over = one.up() - land.natural(one.across(), one.along());
            assertTrue(Math.abs(over) < 3 * METRE, "over the land by " + over + " at " + one);
            assertTrue(one.up() > water + 30, "at the water at " + one);
            off += Math.abs(over);
        }
        assertTrue(off / middle.size() < 25, "off the land by " + off / middle.size() + " cm on average");
    }

    @Test
    void itLiesWhereTheMapHasIt() {
        final ShoreFinding finding = new ShoreFinding();
        Assumptions.assumeTrue(finding.had(), "the map's file is not there");
        final List<Spot> mapped = finding.mapped();
        for (final Spot one : middle) {
            double least = Double.POSITIVE_INFINITY;
            for (int k = 1; k < mapped.size(); k++) {
                least = Math.min(least, off(one, mapped.get(k - 1), mapped.get(k)));
            }
            assertTrue(least < OFF_THE_MAP * METRE, "off the map by " + least + " at " + one);
        }
    }

    private double off(final Spot spot, final Spot from, final Spot to) {
        final Spot way = to.minus(from);
        final Spot here = spot.minus(from);
        final double square = way.across() * way.across() + way.along() * way.along();
        final double share = square == 0 ? 0 : Math.clamp((here.across() * way.across() + here.along() * way.along())
                / square, 0, 1);
        return Math.hypot(here.across() - share * way.across(), here.along() - share * way.along());
    }

    @Test
    @Tag("slow")
    void whoeverGoesAlongItIsOnItAndNothingBars() {
        final Composed composed = new Composed(base);
        final InScene scene = new InScene(composed.scene(), false);
        final Underneath below = new Underneath(scene, -1e6);
        for (int k = 0; k < middle.size(); k += 3) {
            final Spot at = middle.get(k);
            assertEquals(at.up(), below.under(at.across(), at.along(), at.up() + 100), 5, k + " m along");
            assertEquals(List.of(), List.copyOf(scene.barring(scene.figure(at.plus(new Spot(0, 60, 0))))), k
                    + " m along");
        }
    }

    @Test
    @Tag("slow")
    void itIsWrittenDownAsItIsFound() {
        final ShoreFinding finding = new ShoreFinding();
        Assumptions.assumeTrue(finding.had(), "the map's file is not there");
        final LakePath found = finding.path();
        assertEquals(new PathText().written(new LakePath()), new PathText().written(found));
        assertEquals(new LakePath().laid(base.called().datum()).works(), finding.under(new LakePath()));
    }
}
