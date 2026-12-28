package melons.innocent.core.visibility;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * What finds, as an eye goes about over land, what the land hides from it. Rays are fired all round from the eye now
 * and then, on another thread, and what they find is used while the eye is near there and the land is drawn no lower
 * than it was; turning the eye needs none fired. While nothing is known, nothing is hidden. It is asked from one
 * thread, once a picture.
 */
public final class LandLidar implements AutoCloseable {

    /** The share of how far the eye may go from where rays were fired at which others are fired. */
    private static final double AGAIN = 0.4;

    private final double from;
    private final Executor beside;
    private final Optional<ExecutorService> own;
    private List<Columns> ground = List.of();
    private Optional<Rays> known = Optional.empty();
    private Optional<CompletableFuture<Rays>> finding = Optional.empty();
    /** The land come since the rays being fired now were begun. */
    private final List<Columns> since = new ArrayList<>();

    /** Land nearer than {@code from}, centimetres, stops no ray. */
    public LandLidar(final double from) {
        this(from, Executors.newSingleThreadExecutor(task -> {
            final Thread thread = new Thread(task, "lidar");
            thread.setDaemon(true);
            return thread;
        }));
    }

    private LandLidar(final double from, final ExecutorService own) {
        this.from = from;
        this.beside = own;
        this.own = Optional.of(own);
    }

    /** The same, its rays fired by {@code beside}. */
    LandLidar(final double from, final Executor beside) {
        this.from = from;
        this.beside = beside;
        this.own = Optional.empty();
    }

    /**
     * What is known to be hidden from {@code eye} by {@code now}, the land as it is drawn in this picture: pieces beside
     * each other with nothing left out between them. Nothing, where that is not known, or not yet.
     */
    public Optional<Rays> from(final Spot eye, final List<Columns> now) {
        changed(now);
        found();
        if (finding.isEmpty() && known.map(rays -> rays.off(eye) > AGAIN * Rays.REACH).orElse(true)) {
            final Scan scan = new Scan(eye, from, ground);
            since.clear();
            finding = Optional.of(CompletableFuture.supplyAsync(scan::rays, beside));
            found();
        }
        return known.filter(rays -> rays.holds(eye));
    }

    /** What was known let go, where land has come that is lower than it was taken to be. */
    private void changed(final List<Columns> now) {
        if (now.equals(ground)) {
            return;
        }
        final Set<Columns> were = Collections.newSetFromMap(new IdentityHashMap<>());
        were.addAll(ground);
        final List<Columns> come = now.stream().filter(piece -> !were.contains(piece)).toList();
        ground = List.copyOf(now);
        known = known.filter(rays -> come.stream().allMatch(rays::holds));
        if (finding.isPresent()) {
            since.addAll(come);
        }
    }

    /** The rays being fired taken, once they are done, if they hold for the land come meanwhile. */
    private void found() {
        if (finding.isPresent() && finding.get().isDone()) {
            known = Optional.of(finding.get().join()).filter(rays -> since.stream().allMatch(rays::holds)).or(
                    () -> known);
            finding = Optional.empty();
            since.clear();
        }
    }

    @Override
    public void close() {
        own.ifPresent(ExecutorService::shutdownNow);
    }
}
