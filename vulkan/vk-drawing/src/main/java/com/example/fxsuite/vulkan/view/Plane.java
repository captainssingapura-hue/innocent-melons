package com.example.fxsuite.vulkan.view;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * An oblong of a plane looked at straight on, with no perspective: what a bake is taken through. It lies round
 * {@code middle}; {@code across} it, to the right of whoever looks, and {@code up} it are ways one long and square to
 * each other; it takes in {@code wide} centimetres across and {@code tall} up, and looks at whatever stands from
 * {@code behind} centimetres behind the plane to {@code before} centimetres out of it, toward whoever looks.
 *
 * <p>Nothing here grows smaller with distance. Depth runs backwards, as the camera's and the sun's do, and evenly: 1 at
 * the furthest out it looks at, falling to nothing at the furthest behind; so how deep a point is drawn is, as it
 * stands, how high the thing is there, as a share of what is looked through. A triangle facing whoever looks goes round
 * clockwise in its picture, as one facing the camera does in the camera's.
 */
public record Plane(Vec3 middle, Vec3 across, Vec3 up, double wide, double tall, double before, double behind) {

    private static final double HAIR = 1e-6;

    public Plane {
        if (!(wide > 0 && tall > 0) || !(before + behind > 0)) {
            throw new IllegalArgumentException("a plane is looked at some way across, up and through: " + wide + ", "
                    + tall + ", " + before + " and " + behind);
        }
        if (Math.abs(across.length() - 1) > HAIR || Math.abs(up.length() - 1) > HAIR || Math.abs(across.dot(up))
                > HAIR) {
            throw new IllegalArgumentException("a plane's two ways are one long and square to each other: " + across
                    + ", " + up);
        }
    }

    /** Out of the plane, toward whoever looks at it; one long. */
    public Vec3 out() {
        return up.cross(across);
    }

    /** What says a way, or a place from the plane's middle, by the plane's own three ways: across, up and out. */
    public Mat4 turned() {
        return new Mat4(across, up, out());
    }

    /**
     * Where a place, said from the middle of {@code whole}, a plane this one is part of, falls in this one's picture:
     * from -1 to 1 across it and down it, and from nothing to one as it stands higher.
     */
    public Mat4 seen(final Plane whole) {
        final double deep = before + behind;
        return new Mat4(new double[] {2 / wide, 0, 0, 0, 0, -2 / tall, 0, 0, 0, 0, 1 / deep, behind / deep, 0, 0, 0, 1})
                .times(turned()).times(new Mat4(whole.middle.minus(middle)));
    }

    /**
     * One of {@code many} by {@code many} equal parts of it, the {@code column}th from the left, {@code row}th down.
     */
    public Plane part(final int column, final int row, final int many) {
        final Vec3 there = middle.plus(across.times(((column + 0.5) / many - 0.5) * wide))
                .plus(up.times((0.5 - (row + 0.5) / many) * tall));
        return new Plane(there, across, up, wide / many, tall / many, before, behind);
    }

    /** How far out of the plane what stands {@code share} of the way through what is looked at is, in centimetres. */
    public double high(final double share) {
        return share * (before + behind) - behind;
    }

    /** The share of the way through what is looked at that {@code high} centimetres out of the plane is. */
    public double share(final double high) {
        return (high + behind) / (before + behind);
    }

    /**
     * The oblong itself as a flat sheet {@code high} centimetres out of the plane, facing whoever looks, each point of
     * it saying where in a picture taken through this plane it is: how far across from the left and how far down from
     * the top, each from nothing to one.
     */
    public Mesh sheet(final double high) {
        final Forming forming = new Forming(middle);
        final Vec3 out = out();
        for (int corner = 0; corner < 4; corner++) {
            final double right = corner % 2;
            final double down = corner / 2;
            forming.point(middle.plus(out.times(high)).plus(across.times((right - 0.5) * wide)).plus(up.times((0.5
                    - down) * tall)), out, new Vec3(right, down, 0));
        }
        forming.faced(0, 1, 2);
        forming.faced(1, 3, 2);
        return forming.formed();
    }
}
