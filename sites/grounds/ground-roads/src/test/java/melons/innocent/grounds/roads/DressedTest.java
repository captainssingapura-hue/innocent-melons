package melons.innocent.grounds.roads;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;

import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Place;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Underfoot;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.core.Trench;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.Saying;
import melons.innocent.grounds.works.Sited;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.grounds.works.under.Bridge;
import melons.innocent.grounds.works.under.Earthwork;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.grounds.works.under.Sides;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.Run;
import melons.innocent.road.sections.dressing.Chequers;
import melons.innocent.road.sections.dressing.CommonDressing;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.sections.dressing.Edging;
import melons.innocent.road.sections.dressing.Guard;
import melons.innocent.road.sections.dressing.Kerb;
import melons.innocent.road.sections.dressing.Mark;
import melons.innocent.road.sections.dressing.Marks;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Requirement;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.defaults.Common;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A road with a kerb, a rail on posts and lines along its lanes: each where it is said to be, and the pavement between
 * them as it is without. The road has two lanes, bends, climbs and leans, over level ground.
 */
class DressedTest {

    /** Level ground. */
    private record Level() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 0;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    /** The common one, with a kerb, and nothing beyond its right edge. */
    private static final Dressing COMMON = new CommonDressing().dressing().with(new Kerb(15, 10));
    private static final Dressing DRESSED = COMMON.right(new Edging().with(COMMON.right().kerb()));
    /** What is in something is no further out of it than this, where two pieces of that meet too. */
    private static final double SEAM = 0.01;
    private final Relief land = new Relief(new Level(), 400_000, 400_000, 100_000, 1_000);
    private final Lanes lanes = new Lanes(100, List.of(350.0, 350.0), 100);
    private final PlainSection section = new PlainSection("a road", new End(new Pose(0, 0, 150, 20), new Grade(1),
            new Crossfall(1), new Curvature(1.0 / 15_000), lanes), new Run(6_000, new Curvature(1.0 / 15_000),
                    new Grade(1), new Crossfall(4)), lanes);

    private Stretch laid(final Dressing dressing, final double from, final double to) {
        final Sides sides = new Sides(List.of(new Sides.At(0, new Sides.Side(1, 4), new Sides.Side(0.667, 6))));
        final List<Part> part = List.of(new Part("a road", from, to));
        final Earthwork bank = new Earthwork("a bank", part, Optional.empty(), sides, sides, 4);
        return new LaidRoad(bank, List.of(new LaidRoad.Of(section, dressing)), 0).on(land);
    }

    private InScene scene(final Stretch road) {
        return new InScene(new Composed(new Sited(land, List.of(), List.of()), List.of(road)).scene(), false);
    }

    /** The pavement's top, told where it is. */
    private Strip top() {
        final List<List<Pose>> sides = new PlainWorks(section).sides(400, 0, 6_000);
        return new Strip(sides.get(0).stream().map(at -> new Spot(at.x(), at.up(), at.z())).toList(), sides.get(1)
                .stream().map(at -> new Spot(at.x(), at.up(), at.z())).toList());
    }

    @Test
    void oneSurfacedWithGravelIsOfGravelAllOverAndStandsAsFarOutOfItsVergeAsItIsSaid() {
        final Sides sides = new Sides(List.of(new Sides.At(0, new Sides.Side(1, 4), new Sides.Side(0.667, 6))));
        final Stretch road = new LaidRoad(new Earthwork("a bank", List.of(new Part("a road", 0, 60)), Optional.empty(),
                sides, sides, 4), List.of(new LaidRoad.Of(section, new Dressing(), new Surfacing(new Materials.Gravel(),
                        new Materials.Gravel(), 35))), 0).on(land);
        assertTrue(road.laid().getFirst().body().faces().sheets().stream().allMatch(sheet -> sheet.cover().material()
                .equals(new Materials.Gravel())));
        final Underneath under = new Underneath(scene(road), -1e6);
        final Strip top = top();
        for (int k = 1; k + 1 < top.left().size(); k++) {
            final Spot on = top.leftward(-200, -199).left().get(k);
            assertEquals(on.up(), under.under(on.across(), on.along()), 0.01);
            final Spot verge = top.rightward(15, 16).right().get(k);
            assertEquals(verge.up() - 5, under.under(verge.across(), verge.along()), 0.01);
        }
        assertThrows(IllegalArgumentException.class, () -> new Surfacing(new Materials.Gravel(), new Materials.Gravel(),
                30));
    }

