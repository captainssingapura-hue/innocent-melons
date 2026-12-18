package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;

import java.util.List;

/**
 * A thing's own shape, in its own frame, as the blocks it is made of: exactly these, and nothing of it anywhere else.
 * Where {@link Boxes} may be more than the thing, this is the thing, for whoever goes on it, is stopped by it or looks
 * past it. So far a block is a box square to the thing's frame.
 */
public record Blocks(List<Bounds> all) implements Massed {

    public Blocks {
        all = List.copyOf(all);
    }

    @Override
    public List<Umbrella> solids() {
        return all.stream().<Umbrella>map(Plain::new).toList();
    }
}
