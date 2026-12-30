package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A piece of a film, seen by one camera: from where it is cut to until the next.
 *
 * @param from   when it begins, in seconds of the film
 * @param by     what carries its camera
 * @param lens   what it is seen through; as it was played, only the lens's stop is heeded
 * @param fills  how much of the picture's width what the film is of fills, a share, where the camera follows it
 * @param stands where a tripod stands, across the world and along it in metres, and as many up from what is under it
 * @param flying how it goes, where it is flown
 */
public record Cut(double from, Carrier by, Lens lens, double fills, Vec3 stands, Flying flying) {

    /** How high a tripod is, in metres, unless it is said: a man's eyes. */
    public static final double USUAL = 1.7;

    public Cut {
        if (!(from >= 0 && fills > 0)) {
            throw new IllegalArgumentException("a piece begins in its film, and what it is of fills some of it: "
                    + from + ", " + fills);
        }
    }

    /** One that is flown nowhere of its own. */
    public Cut(final double from, final Carrier by, final Lens lens, final double fills, final Vec3 stands) {
        this(from, by, lens, fills, stands, new Flying());
    }

    /** One with no tripod put anywhere. */
    public Cut(final double from, final Carrier by, final Lens lens, final double fills) {
        this(from, by, lens, fills, new Vec3(0, USUAL, 0));
    }

    public Cut from(final double when) {
        return new Cut(when, by, lens, fills, stands, flying);
    }

    public Cut by(final Carrier what) {
        return new Cut(from, what, lens, fills, stands, flying);
    }

    public Cut lens(final Lens through) {
        return new Cut(from, by, through, fills, stands, flying);
    }

    public Cut fills(final double share) {
        return new Cut(from, by, lens, share, stands, flying);
    }

    public Cut stands(final Vec3 where) {
        return new Cut(from, by, lens, fills, where, flying);
    }

    public Cut flying(final Flying how) {
        return new Cut(from, by, lens, fills, stands, how);
    }
}
