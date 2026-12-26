package melons.innocent.core.scene;

/**
 * A thing of the scene: its design, which it may share with others, and what it is attached to, which is its own.
 *
 * @param umbrella its design
 * @param attached what it is attached to, and where it is there
 */
public record Thing(Umbrella umbrella, Attached attached) {

    /** The same thing, attached otherwise. */
    Thing attached(final Attached other) {
        return new Thing(umbrella, other);
    }
}
