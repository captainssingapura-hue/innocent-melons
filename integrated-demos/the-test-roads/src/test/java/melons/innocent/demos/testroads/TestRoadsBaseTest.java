package melons.innocent.demos.testroads;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Scene;
import melons.innocent.driving.guidance.Finder;
import melons.innocent.driving.guidance.Fix;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Composed;
import melons.innocent.maps.testroads.TestRoads;
import melons.innocent.road.sections.Joint;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Whoever goes along any lane of the roads as they are laid has the road under them and nothing in their way, from each
 * piece onto the next as well; and is found there on the roads as they are specified.
 */
@Tag("slow")
class TestRoadsBaseTest {

    private static final double APART = 1_000;
    private static final int EVERY = 14;
    /** How far before and past where a lane goes on into the next piece's it is looked at, in centimetres. */
    private static final List<Double> ROUND_A_JOIN = List.of(-15.0, -2.0, 2.0, 15.0);
    private static final int AT_ONCE = 8;

    /** A place to be at: in which piece, going which of its ways, where, how high and heading which way. */
    private record Place(String piece, Way way, double x, double z, double up, double yaw, boolean found) {
    }

    @Test
    void everyLaneIsGoneAlongAndFound() {
        final Base base = new TestRoadsBase().base();
        final double datum = base.called().datum();
        final MapWorks map = new MapWorks(new TestRoads().map());
        final List<Place> places = new ArrayList<>();
        map.works().forEach((name, works) -> works.ways().forEach(way -> places.addAll(along(map, name, works, way))));
        assertTrue(places.size() > 10_000, "and there are many: " + places.size());
        final Scene scene = new Composed(base).scene();
        final Finder finder = new Finder(map);
        // each thread has its own look at the scene
        final List<String> wrong = IntStream.range(0, AT_ONCE).parallel().boxed().flatMap(from -> {
            final InScene setting = new InScene(scene, false);
            return IntStream.iterate(from, k -> k < places.size(), k -> k + AT_ONCE).mapToObj(places::get).flatMap(
                    place -> wrong(place, setting, finder, datum).stream());
        }).toList();
        assertEquals(List.of(), wrong);
    }

    /** Places along one way through a piece, and round where that goes on into the next. */
    private List<Place> along(final MapWorks map, final String name, final Works works, final Way way) {
        final List<Place> places = new ArrayList<>();
        final List<Pose> lane = works.path(way, APART);
        for (int k = 1; k + 1 < lane.size(); k += EVERY) {
            places.add(place(name, way, lane.get(k), lane.get(k + 1), 0, works instanceof Lengthwise));
        }
        if (map.next(new Joint(name, way.goes(), works.out(way.goes()))).isPresent()) {
            final Pose last = lane.getLast();
            final Pose before = lane.get(lane.size() - 2);
            final double length = Math.hypot(last.x() - before.x(), last.z() - before.z());
            ROUND_A_JOIN.forEach(past -> places.add(place(name, way, before, last, (length + past) / length, false)));
        }
        return places;
    }

    /** So much of the way from one spot to another, and as high as it is there. */
    private Place place(final String piece, final Way way, final Pose from, final Pose to, final double share,
                        final boolean found) {
        return new Place(piece, way, from.x() + share * (to.x() - from.x()), from.z() + share * (to.z() - from.z()),
                from.up() + share * (to.up() - from.up()), Math.toDegrees(Math.atan2(to.x() - from.x(), to.z()
                - from.z())), found);
    }

    private Optional<String> wrong(final Place at, final InScene setting, final Finder finder, final double datum) {
        final double up = at.up() - datum;
        final double on = new Underneath(setting, -1e6).under(at.x(), at.z(), up + 100);
        final boolean barred = !setting.barring(setting.figure(new Spot(at.x(), up + 12, at.z()))).isEmpty();
        final boolean lost = at.found() && finder.spot(new Fix(at.x(), at.z(), on + datum, at.yaw())).filter(spot ->
                spot.section().equals(at.piece()) && spot.way().equals(at.way())).isEmpty();
        return Stream.of(Math.abs(on - up) > 4 ? "the road is not under them" : "", barred ? "something is in their way"
                : "", lost ? "they are not found" : "").filter(said -> !said.isEmpty()).findFirst().map(said -> said
                + ": " + at);
    }
}
