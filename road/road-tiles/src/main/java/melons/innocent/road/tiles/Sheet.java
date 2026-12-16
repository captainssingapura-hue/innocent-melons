package melons.innocent.road.tiles;

import java.util.ArrayList;
import java.util.List;

/**
 * A sheet of triangles being made: points, each with the way its surface faces there, and triangles, three points
 * each, going round so that the second side crossed with the third faces out. Filled by one thread, and then only read.
 */
public final class Sheet {

    /** A point, or a way: across, up and along. */
    public record Point(double x, double y, double z) {

        Point minus(final Point other) {
            return new Point(x - other.x, y - other.y, z - other.z);
        }

        Point cross(final Point other) {
            return new Point(y * other.z - z * other.y, z * other.x - x * other.z, x * other.y - y * other.x);
        }

        double dot(final Point other) {
            return x * other.x + y * other.y + z * other.z;
        }

        Point unit() {
            final double length = Math.sqrt(dot(this));
            return length == 0 ? new Point(0, 1, 0) : new Point(x / length, y / length, z / length);
        }
    }

    private final List<Point> points = new ArrayList<>();
    private final List<Point> facings = new ArrayList<>();
    private final List<Integer> corners = new ArrayList<>();
    private final List<Point> laid = new ArrayList<>();

    public List<Point> points() {
        return points;
    }

    public List<Point> facings() {
        return facings;
    }

    /**
     * Where on what is laid each point is, so far along it and so far up: one for each point, or none at all, where
     * nothing is laid and a point is where it is.
     */
    public List<Point> laid() {
        return laid;
    }

    public List<Integer> corners() {
        return corners;
    }

    public int triangles() {
        return corners.size() / 3;
    }

    /** A flat face with however many corners, going round and all pointing out, facing {@code out}. */
    void fan(final List<Point> round, final Point out) {
        final int first = points.size();
        final Point middle = round.get(0);
        double turned = 0;
        for (int k = 2; k < round.size(); k++) {
            turned += round.get(k - 1).minus(middle).cross(round.get(k).minus(middle)).dot(out);
        }
        points.addAll(round);
        round.forEach(point -> facings.add(out));
        for (int k = 2; k < round.size(); k++) {
            corners.add(first);
            corners.add(turned >= 0 ? first + k - 1 : first + k);
            corners.add(turned >= 0 ? first + k : first + k - 1);
        }
    }

    /** Four corners going round, as {@link #face}, each at that place {@code on} what is laid there. */
    void laid(final Point[] round, final Point toward, final Point[] on) {
        face(round[0], round[1], round[2], round[3], toward);
        laid.addAll(List.of(on));
    }

    /** Four corners going round, one face, facing the way {@code toward} does more than the other way. */
    void face(final Point a, final Point b, final Point c, final Point d, final Point toward) {
        final Point out = c.minus(a).cross(d.minus(b)).unit();
        final boolean round = out.dot(toward) >= 0;
        final Point faces = round ? out : new Point(-out.x, -out.y, -out.z);
        final int first = points.size();
        points.addAll(List.of(a, b, c, d));
        for (int k = 0; k < 4; k++) {
            facings.add(faces);
        }
        corners.addAll(round ? List.of(first, first + 1, first + 2, first, first + 2, first + 3)
                : List.of(first, first + 2, first + 1, first, first + 3, first + 2));
    }
}
