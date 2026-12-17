package melons.innocent.road.mapping;

import melons.innocent.road.tracing.Trace;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Which road each road leaves or joins, by the places their stretches share: where a road goes on through, that one;
 * where none does, the one road all the others go on from, or the one they all come together as. A place only one road
 * ends at is where the expressways leave off for other roads.
 */
final class Meetings {

    /** Where along the road gone from or to a place is: between its ends, or at one. */
    enum Where {
        PAST, FINISH, START
    }

    /**
     * A road another leaves or joins.
     *
     * @param on    it
     * @param where where along it
     * @param place the place they share on the map
     */
    record Meeting(Chain on, Where where, Trace.Place place) {
    }

    /** An end of a chain at a place: whose, and whether it starts there. */
    private record Ending(Chain chain, boolean starting) {
    }

    private final Map<String, Chain> through = new HashMap<>();
    private final Map<String, List<Ending>> endings = new HashMap<>();
    /** Roads that begin of themselves where others leave off, by where that is: those run into them. */
    private final Map<String, Chain> begun = new HashMap<>();

    Meetings(final List<Chain> chains) {
        for (final Chain chain : chains) {
            for (int k = 1; k < chain.ways().size(); k++) {
                through.put(chain.ways().get(k).nodes().getFirst(), chain);
            }
            endings.computeIfAbsent(chain.first(), n -> new ArrayList<>()).add(new Ending(chain, true));
            endings.computeIfAbsent(chain.last(), n -> new ArrayList<>()).add(new Ending(chain, false));
        }
    }

    /**
     * What {@code chain} leaves where it starts, or joins where it ends; nothing, if no other is there, or if it is one
     * that turns sharply and it turns a corner there ({@link Corner}).
     */
    Optional<Meeting> at(final Chain chain, final boolean starting) {
        return met(chain, starting).filter(meeting -> !chain.fine() || !new Corner(chain, meeting.on(), starting)
                .turned());
    }

    /** Has {@code chain} begin of itself, and whatever ends there run into it. */
    void begins(final Chain chain) {
        begun.put(chain.first(), chain);
    }

    private Optional<Meeting> met(final Chain chain, final boolean starting) {
        final String node = starting ? chain.first() : chain.last();
        final Trace.Place place = starting ? chain.places().getFirst() : chain.places().getLast();
        if (begun.containsKey(node) && (begun.get(node) == chain || !starting)) {
            return begun.get(node) == chain && starting ? Optional.empty() : Optional.of(new Meeting(begun.get(node),
                    Where.START, place));
        }
        if (through.containsKey(node)) {
            return Optional.of(new Meeting(through.get(node), Where.PAST, place));
        }
        final List<Ending> there = endings.get(node);
        final List<Ending> in = there.stream().filter(ending -> !ending.starting()).toList();
        final List<Ending> out = there.stream().filter(Ending::starting).toList();
        final List<Ending> from = !in.isEmpty() && (in.size() == 1 || out.size() != 1) ? in : out;
        final Ending on = from.stream().max(Comparator.comparing((Ending e) -> e.chain().main())
                .thenComparing(e -> e.chain().street()).thenComparing(e -> e.chain().length())).orElseThrow();
        return there.size() < 2 || on.chain() == chain && on.starting() == starting ? Optional.empty()
                : Optional.of(new Meeting(on.chain(), on.starting() ? Where.START : Where.FINISH, place));
    }
}
