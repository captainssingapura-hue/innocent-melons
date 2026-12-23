package com.example.fxsuite.vulkan.term;

import java.util.List;

/**
 * A bake as a surface wears it: pictures of a finer thing seen straight on, one to each of {@code facts} in their
 * order, the first the first of the layers the thing drawn is told; read {@code across} them from their left and
 * {@code down} them from their top, each from nothing to one. What each says is read by its own name here, and a fact
 * not among them is refused.
 */
public record Baked(List<Fact> facts, Real across, Real down) {

    /** How many times as high as a point's horizon the sun stands when all of it reaches the point. */
    private static final double CLEAR = 2;

    public Baked {
        facts = List.copyOf(facts);
    }

    private Pictured picture(final Fact fact) {
        final int layer = facts.indexOf(fact);
        if (layer < 0) {
            throw new IllegalArgumentException("a bake of " + facts + " says nothing of " + fact);
        }
        return new Pictured(layer, across, down);
    }

    /** Its colour, as it was baked. */
    public Colour colour() {
        return picture(Fact.COLOUR).colour();
    }

    /**
     * Its colour on a thing told {@code tint}, for what was baked told white: what of it is its own as it is
     * ({@link Share#OWN}), and the rest in as much of {@code tint} as it was of white. So one bake is worn in any
     * colour, and is in each as it would have been baked in it, wherever its surface mixes the colour it is told and
     * does no more to it.
     */
    public Colour told(final Colour tint) {
        final Real own = share(Share.OWN);
        final Three grey = new Three(1, 1, 1).scaled(own);
        final Three rest = new Three(picture(Fact.COLOUR).colour().node()).less(grey);
        return new Colour(rest.times(new Three(tint.node())).plus(grey).node());
    }

    /**
     * Which way it faces, said by how much of that lies across, up and out of the plane it was baked on: what a
     * surface that wears it turns into the world's ways ({@link Upon#facing}).
     */
    public Direction facing() {
        return picture(Fact.FACING).facing();
    }

    /**
     * How much of the sun reaches it past what stands about it on the finer surface, on a surface whose own ways
     * {@code upon} has: none, with the sun level along the surface; half, with it just on the point's horizon that way;
     * and all, once it is as high again. A point stands for many, whose horizons are some lower and some higher than
     * their mean, and the more so the higher that is: so a picture read as the mean of a whole tile has on the whole as
     * much sun as the tile. The horizon that way is evened from the two of the four ways it was taken that are nearest
     * it, by how much of the sun's way lies along each.
     */
    public Real sunned(final Upon upon) {
        final Pictured horizon = picture(Fact.HORIZON);
        final Direction sun = new Sunward().way();
        final Real right = sun.dot(upon.across());
        final Real up = sun.dot(upon.up());
        final Real along = right.times(right).plus(up.times(up)).most(new Real(1e-6));
        final Real rightward = right.past(new Real(0));
        final Real upward = up.past(new Real(0));
        final Real high = Toward.LEFT.read(horizon).mixed(Toward.RIGHT.read(horizon), rightward)
                .times(right.times(right)).plus(Toward.DOWN.read(horizon).mixed(Toward.UP.read(horizon), upward)
                        .times(up.times(up))).over(along);
        // how high the sun is over the surface: a share of the way from level to straight out, as the horizon is
        final Real stands = new Real(1).less(sun.dot(upon.out()).held(-1, 1).arc().over(Math.PI / 2));
        return stands.over(high.most(new Real(1e-3)).times(CLEAR)).held(0, 1);
    }

    /** One of the numbers it says of its shape. */
    public Real share(final Share which) {
        return which.read(picture(Fact.RELIEF));
    }
}
