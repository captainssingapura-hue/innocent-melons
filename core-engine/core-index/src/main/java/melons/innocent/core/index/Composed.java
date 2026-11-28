package melons.innocent.core.index;

import java.util.List;

/**
 * A thing as the index sees it: at each fineness, a simple composition of blocks standing for it, which the index
 * answers questions of that fineness from. A composition must cover the thing, so nothing that touches the thing is
 * missed, and a coarser one must cover a finer one; it may take up more than the thing does. A thing may say its own
 * compositions; one that does not is covered from its parts by {@link Blocked}.
 */
public interface Composed {

    /** What it is called. */
    String name();

    /** The blocks standing for it where cells are {@code size} across, in centimetres. */
    List<Bounds> blocks(double size);
}
