package melons.innocent.grounds.roads;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.Sited;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.grounds.works.under.FittedFormation;
import melons.innocent.grounds.works.under.Formation;
import melons.innocent.grounds.works.under.ProposedFormation;
import melons.innocent.grounds.works.under.Sides;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.Works;
import melons.innocent.road.sections.town.TownMap;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Every junction of the made-up map, each on a formation had from it, on land that knows of neither. */
@Tag("slow")
class LaidJunctionTest {

    /** How high the land is where height over the sea is nothing. */
    private static final double DATUM = -5_000;

    /** As high everywhere, or leaning a little, so that a junction is partly in it and partly over it. */
    private record Plain(double leans) implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 5_000 + leans * across;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    private final List<JunctionSection> junctions = new TownMap().map().sections().stream().map(one -> one.section())
            .filter(JunctionSection.class::isInstance).map(JunctionSection.class::cast).toList();

    private LaidJunction laid(final JunctionSection junction, final Relief land) {
        final Sides.Side any = new Sides.Side(1, 1);
        final LaidJunction asked = new LaidJunction(new Formation("any", junction.name(), any, any, 1), junction,
                DATUM);
        final Formation work = new ProposedFormation(junction.name(), asked.underside(), land, DATUM).found();
        assertEquals(List.of(), new FittedFormation(work, asked.underside(), land, DATUM).problems(), junction.name());
        return new LaidJunction(work, junction, DATUM);
    }

    @Test
    void whoeverGoesThroughOneIsOnItAllTheWayAndNothingBars() {
        assertEquals(26, junctions.size());
        for (final double leans : new double[] {0, 0.004}) {
            final Relief land = new Relief(new Plain(leans), 1_600_000, 1_400_000, 100_000, 1_000);
            final List<Stretch> all = junctions.parallelStream().map(one -> laid(one, land).on(land)).toList();
            final Composed composed = new Composed(new Sited(land.with(all.stream().flatMap(one -> one.dug().stream())
                    .toList()), List.of(), List.of()), all);
            final InScene scene = new InScene(composed.scene(), false);
            final Underneath below = new Underneath(scene, -1e6);
            for (final JunctionSection junction : junctions) {
                final Works works = junction.works();
                works.ways().stream().filter(way -> way.in() == 1 && way.out() == 1).forEach(way -> {
                    final List<Pose> path = works.path(way, 300);
                    for (final Pose at : path.subList(1, path.size() - 1)) {
                        final double up = at.up() - DATUM;
                        assertEquals(up, below.under(at.x(), at.z(), up + 100), 1, junction.name() + " by " + way);
                        assertEquals(List.of(), List.copyOf(scene.barring(scene.figure(new Spot(at.x(), up + 2, at
                                .z())))), junction.name() + " by " + way);
                    }
                });
            }
        }
    }

    @Test
    void aFormationIsUnderNoOtherJunctionThanItsOwn() {
        final Sides.Side any = new Sides.Side(1, 1);
        assertThrows(IllegalArgumentException.class, () -> new LaidJunction(new Formation("any", "elsewhere", any, any,
                1), junctions.getFirst(), DATUM));
    }
}
