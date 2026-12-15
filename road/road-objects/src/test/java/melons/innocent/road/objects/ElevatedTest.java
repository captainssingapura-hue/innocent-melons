package melons.innocent.road.objects;

import com.example.fxsuite.avatar.build.Point;
import com.example.fxsuite.historian.Civilization;
import com.example.fxsuite.historian.CommonEras;
import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.loose.Loose;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Asked;
import melons.innocent.core.rest.Core;
import melons.innocent.core.rest.Ground;
import melons.innocent.core.rest.State;
import melons.innocent.core.sheet.Line;
import melons.innocent.core.surface.Facts;
import melons.innocent.core.tick.Ticker;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Walker;
import melons.innocent.core.walk.Walks;
import melons.innocent.core.walk.Wish;
import melons.innocent.core.whole.Asking;
import melons.innocent.core.whole.Dispatcher;
import melons.innocent.core.whole.Whole;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Shapes;
import melons.innocent.road.bridge.Carried;
import melons.innocent.road.bridge.ElevatedRoadSpec;
import melons.innocent.road.bridge.GenericElevatedRoad;
import melons.innocent.road.bridge.Piers;
import melons.innocent.road.surface.Course;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The road works' elevated road, the one that is driven, stood in the core's world as objects and walked: a ramp
 * climbing 6% to eleven metres, 120 m of viaduct, and a spiral of a turn and a half back down. Each of the road
 * works' courses is the same line in the core's terms. Every piece is a thing with a name of its own. A walker
 * runs up the ramp from the ground and on along the viaduct, its feet on the road all the way; on the viaduct it
 * is stopped by the parapet; set down over the spiral where two turns pass, it comes down on the turn nearest
 * under it, whichever that is; and on the ground it is stopped by a pier's column.
 */
class ElevatedTest {

    private static final String SOMEONE = "someone";

    private final GenericElevatedRoad road = new GenericElevatedRoad();
    private final ElevatedRoadSpec<Civilization, CommonEras.Contemporary> spec = new ElevatedRoadSpec<>(2, 350, 100,
            1_100, 0.06, 12_000, 3_000, Piers.SINGLE, 1_800, 1.5, Carried.CORE);
    private final Elevated elevated = new Elevated(road, spec);
    private final Facts dry = new Facts() {
        @Override
        public Node material(final String provider, final Spot spot) {
            return new Shapes.Swept();
        }

        @Override
        public Node condition(final String provider, final Spot spot) {
            return new Conditions.Dry();
        }
    };
    private final Dispatcher dispatcher = new Dispatcher(new Core<>(new Loose()), new Walks(), dry);
    private final Walker someone = new Walker(SOMEONE).reaching(0);
    private final Spot nowhere = new Spot(0, 0, 0);
    /** How high the road's top is over its course along its middle: its least, and its crown. */
    private final double crowned = 5 + 0.025 * 900 / 2;

    private Whole world(final Standing standing) {
        return new Whole(elevated.stood(new State(new Ground(), new Ticker()))).walked(someone, standing);
    }

    private Whole ticked(final Whole whole, final Wish wish) {
        return dispatcher.ticked(whole, new Asking(new Asked(), Map.of(SOMEONE, wish))).whole();
    }

    @Test
    void eachOfTheRoadWorksCoursesIsTheSameLineInTheCoresTerms() {
        for (final Course course : List.of(road.ramp(spec).course(), road.viaduct(spec).course(),
                road.spiral(spec).line())) {
            final Line line = new Lined(course).line();
            assertEquals(course.length(), line.length(), 1e-6);
            for (int part = 0; part <= 20; part++) {
                final double s = course.length() * part / 20;
                final Point at = course.at(s);
                assertEquals(0, line.at(s).minus(new Spot(at.across(), at.up(), at.along())).length(), 1e-6,
                        "the same place, " + s + " along " + course);
                assertEquals(0, Math.sin(line.heading(s) - course.heading(s)), 1e-9, "heading the same way");
                assertEquals(1, Math.cos(line.heading(s) - course.heading(s)), 1e-9);
                // and a spot beside the course is found on the line where the course put it
                final Point beside = course.beside(s, 120, 0);
                assertTrue(line.abreast(beside.across(), beside.along()).stream().anyMatch(pass ->
                        Math.abs(pass.far() - s) < 1e-4 && Math.abs(pass.aside() - 120) < 1e-6), "found again");
            }
        }
    }

