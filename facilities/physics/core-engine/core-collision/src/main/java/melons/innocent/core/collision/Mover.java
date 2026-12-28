package melons.innocent.core.collision;

/**
 * A thing that goes about by itself, as its own engine would have it go this tick: that engine's proposal, made as if
 * nothing were in its way.
 *
 * @param body    what it fills
 * @param way     the way it would go
 * @param seconds how long the tick is
 */
public record Mover(Body body, Way way, double seconds) {

    public Mover {
        if (!(seconds > 0)) {
            throw new IllegalArgumentException("a tick takes some time: " + seconds);
        }
    }
}
