package com.example.fxsuite.vulkan.shade;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A light, as the renderer is handed it: an oblong that gives light from its one face, or a point that gives it all
 * round; where it is in the world, in centimetres, and how bright, in real units. An oblong is its middle and the two
 * half-edges that span it, {@code across} and {@code up}, so its corners are its middle and so much of each either
 * way, and it faces the way from {@code across} round to {@code up} (their cross), giving nothing behind it; its
 * colour is how bright its face is in candelas a square metre, red, green and blue apart. A point's colour is how
 * bright it is in candelas, every way alike. It knows nothing of any card.
 *
 * <p>What it gives a surface is said here in the units the sun's light is said in a frame, so that the two add: as
 * bright as a white surface shows lit by it, a lux being so much over pi. Far off an oblong of {@code L} candelas a
 * square metre and {@code A} square metres, square on at {@code d} metres, gives {@code L A / d squared} lux; close
 * to, never more than its own face's brightness, whatever is under it ({@link #gives}).
 *
 * @param middle where its middle is, or where the point is
 * @param across half of one edge, the way across it; nothing for a point
 * @param up     half of the other edge, the way up it; nothing for a point
 * @param colour how bright, red, green and blue: candelas a square metre of an oblong's face, or candelas of a point
 * @param point  whether it is a point
 */
public record Lamp(Vec3 middle, Vec3 across, Vec3 up, Vec3 colour, boolean point) {

    /**
     * How little light a lamp is taken to give, in lux, where it is taken to give none: a ten-thousandth of what a
     * lit sign's face shows. Its reach is where it comes to that, square on ({@link #reach}).
     */
    private static final double FAINTEST = 0.5;
    /** How many centimetres to a metre, and square centimetres to a square metre. */
    private static final double METRE = 100;
    private static final double SQUARE = 10_000;
    /** How much of each of red, green and blue counts toward how bright a light looks. */
    private static final double RED = 0.2126;
    private static final double GREEN = 0.7152;
    private static final double BLUE = 0.0722;
    /** How near a cosine is let come to one, for a turn worked out from it. */
    private static final double NEAR_ONE = 0.9999;
    private static final int CORNERS = 4;

    public Lamp {
        if (colour.x() < 0 || colour.y() < 0 || colour.z() < 0) {
            throw new IllegalArgumentException("a light gives no less than nothing: " + colour);
        }
        if (!point && across.cross(up).length() == 0) {
            throw new IllegalArgumentException("an oblong light spans some room: " + across + " by " + up);
        }
    }

    /** An oblong at {@code middle}, spanned by the half-edges {@code across} and {@code up}, {@code nits} bright. */
    public Lamp(final Vec3 middle, final Vec3 across, final Vec3 up, final Vec3 nits) {
        this(middle, across, up, nits, false);
    }

    /** A point at {@code at}, {@code candelas} bright every way. */
    public Lamp(final Vec3 at, final Vec3 candelas) {
        this(at, new Vec3(0, 0, 0), new Vec3(0, 0, 0), candelas, true);
    }

    /** The way an oblong faces, which it gives its light toward. */
    public Vec3 facing() {
        return across.cross(up).unit();
    }

    /** How big its face is, in square centimetres: nothing, of a point. */
    public double area() {
        return point ? 0 : CORNERS * across.cross(up).length();
    }

    /** How bright it is square on, in candelas, as an eye takes it. */
    public double strength() {
        final double nits = RED * colour.x() + GREEN * colour.y() + BLUE * colour.z();
        return point ? nits : nits * area() / SQUARE;
    }

    /**
     * How far it reaches, in centimetres: where, square on, it gives as little as is taken for none. What it gives
     * is eased to nothing there, smoothly ({@link #eased}), so that nothing is seen to end.
     */
    public double reach() {
        return METRE * Math.sqrt(Math.max(strength(), 0) / FAINTEST);
    }

    /**
     * How much of what it gives is kept at {@code far} centimetres from its middle: all of it near, none at its reach,
     * the square of one less the fourth power of the share of its reach gone.
     */
    public double eased(final double far) {
        final double share = far / reach();
        final double kept = Math.max(0, Math.min(1, 1 - share * share * share * share));
        return kept * kept;
    }

    /**
     * What it gives a surface at {@code at} that faces {@code faces}: as bright as a white surface there shows lit by
     * it, red, green and blue apart, in the units the sun's light is said in a frame. An oblong is worked out from
     * how much of the surface's view it fills, weighed by how square on it is: the oblong cut where it goes behind
     * the surface, and the vector its edges sweep taken the way the surface faces (Lambert's), exact of a face as
     * bright all over, and so never more than its face; behind its face, nothing. A point gives
     * as much as its candelas over the square of the metres to it, by how square on the surface is.
     */
    public Vec3 gives(final Vec3 at, final Vec3 faces) {
        final Vec3 toward = middle.minus(at);
        final double far = toward.length();
        if (far == 0) {
            return new Vec3(0, 0, 0);
        }
        final Vec3 normal = faces.unit();
        final double share;
        if (point) {
            share = Math.max(normal.dot(toward.times(1 / far)), 0) * SQUARE / (far * far) / Math.PI;
        } else if (toward.dot(facing()) >= 0) {
            share = 0;
        } else {
            share = filled(at, normal);
        }
        return colour.times(share * eased(far));
    }

    /**
     * How much of the view of a surface at {@code at} facing {@code normal} the oblong fills, weighed by its cosine:
     * the oblong cut where it goes behind the surface, and the vector its edges sweep, seen from the point, taken
     * the way the surface faces (Lambert's). Exact, of a face whose brightness is the same all over.
     */
    private double filled(final Vec3 at, final Vec3 normal) {
        final Vec3[] corners = {middle.minus(across).minus(up), middle.plus(across).minus(up),
                middle.plus(across).plus(up), middle.minus(across).plus(up)};
        final Vec3[] cut = new Vec3[CORNERS + 1];
        int kept = 0;
        for (int corner = 0; corner < CORNERS; corner++) {
            final Vec3 from = corners[corner].minus(at);
            final Vec3 to = corners[(corner + 1) % CORNERS].minus(at);
            final double high = from.dot(normal);
            final double next = to.dot(normal);
            if (high > 0) {
                cut[kept++] = from;
            }
            if (high > 0 != next > 0) {
                cut[kept++] = from.plus(to.minus(from).times(high / (high - next)));
            }
        }
        Vec3 swept = new Vec3(0, 0, 0);
        for (int corner = 0; corner < kept; corner++) {
            final Vec3 from = cut[corner].unit();
            final Vec3 to = cut[(corner + 1) % kept].unit();
            final double cosine = Math.max(-NEAR_ONE, Math.min(NEAR_ONE, from.dot(to)));
            final double turned = Math.acos(cosine);
            swept = swept.plus(from.cross(to).times(turned / Math.sin(turned)));
        }
        return kept < 3 ? 0 : Math.abs(swept.dot(normal)) / (2 * Math.PI);
    }
}
