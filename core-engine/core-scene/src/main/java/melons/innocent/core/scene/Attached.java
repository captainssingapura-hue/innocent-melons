package melons.innocent.core.scene;

import java.util.Optional;

/**
 * What a thing is attached to, and where it is in the frame of that: the one thing a scene keeps of where anything is.
 * Three ways of being attached are kept side by side, since a thing may be all three, and the nearest of them is its
 * parent: what holds it, else what it is on, else the space it is in. Attached in none of the three ways, it stands in
 * the world itself and is a root.
 *
 * @param held   what holds it fast, if anything does
 * @param on     what it stands on, if anything
 * @param in     the space it is in, if it is known to be in one
 * @param stands how its frame lies in its parent's, or in the world if it has none
 */
public record Attached(Optional<Path> held, Optional<Path> on, Optional<Path> in, Frame stands) {

    /** A root, standing so in the world. */
    public Attached(final Frame stands) {
        this(Optional.empty(), Optional.empty(), Optional.empty(), stands);
    }

    /** What its place is measured from; nothing, for a root. */
    public Optional<Path> parent() {
        return held.or(() -> on).or(() -> in);
    }

    /** Attached as it is, standing otherwise in the same frame. */
    Attached standing(final Frame other) {
        return new Attached(held, on, in, other);
    }

    /** Attached as it is but for whatever is the thing called {@code name} or a part of it. */
    Attached without(final String name) {
        return new Attached(held.filter(by -> !by.thing().equals(name)), on.filter(by -> !by.thing().equals(name)),
                in.filter(by -> !by.thing().equals(name)), stands);
    }
}
