package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.avatar.sim.Block;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.rest.Box;
import melons.innocent.core.rest.Gravity;
import melons.innocent.core.rest.Ground;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.Rigid;
import melons.innocent.core.rest.Slab;
import melons.innocent.core.rest.State;
import melons.innocent.core.tick.Tick;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * A place's obstacles, which it says as the old engine's blocks, handed to the core: each block a thing of the
 * core's that never moves, as wide, as deep and as high as the block, standing where it stands and turned as it is
 * turned. So the same description of a wall that stopped the old avatar stops the core's walker, gives it a top to
 * stand on, and hides it from the camera, with nothing said twice.
 *
 * <p>A block whose top slopes, a ramp, is a slab as steep as its top, a little thick, with nothing under it.
 *
 * <p>Only the blocks near a spot are handed over at a time: the core looks at every thing it has, each tick, and a
 * place may have tens of thousands.
 *
 * @param blocks the place's blocks, each named by where it comes in this list
 */
public record Blocks(List<Block> blocks) {

    /** How heavy a block is taken to be, in kilograms a cubic metre: it never moves, so it does not matter. */
    private static final double DENSE = 2_400;
    /** How thick a ramp's slab is, in centimetres. */
    private static final double THICK = 20;

    /** What a block is called among the core's things: by its place in the place's list. */
    public String name(final int index) {
        return "block " + index;
    }

    /**
     * The core's things for the blocks within {@code reach} of {@code feet}, on level ground and the Earth, the
     * tick to be taken next being {@code tick}.
     */
    public State near(final Spot feet, final double reach, final Tick tick) {
        final Map<String, Rigid> things = new TreeMap<>();
        final Map<String, Placed> resting = new TreeMap<>();
        for (int index = 0; index < blocks.size(); index++) {
            final Block block = blocks.get(index);
            final double off = Math.hypot(block.x() - feet.across(), block.z() - feet.along())
                    - Math.hypot(block.halfWidth(), block.halfDepth());
            if (off <= reach) {
                things.put(name(index), new Rigid(name(index), new Slab(box(block)), DENSE));
                resting.put(name(index), placed(block));
            }
        }
        // nothing in it moves or is checked, and nothing is looked over for having run into anything
        return new State(new Ground(), new Gravity(), tick, things, resting, Map.of(), Map.of(), Map.of(), Map.of(),
                Map.of(), Set.of(), true, 0);
    }

    /** The box a block is: as it stands, or the slab of its sloping top. */
    private Box box(final Block block) {
        return block.sloped()
                ? new Box(2 * block.halfWidth(), THICK, Math.hypot(2 * block.halfDepth(), block.top() - block.toe()))
                : new Box(2 * block.halfWidth(), block.top() - block.bottom(), 2 * block.halfDepth());
    }

    /** Where a block's box stands and how it is turned. */
    private Placed placed(final Block block) {
        final Turn round = new Turn(new Spot(0, 1, 0), Math.toRadians(block.yaw()));
        if (!block.sloped()) {
            return new Placed(new Spot(block.x(), (block.bottom() + block.top()) / 2, block.z()), round);
        }
        // its top rises from its back, low, to its front: tipped up about its own way across, then turned
        final double tilt = Math.atan2(block.top() - block.toe(), 2 * block.halfDepth());
        final Turn tipped = new Turn(new Spot(1, 0, 0), -tilt).then(round);
        final Spot under = tipped.turned(new Spot(0, -THICK / 2, 0));
        return new Placed(new Spot(block.x(), (block.top() + block.toe()) / 2, block.z()).plus(under), tipped);
    }
}