    @Test
    void itsPavementIsAsItIsWithoutAndItsKerbsAndItsRailAreWhereTheyAreSaid() {
        final Underneath bare = new Underneath(scene(laid(new Dressing(), 0, 60)), -1e6);
        final Underneath dressed = new Underneath(scene(laid(DRESSED, 0, 60)), -1e6);
        final Strip top = top();
        for (int k = 1; k + 1 < top.left().size(); k++) {
            for (final double in : new double[] {5, 200, 450, 895}) {
                final Spot on = top.leftward(-in, -in + 1).left().get(k);
                assertEquals(on.up(), bare.under(on.across(), on.along()), 0.01);
                assertEquals(on.up(), dressed.under(on.across(), on.along()), 0.01);
            }
            for (final Spot kerb : List.of(top.leftward(7, 8).left().get(k), top.rightward(7, 8).left().get(k))) {
                assertEquals(kerb.up() + 10, dressed.under(kerb.across(), kerb.along()), 0.01, "its kerb");
            }
            // the rail is fifteen centimetres further out for the kerb; there is none on the right
            final Spot rail = top.leftward(20, 21).right().get(k);
            assertEquals(rail.up() + 75, dressed.under(rail.across(), rail.along()), 3, "its rail, or a post");
            final Spot verge = top.rightward(30, 31).right().get(k);
            assertEquals(verge.up() - 20, dressed.under(verge.across(), verge.along()), 0.01, "its groundwork's verge");
        }
    }

    @Test
    void theRailBarsWhoeverWouldGoThroughItAndTheLinesNobody() {
        final InScene scene = scene(laid(DRESSED, 0, 60));
        final Strip top = top();
        final Spot rail = top.leftward(20, 21).right().get(7);
        assertFalse(scene.barring(scene.figure(rail.plus(new Spot(0, 5, 0)))).isEmpty());
        for (final double in : new double[] {107, 450, 792}) {
            final Spot line = top.leftward(-in, -in + 1).left().get(7);
            assertTrue(scene.barring(scene.figure(line.plus(new Spot(0, 12, 0)))).isEmpty(), "on a line");
        }
    }

    @Test
    void itSaysItIsOfWhatIsSeenOnItAndBesideItEverywhere() {
        final Composed composed = new Composed(new Sited(land, List.of(), List.of()), List.of(laid(DRESSED, 0, 60)));
        final Underfoot on = new Underfoot(composed.scene());
        final Strip top = top();
        for (int k = 1; k + 1 < top.left().size(); k++) {
            assertEquals(Optional.of(new Materials.RoadPaint()), of(on, top.leftward(-107, -106).left().get(k)));
            assertEquals(Optional.of(new Materials.Asphalt()), of(on, top.leftward(-250, -249).left().get(k)));
            assertEquals(Optional.of(new Materials.Concrete()), of(on, top.leftward(7, 8).left().get(k)), "a kerb");
            assertEquals(Optional.of(new Materials.Gravel()), of(on, top.rightward(30, 31).right().get(k)), "its bank");
        }
        final Saying saying = new Saying(composed);
        assertEquals(List.of(), saying.nothing());
        assertEquals(List.of(), saying.otherwise(200));
    }

    private Optional<Node> of(final Underfoot on, final Spot spot) {
        return on.at(spot).orElseThrow().of();
    }

    /** The lines of a part, each flat piece in the land's frame. */
    private List<Flat> lines(final Stretch road) {
        final Stretch.Body body = road.laid().getFirst().body();
        return pieces(body, body.faces().sheets().getLast());
    }

