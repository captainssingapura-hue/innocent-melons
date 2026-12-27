package melons.innocent.workspace.model;

import java.util.Optional;

/**
 * One window of a workspace.
 *
 * @param room  what is in it
 * @param stand where it stands; nothing, where that is for whoever shows it to say
 */
public record Framed(Room room, Optional<Stand> stand) {

    /** A window of {@code room}, wherever it is put. */
    public Framed(final Room room) {
        this(room, Optional.empty());
    }

    /** The same window with another {@code room} in it. */
    Framed of(final Room other) {
        return new Framed(other, stand);
    }
}
