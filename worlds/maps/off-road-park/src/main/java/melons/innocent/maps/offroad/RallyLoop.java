package melons.innocent.maps.offroad;

import com.example.fxsuite.texture.materials.Materials;
import hue.captains.singapura.tao.ontology.Scalar;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.DoubleStream;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.roads.LaidMap;
import melons.innocent.grounds.roads.Surfacing;
import melons.innocent.grounds.roads.finding.RoadGroundworks;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.grounds.works.under.SupportingText;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.sections.making.Corner;
import melons.innocent.road.sections.making.Drawn;
import melons.innocent.road.sections.making.Line;
import melons.innocent.road.sections.making.Profile;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Requirement;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.rally.RallyStage;
import melons.innocent.road.standard.rally.RallyStandard;

/**
 * The park's rally loop, as the road works specify any road: a gravel stage one car wide and all one way, that begins
 * on the level field west of the pieces, goes north, turns west into the hills, winds up and down through them, and
 * comes back from the south to where it began. It is laid through the hills on earth of its own, dug in a little or
 * banked up a little, and crosses no other road.
 *
 * @param land    the land as it lies
 * @param datum   what is added to a height of that to say how high it is over the field, in centimetres
 * @param heights how high it is over the field at places evenly apart along it, the first where it begins and the last
 *                where it ends, in metres
 */
record RallyLoop(Relief land, double datum, List<Double> heights) implements Scalar {

    static final String NAME = "the rally loop";
    /** Where its groundworks are written down, beside this. */
    static final String WORKS = "rally-loop.txt";
    static final RallyStage.Surface SURFACE = RallyStage.Surface.GRAVEL;
    private static final double METRE = 100;
    /** How thick the gravel is that is driven on: what is not set into the earth under it stands out of that. */
    private static final double THICK = 35;
    /** For what speed its bends are eased into, in km/h: less than they are made for, so each comes up suddenly. */
    private static final double EASED = 20;

    RallyLoop {
        heights = List.copyOf(heights);
    }

    /** As it is written, its heights chosen by the land. */
    RallyLoop(final Relief land, final double datum) {
        this(land, datum, DoubleStream.of(
                0.1, 0.1, 0.1, 0.1, 0.1, 0.1, 1.45, 0.46, -0.41, -4.64, -5.51, -4.48, -6.8, -8.78, -7.57, -6.33,
                -1.74, 0.98, 0.36, -3.62, -4.25, -3.34, -5.77, -4.86, -0.59, 4.19, 8.97, 12.48, 12.64, 9.45, 8.27,
                4.26, 3.6, 6.29, 6.94, 10.93, 11.91, 9.54, 6.82, 7.44, 4.72, 1.74, 2.1, 1.08, -2.18, -5.84, -9.75,
                -10.32, -7.54, -8.11, -5.56, -2.3, 1.49, 1.92, -0.99, -2.86, -1.37, -0.33, 0.89, 5.46, 6.71, 4.62,
                1.78, 0.69, 0.1, 0.1, 0.1, 0.1).boxed().toList());
    }

    /** The corners of its middle line, in metres on the park, the way it is driven: it begins half way to the first. */
    private List<Corner> corners() {
        final double[][] corners = {{-262, 120}, {-455, 399}, {-810, 379}, {-825, 215}, {-635, 216}, {-576, 144},
                {-423, 95}, {-478, -8}, {-431, -114}, {-346, -82}, {-336, -370}, {-262, -451}, {-121, -438},
                {-65, -391}, {-83, -318}, {-210, -354}, {-262, -226}};
        final List<Corner> all = new ArrayList<>();
        for (final double[] corner : corners) {
            all.add(new Corner(corner[0] * METRE, corner[1] * METRE));
        }
        return all;
    }

    private Lanes across() {
        final RallyStandard standard = new RallyStandard();
        return new Lanes(1, standard.way(), standard.shoulder());
    }

    private Rules rules() {
        return new RallyStandard().rules(new RallyStage(SURFACE));
    }

    /** Where it begins and ends: half way from its last corner to its first, on its left edge. */
    private End end(final List<Corner> edge) {
        final Corner last = edge.getLast();
        final Corner first = edge.getFirst();
        return new End(new Pose((last.x() + first.x()) / 2, (last.z() + first.z()) / 2, heights.getFirst() * METRE, last
                .heading(first)), new Grade(0), new Crossfall(0), new Curvature(0), across());
    }

    /** All of it, told along its left edge. */
    Trace trace() {
        final Rules rules = rules();
        final List<Corner> edge = new Line(corners(), true).beside(-across().width() / 2).places();
        final End end = end(edge);
        final double speed = rules.motion().speed();
        return new Drawn(NAME, end, end, edge, 0, 0, 0, EASED, 0, rules.falls().banking()).trace(road -> new Profile(
                speed, rules.falls().steepest()).through(met(road.length())));
    }

    private List<Profile.Met> met(final double length) {
        final List<Profile.Met> met = new ArrayList<>();
        for (int k = 0; k < heights.size(); k++) {
            met.add(new Profile.Met(length * k / (heights.size() - 1), heights.get(k) * METRE));
        }
        return met;
    }

    /** It as a map of roads: the one. */
    RoadMap map() {
        final PlainSection whole = trace().whole();
        return new RoadMap(List.of(new Road(NAME, new RallyStage(SURFACE))), List.of(), List.of(new Owned(whole,
                new Owned.Owner.OfRoad(NAME))));
    }

    private Map<Requirement, Surfacing> surfaced() {
        return Map.of(new RallyStage(SURFACE), new Surfacing(new Materials.Gravel(), new Materials.Gravel(), THICK));
    }

    /** What is to be under it, found on the land as it lies, to be written down. */
    List<Supporting> found() {
        return new RoadGroundworks(map(), new Dressing(), land, datum, surfaced()).found();
    }

    /** What is under it, as it is written. */
    private List<Supporting> works() {
        try (InputStream in = Optional.ofNullable(RallyLoop.class.getResourceAsStream(WORKS)).orElseThrow(() ->
                new IllegalStateException("nothing is written down: " + WORKS))) {
            return new SupportingText().all(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (final IOException failed) {
            throw new IllegalStateException("it could not be read: " + WORKS, failed);
        }
    }

    /** It on that. */
    LaidMap laid() {
        return new LaidMap(map(), works(), new Dressing(), datum, surfaced());
    }
}
