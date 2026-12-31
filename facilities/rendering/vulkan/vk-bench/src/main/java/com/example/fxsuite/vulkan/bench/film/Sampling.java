package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

/**
 * How many times over each picture of a film is made, each time a little otherwise, their mean the picture: at moments
 * through the time its shutter is open, so what moves is blurred; from points all over its lens, so what is not in
 * focus is; lit from points all over the sun, so shadows have soft edges; and shifted within a pixel, so all edges are
 * smooth. It is otherwise in the same ways for every picture, so what stands still in a film stands still.
 *
 * @param times how many times each is made: once, as any picture is
 * @param open  for how much of the time from one picture to the next the shutter is open, a share
 * @param stop  the opening of its lens, as {@link Lens} has it: nothing, and all is in focus
 */
public record Sampling(int times, double open, double stop) {

    /** How far round from the last each point spread over a disc is, a turn being one: the golden angle. */
    private static final double GOLDEN = 0.381966011250105;
    /** How far on from the last each point spread over a square is, across it and up it. */
    private static final double ACROSS = 0.7548776662466927;
    private static final double UP = 0.5698402909980532;
    /** How far from its middle the sun's edge is, as it is seen: a share of how far off it is. */
    private static final double SUN = Math.tan(Math.toRadians(0.2665));
    /** The nearest a lens is focused, in centimetres: nearer, all is in focus. */
    private static final double NEAREST = 200;

    public Sampling {
        if (times < 1 || !(open >= 0 && open <= 1) || !(stop >= 0)) {
            throw new IllegalArgumentException("a picture is made once or more, its shutter open for some of the time"
                    + " and its lens some way: " + times + ", " + open + ", " + stop);
        }
    }

    /** Each picture made once. */
    public Sampling() {
        this(1, 0, 0);
    }

    /** The same through a lens of another {@code stop}. */
    public Sampling at(final double stop) {
        return new Sampling(times, open, stop);
    }

    /** Whether each picture is made more than once. */
    public boolean many() {
        return times > 1;
    }

    /** How long after one time the next is, of the time from one picture to the next. */
    public double apart() {
        return open / times;
    }

    /**
     * {@code camera} as it takes the {@code time}th, from nothing, of a picture {@code wide} pixels wide and
     * {@code high}, what is {@code focus} ahead of it in focus.
     */
    public Camera taken(final Camera camera, final int time, final int wide, final int high, final double focus) {
        if (!many()) {
            return camera;
        }
        final double pixel = 2 * Math.tan(Math.toRadians(camera.fieldOfView()) / 2) / high;
        final Camera shifted = camera.shifted(pixel * (part(time * ACROSS) - 0.5), pixel * (part(time * UP) - 0.5));
        if (!(stop > 0 && focus >= NEAREST)) {
            return shifted;
        }
        final double out = new Lens(camera, (double) wide / high, stop).opening() / 2;
        final double[] at = spread(mixed(time, GOLDEN));
        return shifted.through(at[0] * out, at[1] * out, focus);
    }

    /** The way the sun shines for the {@code time}th: {@code towards}, from the middle of it, from a point of it. */
    public Vec3 shining(final Vec3 towards, final int time) {
        if (!many()) {
            return towards;
        }
        final Vec3 along = towards.unit();
        final Vec3 aside = (Math.abs(along.y()) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0)).cross(along).unit();
        final double[] at = spread(mixed(time, 1 - GOLDEN));
        return along.plus(aside.times(at[0] * SUN)).plus(along.cross(aside).times(at[1] * SUN)).unit();
    }

    /** The {@code point}th of as many points as there are times, spread evenly over a disc one out from its middle. */
    private double[] spread(final int point) {
        final double out = Math.sqrt((point + 0.5) / times);
        final double round = 2 * Math.PI * point * GOLDEN;
        return new double[] {out * Math.cos(round), out * Math.sin(round)};
    }

    /**
     * The times in another order, each once, about {@code share} of them on from one to the next: so where on the lens
     * a picture is seen from goes with neither the moment nor the point of the sun.
     */
    private int mixed(final int time, final double share) {
        int on = Math.max(1, (int) Math.round(times * share));
        while (shared(on, times) != 1) {
            on++;
        }
        return time * on % times;
    }

    private int shared(final int one, final int other) {
        return other == 0 ? one : shared(other, one % other);
    }

    private double part(final double of) {
        return of - Math.floor(of);
    }
}
