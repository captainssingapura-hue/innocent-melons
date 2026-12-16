package melons.innocent.core.scene;

import java.util.Optional;

/**
 * That a thing went from one parent to another.
 *
 * @param name the thing
 * @param from its parent before; nothing, where it stood in the world itself
 * @param to   its parent since; nothing, where it stands in the world itself
 */
public record Handed(String name, Optional<Path> from, Optional<Path> to) {
}
