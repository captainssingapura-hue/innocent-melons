package melons.innocent.plants.leaf;

import java.util.List;

/**
 * A blade laid flat, as points and the triangles between them: across and along, the blade's foot where its stalk
 * joins it at nothing and its tip one along; across is so much of its length. Each point says besides how far out
 * toward the blade's edge it is, from nothing on its middle rib or at its foot to one on its edge.
 *
 * @param points    each as across, along and how far out
 * @param triangles each as three of the points, by their numbers
 */
public record Flat(List<double[]> points, List<int[]> triangles) {

    /** How wide it is, of its length. */
    public double wide() {
        double least = 0;
        double most = 0;
        for (final double[] point : points) {
            least = Math.min(least, point[0]);
            most = Math.max(most, point[0]);
        }
        return most - least;
    }

    /** How far along its furthest point is: one, for a blade whose tip is its furthest. */
    public double reach() {
        double most = 0;
        for (final double[] point : points) {
            most = Math.max(most, point[1]);
        }
        return most;
    }
}
