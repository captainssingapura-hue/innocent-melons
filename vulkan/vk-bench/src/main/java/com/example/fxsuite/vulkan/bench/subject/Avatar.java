package com.example.fxsuite.vulkan.bench.subject;

import com.example.fxsuite.taxonomy.Branch;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.Posture;
import melons.innocent.core.posture.Sizes;

import java.util.List;
import java.util.Optional;

/**
 * A figure that an engine can move. It is asked what plan its body is of; how big it is, which the body the
 * engine moves is described from; and itself in a posture, as its parts. What an engine moves is typed to a
 * branch of the body plans, as a walk is for anything on two legs, and a figure is of one plan under that branch:
 * a humanoid, or two legs carrying a gun. How it holds a posture is its own, and it keeps nothing from one
 * asking to the next: the same posture gives the same parts.
 *
 * <p>It is handed what the arms are doing whether it has arms or not. A figure without them takes no notice,
 * and so what a movement offers arms it has not falls away with nothing written for it.
 *
 * <p>It belongs to how a thing is made, not to the core and not to the renderer: the core says what the body is
 * doing, the figure says what parts that is and where, and the renderer draws parts.
 *
 * @param <K> the kind of body the engine moves: a branch of the body plans' tree
 * @param <Z> how a body of that kind is sized
 * @param <P> the postures of that kind
 */
public interface Avatar<K extends Branch, Z extends Sizes<K>, P extends Posture<K>> {

    /** Which plan its body is of. */
    Leaf<K> plan();

    /** How big it is. */
    Z sizes();

    /**
     * Every part of it as it is drawn holding {@code posture}, in its own frame: its feet's middle at the frame's
     * middle, on the ground under that; facing along the frame, the way the third number grows; up the way the
     * second grows. Its arms, if it has any, are left free.
     */
    List<Courier.Placed> held(P posture);

    /** The same, its arms doing as {@code hands} say; a figure with no arms holds its posture as it does anyway. */
    default List<Courier.Placed> held(final P posture, final Hands hands) {
        return held(posture);
    }

    /**
     * Its parts as it rests in {@code posture}, a leaf of the postures' tree that is no way of standing: seated, lying.
     * In the frame of where it rests: seated, its hips at the origin on the seat, facing ahead; lying, the middle of
     * its back at the origin, its head toward ahead; its head turned {@code head} degrees to its right. Nothing, where it holds no such posture yet.
     */
    default Optional<List<Courier.Placed>> rested(final Leaf<?> posture, final double head) {
        return Optional.empty();
    }
}