    private List<Flat> pieces(final Stretch.Body body, final Sheet sheet) {
        final List<Flat> pieces = new ArrayList<>();
        for (final Patch patch : sheet.patches()) {
            pieces.add(new Flat(patch.corners().stream().map(corner -> corner.plus(body.at())).distinct().toList()));
        }
        return pieces;
    }

    private double area(final List<Flat> flats) {
        double area = 0;
        for (final Flat flat : flats) {
            final List<Spot> corners = flat.corners();
            for (int k = 1; k + 1 < corners.size(); k++) {
                final Spot one = corners.get(k).minus(corners.getFirst());
                final Spot other = corners.get(k + 1).minus(corners.getFirst());
                area += (one.across() * other.along() - other.across() * one.along()) / 2;
            }
        }
        return area;
    }

    @Test
    void itsLinesLieOnThePavementAllAlongAndBetweenItsLanesInStrokes() {
        final Stretch.Body body = laid(DRESSED, 0, 60).laid().getFirst().body();
        final Trench pavement = new Trench(pieces(body, body.faces().sheets().getFirst()));
        final List<Flat> lines = lines(laid(DRESSED, 0, 60));
        for (final Flat line : lines) {
            for (final Spot corner : line.corners()) {
                assertEquals(pavement.high(corner.across(), corner.along()) + 1, corner.up(), 1e-3, "a hair over");
            }
        }
        // two of 15 cm all along and one of 10, three metres of every nine; a little longer on the outside of the bend
        assertEquals(2 * 15 * 6_000 + 10 * 2_100, area(lines), 0.04 * 200_000);
        // in two parts it has the very strokes it has in one
        final double apart = area(lines(laid(DRESSED, 0, 31))) + area(lines(laid(DRESSED, 31, 60)));
        assertEquals(area(lines), apart, 40);
    }

    @Test
    void whateverIsSaidOtherwiseIsOtherwiseAndTheRestIsAsTheBaseHasIt() {
        // a solid yellow line between the lanes, twice as wide as it was; and a lower rail with posts nearer together
        final Dressing other = COMMON.with(COMMON.marks().between(new Mark(20, Mark.Paint.YELLOW))).left(COMMON.left()
                .with(new Common<>(new Guard.Rail(60, 25, 200), new Guard.Nothing(), new Guard.Nothing(),
                        new Guard.Nothing())));
        assertEquals(COMMON.right(), other.right());
        assertEquals(COMMON.marks().left(), other.marks().left());
        final Stretch.Body was = laid(COMMON, 0, 60).laid().getFirst().body();
        final Stretch.Body is = laid(other, 0, 60).laid().getFirst().body();
        assertEquals(was.faces().sheets().size() + 1, is.faces().sheets().size(), "one more colour of line");
        final Underneath below = new Underneath(scene(laid(other, 0, 60)), -1e6);
        final Spot rail = top().leftward(20, 21).right().get(7);
        assertEquals(rail.up() + 60, below.under(rail.across(), rail.along()), 3, "as high as it is said to be");
    }

    @Test
    void chequersAcrossItAreEveryOtherSquareAndNoLineGoesOverThem() {
        final Dressing across = DRESSED.with(DRESSED.marks().across(new Chequers(2_000, 50, 4)));
        final int many = (int) Math.round(lanes.width() / 50);
        // the whole of it, and in two parts that meet among them
        for (final List<Flat> painted : List.of(lines(laid(across, 0, 60)), Stream.concat(lines(laid(across, 0, 21))
                .stream(), lines(laid(across, 21, 60)).stream()).toList())) {
            for (int row = 0; row < 4; row++) {
                for (int one = 0; one < many; one++) {
                    for (final double in : new double[] {0.2, 0.5, 0.8}) {
                        final double s = 2_000 + (row + in) * 50;
                        final Spot at = across((one + in) / many, s);
                        assertEquals((row + one) % 2 == 0, painted(painted, at), row + ", " + one + ", " + in);
                    }
                }
            }
            // its line along the edge up to them and on after them
            assertTrue(painted(painted, across(107 / lanes.width(), 1_990)));
            assertTrue(painted(painted, across(107 / lanes.width(), 2_210)));
        }
    }

