package melons.innocent.road.mapping;

import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.tracing.Trace;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Lays every chain's line, each after the roads it leaves and joins, so that it starts from the lanes of the one and
 * runs into those of the other; many at once, where none waits on another. Where two roads each wait on the other, the
 * one whose start is laid goes first, and ends as near the other as the map has it.
 */
final class Weaving {

    private final Meetings meetings;
    private final Map<String, Line> lines = new LinkedHashMap<>();
    private final Map<String, End> starts = new HashMap<>();
    private final Map<String, End> finishes = new HashMap<>();
    private final List<Fork> forks = new ArrayList<>();
    /** Which of the stretches of the road it leaves each chain has changing for it. */
    private final Map<String, Integer> claims = new HashMap<>();
    private int named;

    Weaving(final List<Chain> chains) {
        this.meetings = new Meetings(chains);
        List<Chain> waiting = new ArrayList<>(chains);
        while (!waiting.isEmpty()) {
            final List<Chain> ready = ready(waiting);
            final List<Fitting.Tried> laid = ready.parallelStream().map(this::laid).toList();
            laid.forEach(this::woven);
            waiting = new ArrayList<>(waiting.stream().filter(chain -> !lines.containsKey(chain.name())).toList());
        }
        for (final Chain chain : chains) {
            if (!finishes.containsKey(chain.name())) {
                peeling(chain, false).ifPresentOrElse(peeling -> last(chain, peeling),
                        () -> finishes.put(chain.name(), new End.Free()));
            }
        }
    }

    /**
     * The end of a chain laid before the road it joins was: laid again to run into it, if no other leaves it or joins
     * it since; or else put beside where it was laid to end.
     */
    private void last(final Chain chain, final Peeling peeling) {
        if (forks.stream().anyMatch(fork -> fork.road().equals(chain.name())) || chain.main()) {
            final Trace real = chain.edge();
            final Pose end = lines.get(chain.name()).alignment().end();
            final double at = peeling.peeled(real, 0).at();
            final double beside = peeling.on().beside(new Trace.Place(end.x(), end.z()), at);
            final boolean alike = peeling.on().lanes(beside) == peeling.on().lanes(at);
            finishes.put(chain.name(), fork(chain, peeling, peeling.peeled(real, alike ? beside - at : 0)));
        } else {
            freed(chain);
            woven(laid(chain));
        }
    }

    /** What a chain has of the road it leaves given up, for it to be laid again. */
    private void freed(final Chain chain) {
        final List<Fork> own = forks.stream().filter(fork -> fork.gate().equals(starts.get(chain.name()))).toList();
        own.forEach(fork -> lines.get(fork.road()).unpin(fork.at()));
        forks.removeAll(own);
        if (claims.containsKey(chain.name())) {
            own.forEach(fork -> lines.get(fork.road()).release(claims.remove(chain.name())));
        }
    }

    /** Each chain's line, by its name. */
    Map<String, Line> lines() {
        return lines;
    }

    List<Fork> forks() {
        return forks;
    }

    End start(final Chain chain) {
        return starts.getOrDefault(chain.name(), new End.Placed(lines.get(chain.name()).alignment().start()));
    }

    End finish(final Chain chain) {
        return finishes.get(chain.name());
    }

    /**
     * The chains that wait on nothing; or the first whose start is laid, if there is none. If each begins at another
     * round and round, the longest that another only goes on as begins of itself, and that one runs into it.
     */
    private List<Chain> ready(final List<Chain> waiting) {
        final List<Chain> ready = waiting.stream().filter(chain -> laid(chain, true) && laid(chain, false)).toList();
        final Comparator<Chain> first = Comparator.comparing(Chain::main).thenComparing(Chain::length);
        if (!ready.isEmpty()) {
            return ready;
        }
        return List.of(waiting.stream().filter(chain -> laid(chain, true)).max(first).orElseGet(() -> {
            final Chain begins = waiting.stream().filter(chain -> meetings.at(chain, true).filter(meeting ->
                    meeting.where() == Meetings.Where.FINISH).isPresent()).max(first).orElseThrow();
            meetings.begins(begins);
            return begins;
        }));
    }

    private boolean laid(final Chain chain, final boolean starting) {
        return meetings.at(chain, starting).map(meeting -> lines.containsKey(meeting.on().name())).orElse(true);
    }

    private Fitting.Tried laid(final Chain chain) {
        return new Fitting(chain).laid(peeling(chain, true), peeling(chain, false));
    }

    /** How {@code chain} leaves a road where it starts, or joins one where it ends, if that one is laid. */
    private Optional<Peeling> peeling(final Chain chain, final boolean starting) {
        final int lanes = (starting ? chain.ways().getFirst() : chain.ways().getLast()).lanes();
        return meetings.at(chain, starting).filter(meeting -> lines.containsKey(meeting.on().name()))
                .map(meeting -> new Peeling(lines.get(meeting.on().name()), meeting, starting, lanes, chain.fine()
                        ? lanes : chain.mostly(Way::lanes), chain.fine() ? Fitting.SOON : Peeling.FAR));
    }

    /** A line laid, taken in: its forks put where it leaves and joins. */
    private void woven(final Fitting.Tried tried) {
        final Chain chain = tried.line().chain();
        if (tried.loose().start()) {
            starts.put(chain.name(), new End.Placed(tried.line().alignment().start()));
        }
        if (tried.loose().finish()) {
            finishes.put(chain.name(), new End.Free());
        }
        tried.start().ifPresent(peeled -> starts.put(chain.name(), fork(chain, peeling(chain, true).orElseThrow(),
                peeled)));
        tried.finish().ifPresent(peeled -> finishes.put(chain.name(), fork(chain, peeling(chain, false)
                .orElseThrow(), peeled)));
        tried.start().filter(peeled -> peeled.stretch() >= 0)
                .ifPresent(peeled -> claims.put(chain.name(), peeled.stretch()));
        lines.put(chain.name(), tried.line());
    }

    private End fork(final Chain chain, final Peeling peeling, final Peeling.Peeled peeled) {
        final Line on = peeling.on();
        if (peeled.stretch() >= 0) {
            on.claim(peeled.stretch(), peeled.at());
        }
        final Fork fork = new Fork("fork " + ++named, on.chain().name(), Math.min(peeled.at(),
                on.length() - 1), peeled.side());
        forks.add(fork);
        on.pin(fork.at());
        return fork.gate();
    }
}
