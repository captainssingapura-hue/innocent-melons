package melons.innocent.road.map;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * Where the map is looked at and how near: what is in the middle of the window, and how many of its points a metre of
 * the ground takes. North is up.
 *
 * @param x     how far east of the map's middle, in metres
 * @param z     how far north
 * @param scale points to a metre
 */
public record Looking(double x, double z, double scale) implements Scalar {

    private static final double NEAREST = 12;
    private static final double FURTHEST = 0.008;

    public Looking {
        scale = Math.clamp(scale, FURTHEST, NEAREST);
    }

    /** How far across a window {@code wide} a place so far east is. */
    double across(final double east, final double wide) {
        return wide / 2 + (east - x) * scale;
    }

    /** How far down a window {@code tall} a place so far north is. */
    double down(final double north, final double tall) {
        return tall / 2 - (north - z) * scale;
    }

    /** It dragged so many points across and down. */
    Looking dragged(final double across, final double down) {
        return new Looking(x - across / scale, z + down / scale, scale);
    }

    /** It {@code times} nearer, the place {@code across} and {@code down} from the window's middle staying there. */
    Looking nearer(final double times, final double across, final double down) {
        final Looking nearer = new Looking(x, z, scale * times);
        return new Looking(x + across / scale - across / nearer.scale, z - down / scale + down / nearer.scale,
                nearer.scale);
    }
}
