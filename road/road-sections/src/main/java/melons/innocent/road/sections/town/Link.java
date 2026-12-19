package melons.innocent.road.sections.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.making.Corner;
import melons.innocent.road.sections.making.Line;
import melons.innocent.road.standard.common.CommonRoad;

import java.util.ArrayList;
import java.util.List;

/**
 * Where a road of two ways goes from one place to another, or back to the same: straight from corner to corner, and
 * round each in a curve.
 *
 * @param name    what it is called between the two, its own
 * @param road    the road it is of, by name
 * @param asked   what class of road that is
 * @param lanes   how many lanes each way has
 * @param median  how far apart the two are, in centimetres
 * @param from    the place it is drawn from, by name
 * @param to      and to
 * @param corners the corners on its way, in centimetres
 * @param radius  how far round its middle goes at each
 */
record Link(String name, String road, CommonRoad asked, int lanes, double median, String from, String to,
            List<Corner> corners, double radius) implements Scalar {

    private static final double METRE = 100;
    private static final double LANE = 350;
    private static final double SHOULDER = 50;

    Link {
        corners = List.copyOf(corners);
    }

    /** A road by itself, straight from the one to the other. */
    Link(final String name, final CommonRoad asked, final int lanes, final double median, final String from,
         final String to) {
        this(name, name, asked, lanes, median, from, to, List.of(), 0);
    }

    /** The same by way of corners, {@code at} across the map and along it in turn, all in metres. */
    Link by(final double round, final double... at) {
        final List<Corner> by = new ArrayList<>();
        for (int k = 0; k < at.length; k += 2) {
            by.add(new Corner(at[k] * METRE, at[k + 1] * METRE));
        }
        return new Link(name, road, asked, lanes, median, from, to, by, round * METRE);
    }

    /** The same, a part of {@code road}. */
    Link of(final String road) {
        return new Link(name, road, asked, lanes, median, from, to, corners, radius);
    }

    Lanes across() {
        return new Lanes(lanes, LANE, SHOULDER);
    }

    /** What each of its ways is called: the one it is drawn along, and the one back. */
    String way(final boolean back) {
        return name + (back ? " 2" : " 1");
    }

    /** What it is called at the junction it is drawn from, or to: its own there, where it comes back to the same. */
    String arm(final boolean first) {
        return from.equals(to) ? name + (first ? ", its one end" : ", its other end") : name;
    }

    /** Its middle, between {@code start} and {@code finish}. */
    Line line(final Corner start, final Corner finish) {
        final List<Corner> places = new ArrayList<>(List.of(start));
        places.addAll(corners);
        places.add(finish);
        return new Line(places, false);
    }
}
