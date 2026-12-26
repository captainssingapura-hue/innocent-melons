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
import melons.innocent.grounds.works.under.Bridge;
import melons.innocent.grounds.works.under.Earthwork;
import melons.innocent.grounds.works.under.Fitted;
import melons.innocent.grounds.works.under.FittedBridge;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.grounds.works.under.Proposed;
import melons.innocent.grounds.works.under.ProposedBridge;
import melons.innocent.grounds.works.under.Sides;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.road.sections.ForkSection;
import melons.innocent.road.sections.ForkWorks;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.dressing.CommonDressing;
import melons.innocent.road.sections.town.TownMap;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Every fork of the made-up map, each by itself on level land: on an earthwork, or on a bridge where it is high. */
@Tag("slow")
class LaidForkTest {

    private static final double DATUM = -5_000;
    private static final double HIGH = 420;

    private record Level() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 5_000;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    private final Relief land = new Relief(new Level(), 1_600_000, 1_400_000, 100_000, 1_000);
    private final List<ForkSection> forks = new TownMap().map().sections().stream().map(one -> one.section()).filter(
            ForkSection.class::isInstance).map(ForkSection.class::cast).toList();

    private LaidRoad on(final Supporting work, final ForkSection fork) {
        return new LaidRoad(work, List.of(new LaidRoad.Of(fork, new CommonDressing().dressing())), DATUM);
    }

    private LaidRoad laid(final ForkSection fork) {
        final ForkWorks works = new ForkWorks(fork);
        final List<Part> part = List.of(new Part(fork.name(), 0, Math.floor(works.length() * 10) / 1_000));
        final Sides any = new Sides(List.of(new Sides.At(0, new Sides.Side(1, 1), new Sides.Side(1, 1))));
        final LaidRoad asked = on(new Earthwork("any", part, Optional.empty(), any, any, 1), fork);
        if (works.outline(400).stream().anyMatch(at -> at.up() > HIGH)) {
            final Bridge bridge = new ProposedBridge(fork.name() + ": bridge", part, asked.undersides(), land, DATUM)
                    .found();
            assertEquals(List.of(), new FittedBridge(bridge, asked.undersides(), land, DATUM).problems());
            return on(bridge, fork);
        }
        final Earthwork earth = new Proposed(fork.name() + ": earthwork", part, asked.undersides(), land, DATUM)
                .found();
        // some are deeper than any cutting is to be, for a box to be round them: that is for whoever divides them
        assertTrue(new Fitted(earth, asked.undersides(), land, DATUM).problems().stream().allMatch(one -> one
                .startsWith("its surface is -8.")), fork.name());
        return on(earth, fork);
    }

    @Test
    void whoeverGoesByAnyLaneOfOneIsOnItAllTheWayAndNothingBars() {
        for (final ForkSection fork : forks) {
            final Stretch one = laid(fork).on(land);
            final Composed composed = new Composed(new Sited(land.with(one.dug()), List.of(), List.of()), List.of(one));
            final InScene scene = new InScene(composed.scene(), false);
            final Underneath below = new Underneath(scene, -1e6);
            final ForkWorks works = new ForkWorks(fork);
            for (final Way way : works.ways()) {
                final List<Pose> path = works.path(way, 500);
                for (final Pose at : path.subList(1, path.size() - 1)) {
                    final double up = at.up() - DATUM;
                    assertEquals(up, below.under(at.x(), at.z(), up + 100), 1.5, fork.name() + " by " + way);
                    assertEquals(List.of(), List.copyOf(scene.barring(scene.figure(new Spot(at.x(), up + 4, at.z())))),
                            fork.name() + " by " + way);
                }
            }
        }
    }
}
