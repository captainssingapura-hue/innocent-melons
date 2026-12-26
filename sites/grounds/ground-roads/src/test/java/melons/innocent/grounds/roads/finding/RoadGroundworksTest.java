package melons.innocent.grounds.roads.finding;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.roads.LaidMap;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.Sited;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.grounds.works.under.Bridge;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.grounds.works.under.SupportingText;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;
import melons.innocent.road.sections.dressing.CommonDressing;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.sections.town.TownMap;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The groundworks proposed for the whole of the made-up map's network, on level land. */
@Tag("slow")
class RoadGroundworksTest {

    private static final double DATUM = -5_000;
    private static final int LOOKS = 2_500;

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

    /** Somewhere a road is, and how high. */
    private record Place(String on, Spot spot) {
    }

    private final Relief land = new Relief(new Level(), 1_600_000, 1_400_000, 100_000, 1_000);
    private final RoadMap town = new TownMap().map();
    private final Dressing usual = new CommonDressing().dressing();

    @Test
    void allOfItIsSupportedAndWhoeverGoesByAnyLaneOfItIsOnItAndNothingBars() {
        final List<Supporting> works = new RoadGroundworks(town, usual, land, DATUM).found();
        final LaidMap laid = new LaidMap(town, works, usual, DATUM);
        assertEquals(List.of(), laid.problems());
        assertTrue(works.size() < town.sections().size() / 3, "one under many sections: " + works.size());
        final SupportingText text = new SupportingText();
        assertEquals(works.stream().map(Supporting::name).toList(), text.all(String.join("\n", works.stream().map(one ->
                text.text(one, "Found.")).toList())).stream().map(Supporting::name).toList());
        gone(laid);
        missed(works);
    }

    private void gone(final LaidMap laid) {
        final List<Stretch> all = laid.laid().parallelStream().map(one -> one.on(land)).toList();
        final Composed composed = new Composed(new Sited(land.with(all.stream().flatMap(one -> one.dug().stream())
                .toList()), List.of(), List.of()), all);
        final InScene scene = new InScene(composed.scene(), false);
        final Underneath below = new Underneath(scene, -1e6);
        final List<Place> places = places();
        Collections.shuffle(places, new Random(11));
        for (final Place place : places.subList(0, LOOKS)) {
            final Spot at = place.spot();
            assertEquals(at.up(), below.under(at.across(), at.along(), at.up() + 100), 3, place.on());
            assertEquals(List.of(), List.copyOf(scene.barring(scene.figure(at.plus(new Spot(0, 12, 0))))), place.on());
        }
    }

    /** Places along every lane there is, and just before and after where each section ends. */
    private List<Place> places() {
        final List<Place> places = new ArrayList<>();
        for (final Owned one : town.sections()) {
            final Works works = one.section().works();
            for (final Way way : works.ways()) {
                final List<Pose> lane = works.path(way, 1_000);
                for (int k = 0; k < lane.size(); k += 12) {
                    final Pose at = lane.get(k);
                    places.add(new Place(one.section().name(), new Spot(at.x(), at.up() - DATUM, at.z())));
                }
                final Pose last = lane.getLast();
                places.add(new Place(one.section().name(), new Spot(last.x(), last.up() - DATUM, last.z())));
            }
        }
        return places;
    }

    /** Without one of them something has nothing under it, and that is said. */
    private void missed(final List<Supporting> works) {
        final Supporting gone = works.stream().filter(Bridge.class::isInstance).findFirst().orElseThrow();
        final List<String> problems = new LaidMap(town, works.stream().filter(one -> one != gone).toList(), usual,
                DATUM).problems();
        assertEquals(gone.supports().size(), problems.size());
        assertTrue(problems.getFirst().startsWith("nothing is under "), problems.toString());
    }
}
