package melons.innocent.towers.core;

import melons.innocent.core.index.Bounds;

/** A side of a tower, and a box said as one standing before that side has it: so far along it, up, and out from it. */
public enum Side {

    FRONT, BACK, LEFT, RIGHT;

    /** Whether it runs across the tower; the others run along it. */
    public boolean across() {
        return this == FRONT || this == BACK;
    }

    /**
     * The box from {@code u0} to {@code u1} along the side, {@code v0} to {@code v1} up, {@code d0} to {@code d1}
     * out.
     */
    public Bounds box(final Skeleton skeleton, final double u0, final double u1, final double v0, final double v1,
               final double d0, final double d1) {
        final Made made = new Made();
        final double face = across() ? skeleton.deep() : skeleton.wide();
        final double sign = this == FRONT || this == RIGHT ? 1 : -1;
        return across() ? made.box(u0, u1, v0, v1, sign * (face + d0), sign * (face + d1))
                : made.box(sign * (face + d0), sign * (face + d1), v0, v1, u0, u1);
    }
}
