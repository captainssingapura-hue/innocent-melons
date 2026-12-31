package melons.innocent.grounds.stated;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.UnaryOperator;

/**
 * What passes between whoever states a land and the land that is walked: what is stated, one way; what the land is of
 * itself and what has come of it, the other. It outlives any one walk, so a land opened again is as it was last stated,
 * and another begins with nothing stated. From any thread.
 */
public final class Stating {

    private final AtomicReference<Stated> stated = new AtomicReference<>(new Stated());
    private final AtomicReference<Optional<Natural>> natural = new AtomicReference<>(Optional.empty());
    private final AtomicReference<Came> came = new AtomicReference<>(new Came());
    /** The name of the land what is stated is stated of; nothing, before there was one. */
    private String of;

    /** Of no land yet. */
    public Stating() {
        this("", new Stated());
    }

    /** {@code stated} stated of the land called {@code of} before it is open; of another, nothing. */
    public Stating(final String of, final Stated stated) {
        this.of = of;
        this.stated.set(stated);
    }

    /** What is stated now. */
    public Stated stated() {
        return stated.get();
    }

    /** What is stated changed by {@code change}. */
    public void state(final UnaryOperator<Stated> change) {
        stated.updateAndGet(change);
    }

    /** The land that is open, as it is of itself; nothing, while none is. */
    public Optional<Natural> natural() {
        return natural.get();
    }

    /** What has come of what is stated. */
    public Came came() {
        return came.get();
    }

    /** {@code land} open from now on: with nothing stated of it, unless it was the last one open. */
    synchronized void began(final Natural land) {
        if (!of.equals(land.name())) {
            stated.set(new Stated());
            of = land.name();
        }
        came.set(new Came());
        natural.set(Optional.of(land));
    }

    /** Told how it goes. */
    void told(final Came now) {
        came.set(now);
    }

    /** No land open. */
    void ended() {
        natural.set(Optional.empty());
        came.set(new Came());
    }
}
