package melons.innocent.maps.pragser;

import com.example.fxsuite.texture.materials.Materials;
import hue.captains.singapura.tao.ontology.Scalar;
import java.util.List;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.roads.LaidMap;
import melons.innocent.grounds.roads.LoneRoad;
import melons.innocent.grounds.roads.Surfacing;
import melons.innocent.grounds.roads.finding.Moved;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.sections.making.Corner;
import melons.innocent.road.sections.making.Drawn;
import melons.innocent.road.sections.making.Line;
import melons.innocent.road.sections.making.Profile;
import melons.innocent.road.sections.making.Rising;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.foot.Footpath;
import melons.innocent.road.standard.foot.FootpathStandard;

/**
 * The path round the lake, as the road works specify any road: of gravel, two metres wide, and all one ring. From the
 * north end by the hotel it goes east round the outflow, south under the cliffs, where it climbs over a spur of them
 * and comes down again by steps, west round the gravel flats at the head of the lake, and back along the west shore.
 *
 * @param corners the corners of its middle line, one after another round the lake, in centimetres on the land
 * @param heights how high over the sea it is at places along its left edge, in centimetres: the first where it begins,
 *                half way between its last corner and its first, and the last where it ends there again, as high
 */
public record LakePath(List<Corner> corners, List<Profile.Met> heights) implements Scalar {

    static final String NAME = "the path round the lake";

    private static final Footpath ASKED = new Footpath(Footpath.Surface.GRAVEL);
    private static final double METRE = 100;
    /** How thick the gravel is that is walked on: what is not set into the earth under it stands out of that. */
    private static final double THICK = 32;
    /** How far out its sides go before they are steeper, in metres. */
    private static final double GENTLE = 2;

    public LakePath {
        corners = List.copyOf(corners);
        heights = List.copyOf(heights);
    }

    /** As it is written. */
    public LakePath() {
        this(new PathText().corners(), new PathText().heights());
    }

    private Rules rules() {
        return new FootpathStandard().rules(ASKED);
    }

    private Lanes across() {
        final FootpathStandard standard = new FootpathStandard();
        return new Lanes(1, standard.way(), standard.shoulder());
    }

    /** All of it, told along its left edge. */
    public Trace trace() {
        return drawn(heights.getFirst().up(), road -> new Profile(rules().motion().speed(), rules().falls().steepest())
                .through(heights));
    }

    /** Where it goes on the map, level all the way: before anything is said of how high it is. */
    Trace level() {
        return drawn(0, road -> List.of());
    }

    private Trace drawn(final double up, final Rising rising) {
        final List<Corner> edge = new Line(corners, true).beside(-across().width() / 2).places();
        final Corner last = edge.getLast();
        final Corner first = edge.getFirst();
        final End end = new End(new Pose((last.x() + first.x()) / 2, (last.z() + first.z()) / 2, up, last.heading(
                first)), new Grade(0), new Crossfall(0), new Curvature(0), across());
        return new Drawn(NAME, end, end, edge, 0, 0, 0, rules().motion().speed(), 0, 0).trace(rising);
    }

    private LoneRoad road(final double datum) {
        return new LoneRoad(trace().whole(), ASKED, new Dressing(), new Surfacing(new Materials.Gravel(),
                new Materials.Gravel(), THICK), datum);
    }

    /** What is to be under it, found on the land as it lies, to be written down. */
    public List<Supporting> found(final Relief land, final double datum) {
        return road(datum).found(land, new Moved(rules().limits().bank().or(0.0) / METRE, GENTLE));
    }

    /** It on what is written down for it; {@code datum} is how high over the sea the land's height of nothing is. */
    public LaidMap laid(final double datum) {
        return road(datum).laid(new PathText().under());
    }
}
