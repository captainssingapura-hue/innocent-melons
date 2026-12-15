package melons.innocent.singapore.making;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.spec.Arm;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Heights;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.tracing.Trace;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Where roads meet, by the places their stretches share: at one a road goes on through, a junction on that road; at one
 * none does, a junction level with each other; and a place only one road ends at is no junction, but where the
 * expressways leave off for other roads.
 */
final class Meetings {

    /** An end of a chain at a place: whose, and whether it starts there. */
    private record Ending(Chain chain, boolean starting) {

        String arm() {
            return chain.name() + (starting ? " out" : " in");
        }
    }

    private final Map<String, Chain> through = new HashMap<>();
    private final Map<String, List<Ending>> endings = new LinkedHashMap<>();
    private final Map<String, String> names = new LinkedHashMap<>();
    private final Map<String, Trace.Place> places = new HashMap<>();

    Meetings(final List<Chain> chains) {
        for (final Chain chain : chains) {
            for (int k = 1; k < chain.ways().size(); k++) {
                through.put(chain.ways().get(k).nodes().getFirst(), chain);
            }
            endings.computeIfAbsent(chain.first(), n -> new ArrayList<>()).add(new Ending(chain, true));
            endings.computeIfAbsent(chain.last(), n -> new ArrayList<>()).add(new Ending(chain, false));
            places.put(chain.first(), chain.places().getFirst());
            places.put(chain.last(), chain.places().getLast());
        }
        endings.forEach((node, ending) -> {
            if (through.containsKey(node) || ending.size() > 1) {
                names.put(node, "junction " + (names.size() + 1));
            }
        });
    }

    /** What an end of {@code chain} is at. */
    End end(final Chain chain, final boolean starting) {
        final String name = names.get(starting ? chain.first() : chain.last());
        return name == null ? new End.Free() : new End.Gate(name, new Ending(chain, starting).arm());
    }

    /** Whether another road goes on through where {@code chain} starts, or where it ends. */
    boolean touches(final Chain chain, final boolean starting) {
        return through.containsKey(starting ? chain.first() : chain.last());
    }

    /** The junctions, the roads' lines being {@code lines}, by their names. */
    List<Junction> junctions(final Map<String, Alignment> lines) {
        final List<Junction> junctions = new ArrayList<>();
        names.forEach((node, name) -> {
            final Trace.Place place = places.get(node);
            final Chain on = through.get(node);
            final Heights heights = on == null ? new Heights.Level(place.x(), place.z(), 0, new Given.Derived<>())
                    : new Heights.Through(on.name(), beside(lines.get(on.name()), place));
            junctions.add(new Junction(name, heights, endings.get(node).stream().map(ending -> arm(ending,
                    lines.get(ending.chain().name()))).toList()));
        });
        return junctions;
    }

    private Arm arm(final Ending ending, final Alignment line) {
        final double heading = ending.starting() ? line.start().heading() : line.end().heading() + 180;
        return new Arm(ending.arm(), (heading % 360 + 360) % 360);
    }

    /** How far along {@code line} it is nearest to {@code place}. */
    double beside(final Alignment line, final Trace.Place place) {
        final double length = line.road().length();
        double best = 0;
        for (double apart = 2_000; apart >= 1; apart /= 10) {
            final double from = apart == 2_000 ? 0 : Math.max(0, best - 12 * apart);
            final double to = apart == 2_000 ? length : Math.min(length, best + 12 * apart);
            double least = Double.POSITIVE_INFINITY;
            for (double s = from; s <= to; s += apart) {
                final Pose at = line.at(s);
                final double off = Math.hypot(at.x() - place.x(), at.z() - place.z());
                if (off < least) {
                    least = off;
                    best = s;
                }
            }
        }
        return best;
    }
}
