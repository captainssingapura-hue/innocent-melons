package melons.innocent.plants.walk;

import com.example.fxsuite.avatar.sim.Block;
import melons.innocent.plants.tree.Bough;

/**
 * A tree's trunk as what is in the way: a block as thick as the trunk is at its foot, and as high as it goes.
 *
 * @param bough the trunk, the first of a tree's boughs
 */
record Trunk(Bough bough) {

    /** It where the tree stands so far across and along, {@code times} as big as it was grown. */
    Block at(final double across, final double along, final double times) {
        final double thick = bough.thick().getFirst() * times;
        return new Block(across, along, thick, thick, 0, 0, bough.ends().y() * times);
    }
}
