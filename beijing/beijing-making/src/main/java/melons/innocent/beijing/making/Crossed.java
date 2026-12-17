package melons.innocent.beijing.making;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.survey.Part;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * A ring and the streets that cross it, each only for as far as its bridge takes: the rest of them meet other streets,
 * and there are no junctions yet. A street that passes over the ring and has the road to climb to it and come down
 * again does. One that has not is level, and the ring goes down under it. One that comes out on the ring, or begins
 * there, is left out.
 */
final class Crossed {

    /** How far from the ring a street goes that climbs over it, and one that need not. */
    private static final double CLIMBING = 30_000;
    private static final double LEVEL = 8_000;
    /** How much road it takes to climb, at least. */
    private static final double CLIMB = 16_000;
    /** How far from the ring's line a street's is, for it to be at it; and how often that is looked at. */
    private static final double AT = 600;
    private static final double EVERY = 500;

    private final Layout layout;
    private final Set<String> ring;
    private final List<Separation> crossings;
    private final Map<String, Part> parts = new LinkedHashMap<>();
    private final Set<String> level = new TreeSet<>();

    /** Out of {@code layout}, whose ring is its expressways; none of {@code but}. */
    Crossed(final Layout layout, final Set<String> but) {
        this.layout = layout;
        this.ring = layout.network().roads().stream().filter(road -> road.asked() instanceof CommonRoad.Expressway)
                .map(Road::name).collect(Collectors.toCollection(TreeSet::new));
        this.crossings = layout.network().separations().stream().filter(over -> ring.contains(over.upper())
                != ring.contains(over.lower()) && !(layout.network().road(street(over)).orElseThrow().asked()
                        instanceof CommonRoad.Slip)).toList();
        final List<Pose> round = ring.stream().flatMap(road -> along(layout.lines().get(road)).stream()).toList();
        crossings.stream().map(this::street).distinct().filter(street -> !but.contains(street)).forEach(street ->
                cut(street, round));
    }

    /** Them, each street no longer than it is made. */
    Network network() {
        final Network all = layout.network();
        final List<Road> roads = new ArrayList<>();
        ring.forEach(road -> roads.add(alone(all.road(road).orElseThrow())));
        parts.values().forEach(part -> roads.add(part.road()));
        return new Network(all.governed(), roads, List.of(), List.of(), crossings.stream().filter(over ->
                parts.containsKey(street(over))).map(over -> new Separation(over.name(), over.upper(), over.lower(),
                        new Given.Stated<>(over.near().or(0.0) - (ring.contains(over.upper()) ? 0
                                : parts.get(over.upper()).begins())), over.bridge())).toList(), List.of());
    }

    /** The ring's roads, by name. */
    Set<String> ring() {
        return ring;
    }

    /** The streets that pass over it on the level. */
    Set<String> level() {
        return level;
    }

    private String street(final Separation over) {
        return ring.contains(over.upper()) ? over.lower() : over.upper();
    }

    private void cut(final String street, final List<Pose> round) {
        final Alignment line = layout.lines().get(street);
        final double length = line.road().length();
        // one so short that it never comes to the line of either way is between the two, all of it
        double first = length;
        double last = 0;
        for (double s = 0; s <= length; s += EVERY) {
            final Pose at = line.at(s);
            if (round.stream().anyMatch(there -> Math.hypot(there.x() - at.x(), there.z() - at.z()) < AT)) {
                first = Math.min(first, s);
                last = s;
            }
        }
        final boolean over = crossings.stream().anyMatch(crossing -> crossing.upper().equals(street));
        if (first < AT && !over || length - last < AT && !over) {
            return;
        }
        final boolean climbs = over && first >= CLIMB && length - last >= CLIMB;
        if (over && !climbs) {
            level.add(street);
        }
        final double far = climbs ? CLIMBING : LEVEL;
        parts.put(street, new Part.Near(line).part(first - far, last + far));
    }

    /** A road of the ring with nothing leaving it or joining it. */
    private Road alone(final Road road) {
        return new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(), road.start(),
                road.finish(), road.sections(), List.of(), List.of());
    }

    private List<Pose> along(final Alignment line) {
        final List<Pose> along = new ArrayList<>();
        for (double s = 0; s < line.road().length(); s += EVERY) {
            along.add(line.at(s));
        }
        return along;
    }
}