    @Test
    void everyPieceIsAThingWithANameOfItsOwn() {
        final List<Piece> pieces = elevated.pieces();
        assertEquals(pieces.size(), new HashSet<>(pieces.stream().map(Piece::name).toList()).size());
        final List<String> names = pieces.stream().map(Piece::name).toList();
        assertTrue(names.containsAll(List.of("the ramp road", "the ramp deck", "the ramp left parapet",
                "the viaduct road", "the viaduct pier 1 cap", "the viaduct pier 1 column 1", "the spiral road",
                "the spiral deck", "the spiral core", "the viaduct abutment")), names.toString());
        assertTrue(pieces.stream().allMatch(piece -> piece.rigid().unmoving()), "none of it ever moves");
        // one deck to the spiral, for all its turns
        assertEquals(1, names.stream().filter(name -> name.equals("the spiral deck")).count());
    }

    @Test
    void aWalkerRunsUpTheRampFromTheGroundAndOnAlongTheViaductItsFeetOnTheRoadAllTheWay() {
        final Course ramp = road.ramp(spec).course();
        final Point foot = ramp.at(0);
        Whole whole = world(new Standing(new Spot(foot.across(), 0, foot.along() - 200), 0));
        boolean on = false;
        for (int tick = 0; tick < 3_600; tick++) {
            whole = ticked(whole, new Wish(1, 0, 0, true, false));
            final Standing now = whole.standings().get(SOMEONE);
            on |= now.on().equals(Optional.of("the ramp road"));
            if (on) {
                assertTrue(now.afoot(), "never off its feet once on the road, at " + now.feet());
                final double climbed = Math.min(1_100, 0.06 * (now.feet().along() - foot.along()));
                assertEquals(climbed + crowned, now.feet().up(), 0.01, "on the road's crown, at " + now.feet());
            }
        }
        final Standing now = whole.standings().get(SOMEONE);
        assertEquals(Optional.of("the viaduct road"), now.on(), "on the viaduct by now: " + now.feet());
        assertEquals(1_100 + crowned, now.feet().up(), 0.01);
    }

    @Test
    void onTheViaductItIsStoppedByTheParapet() {
        Whole whole = world(new Standing(new Spot(0, 1_100 + crowned, 0), 90, nowhere,
                Optional.of("the viaduct road"), 0));
        for (int tick = 0; tick < 480; tick++) {
            whole = ticked(whole, new Wish(1, 0, 0, false, false));
        }
        final Standing now = whole.standings().get(SOMEONE);

        assertEquals(450 - someone.wide() / 2, now.feet().across(), 1, "against the parapet, higher than its hips");
        assertEquals(Optional.of("the viaduct road"), now.on());
        assertEquals(1_105 + 0.025 * someone.wide() / 2, now.feet().up(), 0.05, "low on the road, near its side");
    }

    @Test
    void setDownOverTheSpiralWhereTwoTurnsPassItComesDownOnTheTurnNearestUnderIt() {
        // the spiral is come down from its top: a quarter turn from its foot, another turn passes overhead
        final Course line = road.spiral(spec).line();
        final double quarter = 2 * Math.PI * 1_800 / 4;
        final Point lower = line.at(quarter);
        final Point upper = line.at(quarter + 2 * Math.PI * 1_800);
        assertEquals(0, Math.hypot(lower.across() - upper.across(), lower.along() - upper.along()), 1e-6);
        for (final Point over : List.of(lower, upper)) {
            Whole whole = world(new Standing(new Spot(over.across(), over.up() + 100, over.along()), 0));
            for (int tick = 0; tick < 240; tick++) {
                whole = ticked(whole, new Wish());
            }
            final Standing now = whole.standings().get(SOMEONE);
            assertEquals(Optional.of("the spiral road"), now.on(), "at " + now.feet());
            assertEquals(over.up() + crowned, now.feet().up(), 0.01, "on the turn it was set down over");
        }
    }

    @Test
    void onTheGroundItIsStoppedByAPiersColumn() {
        final Piece column = elevated.pieces().stream().filter(piece -> piece.name()
                .equals("the viaduct pier 1 column 1")).findFirst().orElseThrow();
        final Spot at = column.placed().at();
        Whole whole = world(new Standing(new Spot(at.across(), 0, at.along() - 400), 0));
        for (int tick = 0; tick < 600; tick++) {
            whole = ticked(whole, new Wish(1, 0, 0, false, false));
        }
        final Standing now = whole.standings().get(SOMEONE);

        assertEquals(at.along() - 100 - someone.wide() / 2, now.feet().along(), 1, "against it: " + now.feet());
        assertEquals(Optional.of("the ground"), now.on());
    }
}
