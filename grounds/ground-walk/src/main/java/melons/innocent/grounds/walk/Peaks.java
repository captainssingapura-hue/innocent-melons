package melons.innocent.grounds.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Summits;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * A land's peaks as an eye going about comes to know them, all of it worked out away from whoever draws. One
 * thread first finds the land's summits from its own height; then, several times a second, it looks all round from
 * where the eye is, the whole turn and not only the way the eye faces, for every summit over the height asked that
 * is not yet known, by a ray from the eye to a little over the summit. A summit that comes into sight is being
 * analysed from that moment: another thread asks what it is called, which takes as long as it takes and never less
 * than {@code ANALYSED} seconds, and once that is answered the summit is known and stays known, in memory, for as
 * long as this is open. What is drawn asks only what is known or being analysed now.
 */
public final class Peaks implements AutoCloseable {

    /** A summit's sign: what it says, whether it is still being analysed, and how long it has been, seconds. */
    public record Sign(Summits.Summit summit, Optional<Naming.Name> named, boolean analysing, double since) {
    }

    private record Known(long seen, Optional<Naming.Name> named, boolean analysing) {
    }

    /** The least a summit is analysed for, seconds, and how often the land is looked round, milliseconds. */
    private static final double ANALYSED = 1.6;
    private static final long LOOKED = 200;
    /** How far over a summit the ray to it ends, centimetres: its sign's place, not the rock. */
    private static final double OVER = 3_000;

    private final Relief relief;
    private final Naming naming;
    private final Sighting sighting;
    private final Map<Summits.Summit, Known> known = new ConcurrentHashMap<>();
    private final ScheduledExecutorService looking = Executors.newSingleThreadScheduledExecutor(task -> {
        final Thread thread = new Thread(task, "peaks looked for");
        thread.setDaemon(true);
        return thread;
    });
    private final ScheduledExecutorService asking = Executors.newSingleThreadScheduledExecutor(task -> {
        final Thread thread = new Thread(task, "peaks named");
        thread.setDaemon(true);
        return thread;
    });
    private volatile List<Summits.Summit> summits = List.of();
    private volatile Spot eye = new Spot(0, 0, 0);
    private volatile double over = Double.POSITIVE_INFINITY;

    public Peaks(final Relief relief, final Naming naming) {
        this.relief = relief;
        this.naming = naming;
        this.sighting = new Sighting(relief);
        looking.execute(() -> summits = new Summits(relief).all());
        looking.scheduleWithFixedDelay(this::looked, LOOKED, LOOKED, TimeUnit.MILLISECONDS);
    }

    /** Told where the eye is, and over what height, centimetres of the land's own, summits are looked for. */
    public void from(final Spot at, final double high) {
        eye = at;
        over = high;
    }

    /** One look all round: every summit high enough and not yet known that the eye has in sight is analysed. */
    void looked() {
        final Spot from = eye;
        for (final Summits.Summit summit : summits) {
            if (summit.high() >= over && !known.containsKey(summit) && sighting.clear(from, new Spot(
                    summit.across(), summit.high() + OVER, summit.along()))) {
                final long seen = System.nanoTime();
                known.put(summit, new Known(seen, Optional.empty(), true));
                asking.execute(() -> {
                    final Optional<Naming.Name> named = naming.of(summit);
                    final long left = (long) (ANALYSED * 1e9) - (System.nanoTime() - seen);
                    asking.schedule(() -> known.put(summit, new Known(seen, named, false)), Math.max(0, left),
                            TimeUnit.NANOSECONDS);
                });
            }
        }
    }

    /** The summits found on the land so far: none until they have been looked for. */
    public List<Summits.Summit> summits() {
        return summits;
    }

    /** The signs to show now: every summit over the height asked that is known or being analysed, highest first. */
    public List<Sign> signs() {
        final List<Sign> all = new ArrayList<>();
        final long now = System.nanoTime();
        for (final Summits.Summit summit : summits) {
            final Known one = known.get(summit);
            if (one != null && summit.high() >= over) {
                all.add(new Sign(summit, one.named(), one.analysing(), (now - one.seen()) / 1e9));
            }
        }
        return all;
    }

    @Override
    public void close() {
        looking.shutdownNow();
        asking.shutdownNow();
    }
}
