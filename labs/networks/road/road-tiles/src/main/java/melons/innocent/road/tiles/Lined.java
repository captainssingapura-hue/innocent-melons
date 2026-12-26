package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Lining;

import java.util.Map;

/**
 * The lining of a length of tunnel wall, a little off it and over the barrier at its foot: each course on the sheet of
 * its own, no higher than the wall is. Each point says where on its course it is, how far along the road and how far
 * up, so that the panels go on from length to length and from tile to tile.
 *
 * @param barrier the barrier the wall is behind
 * @param lining  what it is lined with
 */
record Lined(Barrier barrier, Lining lining) implements Scalar {

    /** How far off the wall the panels' faces are. */
    private static final double OFF = 6;
    /** How far each length goes on past its ends, over the next: at a fork there is a hair between two. */
    private static final double LAP = 2;

    void on(final Map<Lining.Course, Sheet> sheets, final Key tile) {
        double low = lining.from();
        for (final Lining.Course course : lining.courses()) {
            final double high = low + course.high();
            course(new Drawing(sheets.get(course), tile), course, low, high);
            low = high;
        }
    }

    private void course(final Drawing drawing, final Lining.Course course, final double low, final double high) {
        final Row one = barrier.one();
        final Row other = barrier.other();
        final double highOne = Math.min(one.up() + high, barrier.wall(one));
        final double highOther = Math.min(other.up() + high, barrier.wall(other));
        if (highOne <= one.up() + low || highOther <= other.up() + low) {
            return;
        }
        // told from the joint before it: so far along a road, a card cannot tell one centimetre from the next
        final double joint = Math.floor(one.s() / course.length()) * course.length();
        final double a = barrier.across(one, Barrier.WIDE - OFF);
        final double b = barrier.across(other, Barrier.WIDE - OFF);
        final double from = one.s() - joint - LAP;
        final double to = other.s() - joint + LAP;
        drawing.sheet().laid(new Sheet.Point[] {drawing.at(one, a, -LAP, one.up() + low), drawing.at(other, b, LAP,
                other.up() + low), drawing.at(other, b, LAP, highOther), drawing.at(one, a, -LAP, highOne)},
                drawing.way(one, barrier.right() ? -1 : 1, 0, 0), new Sheet.Point[] {
                    new Sheet.Point(from, 0, 0), new Sheet.Point(to, 0, 0),
                    new Sheet.Point(to, highOther - other.up() - low, 0),
                    new Sheet.Point(from, highOne - one.up() - low, 0)});
    }
}
