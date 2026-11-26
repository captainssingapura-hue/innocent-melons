package melons.innocent.core.posture;

import com.example.fxsuite.taxonomy.Leaf;

/**
 * How big a body of one plan is: what the engine that walks bodies of that plan is told of it. A figure says its
 * sizes, and the body the engine walks is described from them, so each figure is walked as big as it is.
 *
 * @param <K> the body plan: a leaf of the body plans' tree
 */
public interface Sizes<K extends Leaf<?>> {
}
