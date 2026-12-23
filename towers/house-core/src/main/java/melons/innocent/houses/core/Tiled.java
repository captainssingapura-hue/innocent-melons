package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;

/**
 * How a roof is tiled, said by figures and never by a list: on each slope so many columns of pans, hollow side up, and
 * over the joint between every two, and at each end, a column of covers, hollow side down, one more than the pans; and
 * along the ridge a single row of covers. Every tile is worked out from its column and its course.
 *
 * @param arc     the one tile's shape
 * @param clay    its colour
 * @param slopes  what the two slopes' tiles are laid on, the front's first
 * @param ridge   what the ridge's are laid on: the level of their lowest edges
 * @param pans    how many columns of pans there are on a slope
 * @param apart   how far apart their middle lines are
 * @param up      how they are coursed up a slope
 * @param along   how they are coursed along the ridge
 * @param covers  how high the middle of a cover's arc is, over a slope's bed
 * @param caps    how high it is of a cover along the ridge
 */
public record Tiled(Arc arc, Clay clay, List<Bed> slopes, Bed ridge, int pans, double apart, Courses up, Courses along,
                    double covers, double caps) implements Scalar {

    public Tiled {
        slopes = List.copyOf(slopes);
    }

    /** How many tiles one slope has. */
    public int slope() {
        return up.count() * (2 * pans + 1);
    }

    /** How many tiles there are in all. */
    public int count() {
        return slopes.size() * slope() + along.count();
    }

    /** The pan of the slope {@code on}, in the column {@code column} and the course {@code course}. */
    public LaidTile pan(final int on, final int column, final int course) {
        return new LaidTile(arc, slopes.get(on), on, true, column, course, (column - (pans - 1) / 2.0) * apart,
                low(up, course), arc.outer(), up.tilt());
    }

    /** The cover of the slope {@code on} over the joint before the column of pans {@code column}, or after the last. */
    public LaidTile cover(final int on, final int column, final int course) {
        return new LaidTile(arc, slopes.get(on), on, false, column, course, (column - pans / 2.0) * apart,
                low(up, course), covers, up.tilt());
    }

    /** The cover {@code course} along the ridge. */
    public LaidTile cap(final int course) {
        return new LaidTile(arc, ridge, slopes.size(), false, 0, course, 0, low(along, course), caps, along.tilt());
    }

    private double low(final Courses courses, final int course) {
        return courses.first() + course * courses.exposed();
    }

    /** Every tile, the pans and the covers of each slope and then the ridge's. */
    public List<LaidTile> laid() {
        final List<LaidTile> all = new ArrayList<>(count());
        for (int on = 0; on < slopes.size(); on++) {
            for (int course = 0; course < up.count(); course++) {
                for (int column = 0; column < pans; column++) {
                    all.add(pan(on, column, course));
                }
                for (int column = 0; column <= pans; column++) {
                    all.add(cover(on, column, course));
                }
            }
        }
        for (int course = 0; course < along.count(); course++) {
            all.add(cap(course));
        }
        return all;
    }
}
