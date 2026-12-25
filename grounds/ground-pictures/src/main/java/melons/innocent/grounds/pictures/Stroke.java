package melons.innocent.grounds.pictures;

import java.util.ArrayList;
import java.util.List;

/**
 * A stroke someone has drawn round an area on a picture, found as what differs between the picture as it was and the
 * same with the stroke on it; and the outline it goes round, a corner every so many degrees about its middle, the
 * stroke's own middle taken where it is thick and a gap in it carried across.
 *
 * @param plain  the picture as it was
 * @param marked the same with the stroke
 */
public record Stroke(Picture plain, Picture marked) {

    /** How far a point's colour must differ, its red, green and blue together, to be of the stroke. */
    private static final int DIFFERS = 90;

    public Stroke {
        if (plain.wide() != marked.wide() || plain.high() != marked.high()) {
            throw new IllegalArgumentException("the two pictures are one picture, with and without the stroke");
        }
    }

    /** The points of the stroke, each across and down. */
    public List<double[]> points() {
        final List<double[]> points = new ArrayList<>();
        for (int at = 0; at < plain.colour().length; at++) {
            final int was = plain.colour()[at];
            final int now = marked.colour()[at];
            if (Math.abs((was >> 16 & 255) - (now >> 16 & 255)) + Math.abs((was >> 8 & 255) - (now >> 8 & 255))
                    + Math.abs((was & 255) - (now & 255)) > DIFFERS) {
                points.add(new double[] {at % plain.wide(), at / plain.wide()});
            }
        }
        return points;
    }

    /** The outline it goes round, {@code corners} of them, each across and down; none if there is no stroke. */
    public List<double[]> outline(final int corners) {
        final List<double[]> points = points();
        if (points.size() < corners) {
            return List.of();
        }
        final double across = points.stream().mapToDouble(point -> point[0]).average().orElse(0);
        final double down = points.stream().mapToDouble(point -> point[1]).average().orElse(0);
        final List<List<Double>> away = new ArrayList<>();
        for (int corner = 0; corner < corners; corner++) {
            away.add(new ArrayList<>());
        }
        for (final double[] point : points) {
            final double turned = Math.atan2(point[1] - down, point[0] - across) + Math.PI;
            away.get((int) Math.floor(turned / (2 * Math.PI) * corners) % corners).add(Math.hypot(point[0] - across,
                    point[1] - down));
        }
        final double[] far = new double[corners];
        for (int corner = 0; corner < corners; corner++) {
            far[corner] = away.get(corner).isEmpty() ? Double.NaN : away.get(corner).stream().sorted().toList()
                    .get(away.get(corner).size() / 2);
        }
        final List<double[]> outline = new ArrayList<>();
        for (int corner = 0; corner < corners; corner++) {
            final double turned = -Math.PI + (corner + 0.5) * 2 * Math.PI / corners;
            final double reach = Double.isNaN(far[corner]) ? carried(far, corner) : far[corner];
            outline.add(new double[] {across + reach * Math.cos(turned), down + reach * Math.sin(turned)});
        }
        return outline;
    }

    /** How far out a corner in a gap is: between the nearest corners either side that the stroke has. */
    private double carried(final double[] far, final int corner) {
        int before = corner;
        int after = corner;
        while (Double.isNaN(far[Math.floorMod(before, far.length)])) {
            before--;
        }
        while (Double.isNaN(far[Math.floorMod(after, far.length)])) {
            after++;
        }
        final double one = far[Math.floorMod(before, far.length)];
        final double other = far[Math.floorMod(after, far.length)];
        return one + (other - one) * (corner - before) / (double) (after - before);
    }
}