    /** The spot such a share of the way across it, so far along the section, of its six thousand. */
    private Spot across(final double share, final double s) {
        final double along = s * top().along().getLast() / 6_000;
        final Spot left = top().leftAt(along);
        return left.plus(top().rightAt(along).minus(left).times(share));
    }

    /** Whether any of {@code flats} is over or under {@code at}. */
    private boolean painted(final List<Flat> flats, final Spot at) {
        // but for slivers, that are beside nothing and over nothing
        return flats.stream().filter(flat -> Math.abs(area(List.of(flat))) > 1).anyMatch(flat -> {
            final List<Spot> corners = flat.corners();
            boolean left = true;
            boolean right = true;
            for (int k = 0; k < corners.size(); k++) {
                final Spot way = corners.get((k + 1) % corners.size()).minus(corners.get(k));
                final Spot to = at.minus(corners.get(k));
                final double side = way.across() * to.along() - way.along() * to.across();
                left &= side >= -SEAM;
                right &= side <= SEAM;
            }
            return left || right;
        });
    }

    @Test
    void whatIsSaidNearestIsTaken() {
        final Dressing class1 = COMMON;
        final Dressing roads = new Dressing();
        final Dressing sections = COMMON.with(new Marks());
        final Owned.Owner road = new Owned.Owner.OfRoad("a road there is");
        final Owned silent = new Owned(section, road);
        final Owned saying = new Owned(section, road, new Given.Derived<>(), new Given.Stated<>(sections));
        final Requirement asked = new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_60);
        final RoadMap quiet = new RoadMap(List.of(new Road("a road there is", asked)), List.of(), List.of(silent));
        final RoadMap told = new RoadMap(List.of(new Road("a road there is", asked, new Given.Stated<>(roads))), List
                .of(), List.of(silent));
        assertEquals(class1, quiet.dressed(silent).or(class1), "neither says: its class's");
        assertEquals(roads, told.dressed(silent).or(class1), "the road's");
        assertEquals(sections, told.dressed(saying).or(class1), "the section's own");
    }

    @Test
    void onABridgeItHasTheBarrierItSaysForOne() {
        final Bridge bridge = new Bridge("a bridge", List.of(new Part("a road", 0, 60)), 0.3, new Bridge.Girder(3, 1),
                List.of(new Bridge.Pier(30, 3, 1.5, 6)), new Sides.Side(1, 4));
        final Stretch road = new LaidRoad(bridge, List.of(new LaidRoad.Of(section, COMMON)), 0).on(land);
        final InScene scene = scene(road);
        final Underneath below = new Underneath(scene, -1e6);
        final Strip top = top();
        for (final int k : new int[] {3, 7, 12}) {
            // fifteen centimetres further out for the kerb: its top, and its foot that is wider than that
            final Spot barrier = top.rightward(40, 41).left().get(k);
            assertEquals(barrier.up() + 90, below.under(barrier.across(), barrier.along()), 0.01, "concrete");
            final Spot foot = top.rightward(17, 18).left().get(k);
            assertEquals(foot.up() + 8.1, below.under(foot.across(), foot.along()), 0.01, "its foot");
            final Spot on = top.leftward(-450, -449).left().get(k);
            assertEquals(on.up(), below.under(on.across(), on.along()), 0.01, "the pavement as ever");
            assertEquals(0, below.under(on.across(), on.along(), 60), 0.01, "and the ground under its deck");
        }
        final Spot barrier = top.rightward(30, 31).left().get(7);
        assertFalse(scene.barring(scene.figure(barrier.plus(new Spot(0, 12, 0)))).isEmpty());
    }

    @Test
    void aBarrierSaysItIsConcreteWhereverItIsMet() {
        final Bridge bridge = new Bridge("a bridge", List.of(new Part("a road", 0, 60)), 0.3, new Bridge.Girder(3, 1),
                List.of(new Bridge.Pier(30, 3, 1.5, 6)), new Sides.Side(1, 4));
        final Stretch road = new LaidRoad(bridge, List.of(new LaidRoad.Of(section, COMMON)), 0).on(land);
        final Scene scene = new Composed(new Sited(land, List.of(), List.of()), List.of(road)).scene();
        final Underneath below = new Underneath(new InScene(scene, false), -1e6);
        final Underfoot on = new Underfoot(scene);
        for (int out = 17; out < 50; out++) {
            final Spot at = top().rightward(out, out + 1).left().get(7);
            final Spot met = new Spot(at.across(), below.under(at.across(), at.along()), at.along());
            assertEquals(Optional.of(new Materials.Concrete()), of(on, met), out + " cm out");
        }
    }

    /** The solids of {@code scene} that a box a metre wide about {@code spot} is in, but for those of {@code but}. */
    private List<Path> within(final Scene scene, final Spot spot, final Set<String> but) {
        final Bounds box = new Bounds(spot.plus(new Spot(-50, 10, -50)), spot.plus(new Spot(50, 60, 50)));
        return scene.solids(new Place(box), 0).stream().filter(path -> !but.contains(path.thing())).filter(
                path -> scene.standing(path).meets(box)).toList();
    }

    @Test
    void whatIsBorneByARoadStillRunsIntoItsRail() {
        final Composed composed = new Composed(new Sited(land, List.of(), List.of()), List.of(laid(DRESSED, 0, 60)));
        final Strip top = top();
        final Spot rail = top.leftward(20, 21).right().get(7);
        final Spot lane = top.leftward(-450, -449).left().get(7);
        assertFalse(within(composed.scene(), rail, composed.bears()).isEmpty());
        assertEquals(List.of(), within(composed.scene(), lane, composed.bears()));
    }

    /** How far it is from {@code spot} to the nearest of what stands along the road; less than nothing, in it. */
    private double off(final Stretch road, final Spot spot) {
        final Stretch.Body body = road.laid().getFirst().body();
        return body.solid().barring().stream().mapToDouble(one -> one.umbrella().form().orElseThrow().off(one.stands()
                .inward(spot.minus(body.at()))).far()).min().orElseThrow();
    }

    @Test
    void aFencedWallStandsSquareToTheRoadWhereThatLeansAndItsFenceUprightOnIt() {
        final Guard fenced = new Guard.Fenced(100, 30, 300, 500);
        final Stretch road = laid(new Dressing().right(new Edging().with(new Common<>(fenced, fenced, fenced,
                fenced))), 0, 60);
        final Strip top = top();
        for (int k = 1; k + 1 < top.left().size(); k++) {
            final Spot edge = top.right().get(k);
            final Spot out = edge.minus(top.left().get(k)).unit();
            final double level = Math.hypot(out.across(), out.along());
            final Spot square = new Spot(-out.across() * out.up() / level, level, -out.along() * out.up() / level);
            for (final double high : new double[] {5, 50, 95}) {
                // twenty from its face all the way up, whichever way is up there
                assertEquals(20, off(road, edge.plus(square.times(high)).minus(out.times(20))), 0.5, k + ", " + high);
                assertTrue(off(road, edge.plus(square.times(high)).plus(out.times(15))) < SEAM, "in the wall");
            }
            final Spot head = edge.plus(square.times(100)).plus(out.times(5));
            for (final double high : new double[] {20, 150, 280}) {
                assertTrue(off(road, head.plus(new Spot(0, high, 0))) < SEAM, "in its fence, between the wires or not");
            }
            assertTrue(off(road, head.plus(new Spot(0, 320, 0))) > 0, "over it");
        }
    }

    @Test
    void whatCannotBeIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Guard.Fenced(100, 30, 0, 500));
        assertThrows(IllegalArgumentException.class, () -> new Kerb(0, 10));
        assertThrows(IllegalArgumentException.class, () -> new Mark(10, 300, 0, Mark.Paint.WHITE));
        assertThrows(IllegalArgumentException.class, () -> new Chequers(100, 50, 0));
    }
}
