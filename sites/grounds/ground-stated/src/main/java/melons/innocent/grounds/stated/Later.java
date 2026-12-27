package melons.innocent.grounds.stated;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;

/**
 * What is worked out of something said, on another thread, one at a time and always of what was said last: whatever was
 * said meanwhile and is not said any more is never worked out. Where it is dear, only once the same has been said for a
 * while, so that a slider dragged through a hundred figures asks for one of them. Asked from one thread, again and
 * again, and never waits.
 *
 * @param <K> what is said
 * @param <V> what is worked out of it
 */
final class Later<K, V> {

    private final Executor workers;
    private final Function<K, V> working;
    /** How long the same is to have been said, in seconds. */
    private final double still;
    private Optional<K> said = Optional.empty();
    private double since;
    private Optional<K> begun = Optional.empty();
    private Optional<CompletableFuture<V>> under = Optional.empty();

    /** Worked out by {@code working} on {@code workers}, once said for {@code still} seconds. */
    Later(final Executor workers, final Function<K, V> working, final double still) {
        this.workers = workers;
        this.working = working;
        this.still = still;
    }

    /**
     * {@code now} said, at so many seconds by any clock: what has been worked out since last asked, if anything has,
     * whether or not it is of what is said now.
     */
    Optional<V> asked(final K now, final double at) {
        if (!said.equals(Optional.of(now))) {
            said = Optional.of(now);
            since = at;
        }
        Optional<V> done = Optional.empty();
        if (under.isPresent() && under.get().isDone()) {
            // what went wrong while it was worked out goes wrong here
            done = Optional.of(under.get().join());
            under = Optional.empty();
        }
        if (under.isEmpty() && !begun.equals(said) && at - since >= still) {
            begun = said;
            under = Optional.of(CompletableFuture.supplyAsync(() -> working.apply(now), workers));
        }
        return done;
    }

    /** Whether what was said last is still to be worked out, or to be handed over. */
    boolean busy() {
        return under.isPresent() || !begun.equals(said);
    }
}
