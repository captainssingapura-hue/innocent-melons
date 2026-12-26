package melons.innocent.maps.land;

import java.util.ArrayList;
import java.util.List;

/**
 * A line over a land, gone along from its one end to its other: a ridge, or a road.
 *
 * @param name   what it is called
 * @param points where it goes, from each straight on to the next
 */
public record Course(String name, List<Point> points) {

    /** A place it goes through, in metres east and north of the land's middle. */
    public record Point(double x, double z) {

        double off(final Point other) {
            return Math.hypot(x - other.x, z - other.z);
        }

        Point toward(final Point other, final double share) {
            return new Point(x + share * (other.x - x), z + share * (other.z - z));
        }
    }

    public Course {
        points = List.copyOf(points);
        if (points.size() < 2) {
            throw new IllegalArgumentException(name + " goes from somewhere to somewhere else");
        }
    }

    /** How long it is, as the map has it, in metres. */
    public double length() {
        double length = 0;
        for (int k = 1; k < points.size(); k++) {
            length += points.get(k).off(points.get(k - 1));
        }
        return length;
    }

    /** Places along it {@code apart} metres from one another, going along it, the first its beginning. */
    public List<Point> every(final double apart) {
        final List<Point> all = new ArrayList<>(List.of(points.getFirst()));
        double left = apart;
        for (int k = 1; k < points.size(); k++) {
            final Point from = points.get(k - 1);
            final Point to = points.get(k);
            final double piece = from.off(to);
            double gone = left;
            for (; gone <= piece; gone += apart) {
                all.add(from.toward(to, gone / piece));
            }
            left = gone - piece;
        }
        return all;
    }

    /**
     * It with its corners taken off: each place moved to the middle of those up to {@code round} places before and
     * after, as many of either, so its ends stay where they are.
     */
    public Course eased(final int round) {
        final List<Point> eased = new ArrayList<>();
        for (int k = 0; k < points.size(); k++) {
            final int reach = Math.min(round, Math.min(k, points.size() - 1 - k));
            final List<Point> about = points.subList(k - reach, k + reach + 1);
            eased.add(new Point(about.stream().mapToDouble(Point::x).average().orElseThrow(), about.stream()
                    .mapToDouble(Point::z).average().orElseThrow()));
        }
        return new Course(name, eased);
    }
}
