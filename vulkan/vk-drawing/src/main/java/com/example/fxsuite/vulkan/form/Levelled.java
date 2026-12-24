package com.example.fxsuite.vulkan.form;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

/**
 * A mesh each of whose points knows a second height besides its own: where it would lie on some plainer form of the
 * same thing. The points slide between the two as they are drawn, up and down the mesh's own frame, and nothing else of
 * the mesh changes: not how far across and along a point is, not which way it faces, not where on the surface it is.
 *
 * @param mesh the mesh, each point at its own height
 * @param lies how high each point lies on the plainer form, one to a point, in their order
 */
public record Levelled(Mesh mesh, List<Double> lies) {

    public Levelled {
        lies = List.copyOf(lies);
        if (lies.size() != mesh.points().size()) {
            throw new IllegalArgumentException("each point lies at one height besides its own: " + mesh.points().size()
                    + " points, " + lies.size() + " heights");
        }
    }

    /** A mesh that has no plainer form: each point's other height is its own, so it is the same however it slides. */
    public Levelled(final Mesh mesh) {
        this(mesh, mesh.points().stream().map(Vec3::y).toList());
    }

    /**
     * The mesh as it stands where each point has slid as far as {@code mixed} says of it, from where it is at its own
     * height: at one its own height, at nothing the other. What the card draws, as a mesh for Java to draw.
     */
    public Mesh slid(final ToDoubleFunction<Vec3> mixed) {
        final List<Vec3> points = new ArrayList<>(lies.size());
        for (int at = 0; at < lies.size(); at++) {
            final Vec3 own = mesh.points().get(at);
            final double share = mixed.applyAsDouble(own);
            points.add(new Vec3(own.x(), lies.get(at) * (1 - share) + own.y() * share, own.z()));
        }
        return new Mesh(points, mesh.facings(), mesh.corners(), mesh.ons());
    }
}
