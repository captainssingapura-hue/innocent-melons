package melons.innocent.signs.lettering;

import java.util.List;

/**
 * One character of a line of lettering where it is laid, in centimetres from the middle of the box it was fitted to:
 * its face as triangles, and its outline as edges, each with the letter on its left.
 *
 * @param code      the character
 * @param triangles its face
 * @param edges     its outline
 */
public record Letter(int code, List<Triangle> triangles, List<Edge> edges) {

    public Letter {
        triangles = List.copyOf(triangles);
        edges = List.copyOf(edges);
    }

    /** How much of the plane its face covers. */
    public double area() {
        return triangles.stream().mapToDouble(Triangle::area).sum();
    }

    /** How much its outline holds, holes taken away. */
    public double outlined() {
        double twice = 0;
        for (final Edge edge : edges) {
            twice += edge.from().x() * edge.to().y() - edge.to().x() * edge.from().y();
        }
        return twice / 2;
    }

    /** The least and most it reaches each way: least across, least up, most across, most up. */
    public double[] reach() {
        final double[] reach = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        for (final Edge edge : edges) {
            reach[0] = Math.min(reach[0], edge.from().x());
            reach[1] = Math.min(reach[1], edge.from().y());
            reach[2] = Math.max(reach[2], edge.from().x());
            reach[3] = Math.max(reach[3], edge.from().y());
        }
        return reach;
    }
}
