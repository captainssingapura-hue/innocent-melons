package melons.innocent.road.runs;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;
import java.util.Optional;

/**
 * An area of a ski area marked on the Earth: a platform lifts arrive on, a base, a beginners' field. Its outline goes
 * round it, each corner so far north and east, in degrees; where it is the ground of one of the design's joints, it
 * says which.
 *
 * @param name    what it is called, its own in its area
 * @param joint   the joint of the design it is the ground of, if any
 * @param outline its corners, going round
 */
public record Area(String name, Optional<String> joint, List<Corner> outline) implements Scalar {

    /** A corner: so far north and east, in degrees. */
    public record Corner(double north, double east) implements Scalar {
    }

    public Area {
        outline = List.copyOf(outline);
        if (name == null || name.isBlank() || joint == null || outline.size() < 3) {
            throw new IllegalArgumentException("an area has a name and three corners at least: " + name);
        }
    }

    /** Whether the spot so far north and east is within it. */
    public boolean holds(final double north, final double east) {
        boolean within = false;
        for (int at = 0, before = outline.size() - 1; at < outline.size(); before = at++) {
            final Corner one = outline.get(at);
            final Corner other = outline.get(before);
            if (one.north() > north != other.north() > north && east < (other.east() - one.east()) * (north
                    - one.north()) / (other.north() - one.north()) + one.east()) {
                within = !within;
            }
        }
        return within;
    }

    /** How much ground it takes up, in square metres, where a degree north and east are so many metres. */
    public double squareMetres(final double northward, final double eastward) {
        double twice = 0;
        for (int at = 0; at < outline.size(); at++) {
            final Corner here = outline.get(at);
            final Corner next = outline.get((at + 1) % outline.size());
            twice += here.east() * eastward * next.north() * northward - next.east() * eastward * here.north()
                    * northward;
        }
        return Math.abs(twice) / 2;
    }

    /** The middle of the box round it. */
    public Corner middle() {
        return new Corner((outline.stream().mapToDouble(Corner::north).min().orElse(0) + outline.stream()
                .mapToDouble(Corner::north).max().orElse(0)) / 2, (outline.stream().mapToDouble(Corner::east).min()
                .orElse(0) + outline.stream().mapToDouble(Corner::east).max().orElse(0)) / 2);
    }
}
