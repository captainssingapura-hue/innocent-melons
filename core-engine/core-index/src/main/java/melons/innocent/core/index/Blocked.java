package melons.innocent.core.index;

import java.util.List;

/**
 * A thing covered from its parts, the composition any thing has unless it says its own: at each fineness, the cells
 * its parts touch, run together into as few blocks as a simple gathering gives.
 *
 * @param name  what it is called
 * @param parts the boxes round its parts, where they are
 */
public record Blocked(String name, List<Bounds> parts) implements Composed {

    public Blocked {
        parts = List.copyOf(parts);
    }

    @Override
    public List<Bounds> blocks(final double size) {
        return new Covering(parts, size).blocks();
    }
}
