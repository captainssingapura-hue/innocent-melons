package com.example.fxsuite.vulkan.bench.subject;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.posture.Posture;
import melons.innocent.core.posture.Sizes;

import java.util.List;

/**
 * A figure of one body plan, that an engine for that plan can walk. It is asked two things: how big it is, which
 * the body the engine walks is described from; and itself in a posture, as its parts. It holds every posture of
 * its plan: the postures being a closed set, a figure answers them by cases, and one that left a case out would
 * not compile. How it holds a posture is its own, and it keeps nothing from one asking to the next: the same
 * posture gives the same parts.
 *
 * <p>It belongs to how a thing is made, not to the core and not to the renderer: the core says what the body is
 * doing, the figure says what parts that is and where, and the renderer draws parts.
 *
 * @param <K> the body plan: a leaf of the body plans' tree
 * @param <Z> how a body of that plan is sized
 * @param <P> the postures of that plan
 */
public interface Avatar<K extends Leaf<?>, Z extends Sizes<K>, P extends Posture<K>> {

    /** How big it is. */
    Z sizes();

    /**
     * Every part of it as it is drawn holding {@code posture}, in its own frame: its feet's middle at the frame's
     * middle, on the ground under that; facing along the frame, the way the third number grows; up the way the
     * second grows.
     */
    List<Courier.Placed> held(P posture);
}
