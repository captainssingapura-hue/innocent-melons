package com.example.fxsuite.vulkan.term;

/**
 * The three ways a surface has of its own at a point, for whatever is kept relative to it and not to the world: out of
 * it, which is the way the thing's form faces there; across it, level and square to that, to the right of whoever
 * looks at it; and up it, square to both. They come of the form's own facing alone, so they turn as the thing turns
 * and tilt as its faces tilt, and a mesh says nothing more for them. A picture taken of a relief straight on, which
 * says of each point how much it faces each of the three ({@link Baked#facing}), is so worn by a wall whichever way the
 * wall looks and by both slopes of a roof.
 *
 * <p>A surface as good as level has no up of its own: across it is then the world's right and up it the world's ahead,
 * seen from over it, however the thing is turned. So what lies level and turns is not for this; a way said in the
 * world's own directions is for land ({@link Pictured#facing}).
 */
public record Upon() {

    /** What the way the thing's form faces goes by where it is given, as the lighting has it. */
    private static final String FACES = "faces";
    /** The square of how much of a way is upright, past which the surface is taken to lie level: under two degrees. */
    private static final double LEVEL = 0.999;

    /** The way the thing's form faces at the point, one long: out of its surface. */
    public Direction out() {
        return new Direction(new Given(FACES, 3)).unit();
    }

    /** Level along the surface, to the right as it is looked at; one long. */
    public Direction across() {
        final Direction out = out();
        final Real upright = new Three(out.node()).picked(Shaped.SECOND);
        final Three over = new Three(0, 1, 0).mixed(new Three(0, 0, 1), upright.times(upright).past(new Real(LEVEL)));
        return out.crossed(new Direction(over.node())).unit();
    }

    /** Up the surface, as steeply as it goes; one long. */
    public Direction up() {
        return across().crossed(out());
    }

    /**
     * {@code read}, a way said by how much of it lies across the surface, how much up it and how much out of it, as a
     * way of the world's; as long as it was.
     */
    public Direction facing(final Direction read) {
        final Three said = new Three(read.node());
        return new Direction(new Three(across().node()).scaled(said.picked(Shaped.FIRST))
                .plus(new Three(up().node()).scaled(said.picked(Shaped.SECOND)))
                .plus(new Three(out().node()).scaled(said.picked(Shaped.THIRD))).node());
    }
}
