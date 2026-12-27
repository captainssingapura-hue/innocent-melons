package melons.innocent.grounds.stated;

import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * One part of a land: worked out away from the card and then put on it, while the land is walked. What it is of itself
 * is worked out once, when it is first wanted; what is left of that as the land is stated, each time that bears on it.
 * Until it has come, or come again, what was there before is; nothing, the first time. Switched off it is kept, and is
 * there again at once. On the card's thread.
 *
 * @param <R> what it is of itself
 * @param <K> what of what is stated it goes by
 * @param <P> it, ready to be put on the card
 */
final class Layer<R, K, P> implements AutoCloseable {

    private static final double SECOND = 1e9;

    /** What was worked out, of what, and how long that took. */
    private record Worked<K, P>(K of, P ready, double seconds) {
    }

    private final Later<K, Worked<K, P>> later;
    private final Function<P, Drawn> putting;
    /** What it is of itself, once that has been worked out, and how long it took. */
    private final AtomicReference<Optional<R>> own = new AtomicReference<>(Optional.empty());
    private final AtomicReference<Double> first = new AtomicReference<>(0.0);
    private Optional<Drawn> held = Optional.empty();
    private Optional<K> of = Optional.empty();
    private boolean wanted;
    private boolean asked;
    private double began;
    private double now;
    private double fitted;
    private double put;

    /**
     * One that is {@code itself}, of which {@code fitting} makes what is left as is stated, once that has been so for
     * {@code still} seconds, and {@code putting} puts it on the card.
     */
    Layer(final Executor workers, final Supplier<R> itself, final BiFunction<R, K, P> fitting,
          final Function<P, Drawn> putting, final double still) {
        this.putting = putting;
        this.later = new Later<>(workers, key -> {
            final long start = System.nanoTime();
            if (own.get().isEmpty()) {
                own.set(Optional.of(itself.get()));
                first.set((System.nanoTime() - start) / SECOND);
            }
            final long then = System.nanoTime();
            final P ready = fitting.apply(own.get().orElseThrow(), key);
            return new Worked<>(key, ready, (System.nanoTime() - then) / SECOND);
        }, still);
    }

    /** Looked after for a picture: whether it is {@code there}, going by {@code key}, at so many seconds. */
    void tended(final boolean there, final K key, final double at) {
        now = at;
        if (there && !asked) {
            asked = true;
            began = at;
        }
        wanted = there;
        if (!there) {
            return;
        }
        later.asked(key, at).ifPresent(worked -> {
            final long start = System.nanoTime();
            held.ifPresent(Drawn::close);
            held = Optional.empty();
            held = Optional.of(putting.apply(worked.ready()));
            of = Optional.of(worked.of());
            fitted = worked.seconds();
            put = (System.nanoTime() - start) / SECOND;
        });
    }

    /** It on the card, where it is wanted and has come. */
    Optional<Drawn> shown() {
        return wanted ? held : Optional.empty();
    }

    /** What it was last made by; nothing, where it is not there. */
    Optional<K> of() {
        return wanted ? of : Optional.empty();
    }

    /** Whether nothing of it is still to come. */
    boolean settled() {
        return !wanted || !later.busy();
    }

    /** How it goes with it, in a line. */
    String said() {
        if (!wanted) {
            return held.isPresent() ? "off; kept" : "off";
        }
        if (held.isEmpty()) {
            return String.format(Locale.ENGLISH, "being worked out, %.0f s so far", now - began);
        }
        return String.format(Locale.ENGLISH, "%s; worked out in %.1f s, last fitted in %.2f s, put in %.2f s%s",
                held.get().said(), first.get(), fitted, put, later.busy() ? "; being fitted" : "");
    }

    @Override
    public void close() {
        held.ifPresent(Drawn::close);
        held = Optional.empty();
    }
}
