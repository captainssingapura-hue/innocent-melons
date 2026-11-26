package melons.innocent.core.posture;

import com.example.fxsuite.taxonomy.Leaf;

/**
 * What a body of one plan is doing at a tick. The postures of a plan are a closed set: all that the engine for
 * that plan can say a body is doing, and no more. A posture says what the body is doing and where its feet bear,
 * never how a figure's joints make it; and whatever a posture must remember from one tick to the next, it carries
 * itself, so a figure drawn from it needs to remember nothing.
 *
 * @param <K> the body plan: a leaf of the body plans' tree
 */
public interface Posture<K extends Leaf<?>> {
}
