package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Massed;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;

import java.util.ArrayList;
import java.util.List;

/**
 * The shape of a piece of made ground: the ground under each surface it has, and the blocks of whatever else it is, its
 * level layers and what holds it.
 */
public record Heap(List<Heaped> under, List<Bounds> blocks) implements Massed {

    public Heap {
        under = List.copyOf(under);
        blocks = List.copyOf(blocks);
    }

    @Override
    public List<Umbrella> solids() {
        final List<Umbrella> solids = new ArrayList<>();
        under.forEach(one -> solids.add(new Plain(new Bounds(one.box().least(), new Spot(
                one.box().most().across(), one.top().reach(one.box()).most().up(), one.box().most().along())), one)));
        blocks.forEach(block -> solids.add(new Plain(block)));
        return solids;
    }
}
