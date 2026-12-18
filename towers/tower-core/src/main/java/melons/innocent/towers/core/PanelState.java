package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.scene.State;

/**
 * What state a panel of a building is in. Each kind of panel has its own closed set of them, a part of these: glass is
 * whole or gone, where a wall of brick may be broken in more ways than that.
 */
public interface PanelState extends Scalar, State {
}
