package melons.innocent.maps.offroad;

import com.example.fxsuite.texture.materials.Materials;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.roads.Surfacing;
import melons.innocent.grounds.works.Course;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Line;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.sections.Step;
import melons.innocent.road.sections.dressing.Chequers;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.sections.dressing.Edging;
import melons.innocent.road.sections.dressing.Guard;
import melons.innocent.road.sections.dressing.Mark;
import melons.innocent.road.sections.dressing.Marks;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.defaults.Common;
import melons.innocent.road.standard.race.RaceStandard;
import melons.innocent.road.standard.race.RaceTrack;
import melons.innocent.towers.core.Glue;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * The park's oval, round everything else in it: two straights, and between them two bends, each half a turn to the
 * left and banked as steeply as a roof. The whole of it is one section, told along its inner edge, which is level all
 * the way: each bend and its banking come on evenly from a straight, stay as they are, and go off again. It begins in
 * the middle of the southern straight, and goes east.
 *
 * @param land  the land as it lies
 * @param datum what is added to a height of that to say how high it is over the field, in centimetres
 */
record Oval(Relief land, double datum) implements Scalar {

    static final String NAME = "the oval";
    /** Where its groundworks are written down, beside this. */
    static final String WORKS = "oval.txt";
    private static final double METRE = 100;
    private static final double PERCENT = 100;

    // in metres, along its inner edge
    /** Where it begins. */
    static final double ACROSS = -210;
    static final double ALONG = -520;
    /** How long a straight is, how far a bend takes to come on or to go off, and its radius in between. */
    static final double STRAIGHT = 720;
    static final double EASED = 150;
    static final double RADIUS = 500;
    /** How steep a bend is across, in degrees. */
    static final double BANKED = 24;
    /** How high over the level land its inner edge is, and its top over the earth beside it: a car hardly feels it. */
    private static final double OVER = 0.02;

    /**
     * How high the wall along its outer edge is, and how thick; how high the fence on that, on what
     * posts.
     */
    private static final double WALL = 1.1;
    private static final double THICK = 0.3;
    private static final double FENCE = 4;
    private static final double POSTS = 5;

    /**
     * How far along it the line is that a race begins and ends at, how large the squares of that, and in how many
     * rows.
     */
    static final double LINE = 20;
    private static final double SQUARE = 0.75;
    private static final int ROWS = 4;
    /** How many gates there are to be gone through on a lap, the line among them. */
    private static final int GATES = 4;
    /**
     * Its lines, in centimetres: along its edges, and between its ways, and how long a stroke of those and a gap
     * is.
     */
    private static final double EDGE = 20;
    private static final double BETWEEN = 12;
    private static final double STROKE = 300;
    private static final double GAP = 900;

    private Lanes across() {
        final RaceStandard standard = new RaceStandard();
        return new Lanes(standard.ways(), standard.way(), standard.shoulder());
    }

    private RaceTrack asked() {
        return new RaceTrack(RaceTrack.Shape.OVAL);
    }

    private Rules rules() {
        return new RaceStandard().rules(asked());
    }

    /** All of it. */
    PlainSection section() {
        // it goes round to the left, and so bends and falls to the right less than nothing
        final double bend = -1 / (RADIUS * METRE);
        final double banked = -PERCENT * StrictMath.tan(StrictMath.toRadians(BANKED));
        final double straight = -rules().falls().camber();
        final double eased = EASED * METRE;
        // half a turn, of which it goes through half as much as it would where it comes on and where it goes off
        final double round = StrictMath.PI * RADIUS * METRE - eased;
        final double half = STRAIGHT * METRE / 2;
        final List<Step> bends = new ArrayList<>(List.of(new Step(half, 0)));
        final List<Step> falls = new ArrayList<>(List.of(new Step(half, straight)));
        for (final double after : new double[] {2 * half, half}) {
            bends.addAll(List.of(new Step(eased, bend), new Step(round, bend), new Step(eased, 0), new Step(after, 0)));
            falls.addAll(List.of(new Step(eased, banked), new Step(round, banked), new Step(eased, straight),
                    new Step(after, straight)));
        }
        final Lanes lanes = across();
        final End from = new End(new Pose(ACROSS * METRE, ALONG * METRE, OVER * METRE, 90), new Grade(0), new Crossfall(
                straight), new Curvature(0), lanes);
        return new PlainSection(NAME, from, new Line(bends, List.of(), falls), lanes);
    }

    /** Yellow along its inner edge, white along its outer one, strokes between its ways, and its line in chequers. */
    private Marks marks() {
        return new Marks(Optional.of(new Mark(EDGE, Mark.Paint.YELLOW)), Optional.of(new Mark(BETWEEN, STROKE, GAP,
                Mark.Paint.WHITE)), Optional.of(new Mark(EDGE, Mark.Paint.WHITE))).across(new Chequers(LINE * METRE,
                        SQUARE * METRE, ROWS));
    }

    /**
     * It as a course: its line, and three gates more as far from each other all the way round, each from beyond the
     * level tarmac within it to beyond its wall.
     */
    Course course() {
        final PlainWorks works = new PlainWorks(section());
        return new Course(NAME, IntStream.range(0, GATES).mapToObj(one -> {
            final double at = LINE * METRE + one * works.length() / GATES;
            final List<List<Pose>> lines = works.lines(METRE, at, at + METRE);
            final Spot inner = spot(lines.getFirst().getFirst());
            final Spot outer = spot(lines.getLast().getFirst());
            final Spot out = outer.minus(inner).unit().times(METRE);
            return new Course.Gate(inner.minus(out.times(Levelled.APRON)), outer.plus(out));
        }).toList());
    }

    private Spot spot(final Pose at) {
        return new Spot(at.x(), at.up() - datum, at.z());
    }

    /** A wall with a fence on it all along its outer edge, and nothing else: along its inner one it is driven onto. */
    private Dressing dressed() {
        final Guard fenced = new Guard.Fenced(WALL * METRE, THICK * METRE, FENCE * METRE,
                POSTS * METRE);
        return new Dressing().with(marks()).right(new Edging().with(new Common<>(fenced, fenced, fenced, fenced)));
    }

    /** It on the land. */
    Track track() {
        return new Track(section(), asked(), rules(), dressed(), new Surfacing(new Materials.Asphalt(), new
                Materials.Asphalt(), new Glue().thick() + OVER * METRE), land, datum, WORKS);
    }
}
