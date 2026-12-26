package melons.innocent.core.subworld;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.index.Covering;

import java.util.List;

/**
 * A sub-world said outright by its pieces: its blocks at any fineness are covered from them, as any thing's are
 * unless it says its own.
 *
 * @param name  what it is called
 * @param kind  what kind of sub-world it is
 * @param parts the boxes round its pieces, where they are
 */
public record Parted(String name, Leaf<?> kind, List<Bounds> parts) implements Inner {

    public Parted {
        parts = List.copyOf(parts);
    }

    @Override
    public List<Bounds> blocks(final double size) {
        return new Covering(parts, size).blocks();
    }
}
