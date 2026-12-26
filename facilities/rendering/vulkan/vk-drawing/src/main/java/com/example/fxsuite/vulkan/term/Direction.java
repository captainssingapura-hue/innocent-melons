package com.example.fxsuite.vulkan.term;

import java.util.List;

/** A way in an expression: the way a surface faces, the way a light shines, the way to the eye. */
public record Direction(Node node) {

    public Direction {
        if (node.size() != 3) {
            throw new IllegalArgumentException("a way is three numbers, not " + node.size());
        }
    }

    /** The same way, one long. */
    public Direction unit() {
        return new Direction(new Three(node).unit().node());
    }

    /** How long it is as it is said: one, for a way one long, and less for the mean of several. */
    public Real length() {
        return dot(this).root();
    }

    /** The other way. */
    public Direction negated() {
        return new Direction(new Three(node).negated().node());
    }

    /** So much of the way to {@code towards}: this, for a share of nothing; that, for one; and not made one long. */
    public Direction mixed(final Direction towards, final Real share) {
        return new Direction(new Three(node).mixed(new Three(towards.node), share).node());
    }

    /** How much of each lies along the other: one for two ways one long that are the same, nothing for two square. */
    public Real dot(final Direction other) {
        return new Three(node).dot(new Three(other.node));
    }

    /** The way square to this and {@code other}, as {@link com.example.fxsuite.vulkan.space.Vec3#cross} has it. */
    public Direction crossed(final Direction other) {
        return new Direction(new Applied(Shaped.CROSSED, List.of(node, other.node)));
    }

    /**
     * The way a light coming from {@code light} leaves a surface facing this way, as a mirror would send it: both
     * one long.
     */
    public Direction mirrored(final Direction light) {
        final Three facing = new Three(node);
        return new Direction(facing.scaled(dot(light).times(2)).less(new Three(light.node)).node());
    }
}
