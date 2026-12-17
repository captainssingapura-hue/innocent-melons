package melons.innocent.road.rising;

import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Forking;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.spec.Stretch;
import melons.innocent.road.standard.Standards;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Finds where one road passes over another and nothing says so: where the two lie over the same ground and are at no
 * fork of theirs. What carries each there tells which is over, where that is said: what is on a bridge is over what is
 * not, and what is in a tunnel under it; and where it is not, a road made for far more speed passes over one that cuts
 * across it. All else is left level, as streets are that meet.
 */
public final class Unsaid {

    /** How much ground two share at least, edge to edge, to lie over each other. */
    private static final double SHARED = 200;
    /** Two that turn from each other by less than this run along each other. */
    private static final double ALONG = StrictMath.sin(Math.toRadians(25));
    /** How far on along a road from where another lies over it that does so again. */
    private static final double ON = 5_000;
    /** How near a crossing that is said to be there is another that is the same. */
    private static final double SAME = 15_000;
    /** How near a place a bridge or a tunnel is, for it to be there. */
    private static final double THERE = 1_500;
    /** The same, for roads that run along each other. */
    private static final double BESIDE = 6_000;
    /** How much faster a road is, for it not to be cut across on the level. */
    private static final double FASTER = 1.4;
    private static final double SQUARE = 4_000;
    private static final double NOSE = 150;

    private final Network network;
    private final Standards standards;
    private final List<Sampled> roads = new ArrayList<>();
    private final Forking forking;
    private final Set<String> guessed = new HashSet<>();

    /** A place along a road: its middle, half as wide as it is, and the way it goes. */
    private record Place(Sampled road, double s, double x, double z, double half, double wayX, double wayZ) {

        long square(final int i, final int j) {
            return (long) Math.floor(x / SQUARE) + i << 32 ^ (long) Math.floor(z / SQUARE) + j & 0xFFFFFFFFL;
        }
    }

    /** Where two lie over the same ground: so far along each, and whether along each other, and the same way. */
    private record Meeting(Sampled one, double s, Sampled other, double t, double turned, boolean same) {

        boolean along() {
            return Math.abs(turned) < ALONG;
        }
    }

    public Unsaid(final Network network, final Standards standards) {
        this.network = network;
        this.standards = standards;
        final Layout layout = new Layout(network, standards);
        this.forking = new Forking(layout, NOSE);
        network.roads().forEach(road -> roads.add(new Sampled(layout.lines().get(road.name()),
                standards.rules(road.asked(), network.over(road)).orElseThrow(), 0)));
    }

    /** The network, with what it did not say. */
    public Network said() {
        final List<Separation> all = new ArrayList<>(network.separations());
        final List<Meeting> undecided = new ArrayList<>();
        meetings().values().forEach(meetings -> {
            double last = Double.NEGATIVE_INFINITY;
            boolean found = false;
            for (final Meeting meeting : meetings) {
                // wherever they lie over each other, for as long as they do, is one crossing
                found = found && meeting.s() - last < ON;
                last = meeting.s();
                if (found || known(meeting)) {
                    continue;
                }
                final Optional<Separation> over = over(meeting, all.size());
                over.ifPresent(all::add);
                found = over.isPresent();
                if (!found && !meeting.along()) {
                    undecided.add(meeting);
                }
            }
        });
        undecided.forEach(meeting -> again(meeting, all).ifPresent(all::add));
        return new Network(network.governed(), network.roads(), network.junctions(), network.forks(), all,
                network.landmarks());
    }

    /** The same, but for what it found to be over another where the two only touch. */
    public Network across() {
        final Set<Set<String>> across = new Soundness(standards).faults(network).stream().filter(fault -> fault.kind()
                == Fault.Kind.UNSAID).map(fault -> Set.of(fault.road(), fault.other())).collect(Collectors.toSet());
        final Network said = said();
        return new Network(said.governed(), said.roads(), said.junctions(), said.forks(), said.separations().stream()
                .filter(over -> network.separations().contains(over) || across.contains(Set.of(over.upper(),
                        over.lower()))).toList(), said.landmarks());
    }

    /** Two that cross once more, where nothing tells which is over: the same one, it is guessed, as is elsewhere. */
    private Optional<Separation> again(final Meeting meeting, final List<Separation> all) {
        final String one = meeting.one().name();
        final String other = meeting.other().name();
        if (all.stream().anyMatch(over -> over.upper().equals(one) && over.lower().equals(other)
                && Math.abs(over.near().or(0.0) - meeting.s()) < ON || over.upper().equals(other) && over.lower()
                        .equals(one) && Math.abs(over.near().or(0.0) - meeting.t()) < ON)) {
            return Optional.empty();
        }
        return all.stream().filter(over -> Set.of(over.upper(), over.lower()).equals(Set.of(one, other))).findFirst()
                .map(over -> {
                    guessed.add("found " + all.size());
                    return new Separation("found " + all.size(), over.upper(), over.lower(), new Given.Stated<>(
                            over.upper().equals(one) ? meeting.s() : meeting.t()), new Given.Derived<>());
                });
    }

    /** Which of the crossings it said were found with nothing at the very place to tell which road is over. */
    public Set<String> guessed() {
        return Set.copyOf(guessed);
    }

    /** Where any two lie over the same ground, in order along the first. */
    private Map<String, List<Meeting>> meetings() {
        final Map<Long, List<Place>> squares = new HashMap<>();
        final Map<String, List<Meeting>> meetings = new TreeMap<>();
        for (final Sampled road : roads) {
            final List<Place> along = new ArrayList<>();
            for (int k = 0; k < road.count(); k++) {
                final double[] middle = road.middle(road.at(k));
                final double heading = Math.toRadians(road.line().at(road.at(k)).heading());
                along.add(new Place(road, road.at(k), middle[0], middle[1], middle[2], StrictMath.sin(heading),
                        StrictMath.cos(heading)));
            }
            for (final Place place : along) {
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        squares.getOrDefault(place.square(i, j), List.of()).stream().filter(other -> over(place, other))
                                .forEach(other -> meetings.computeIfAbsent(road.name() + "/" + other.road().name(),
                                        name -> new ArrayList<>()).add(met(place, other)));
                    }
                }
            }
            along.forEach(place -> squares.computeIfAbsent(place.square(0, 0), square -> new ArrayList<>()).add(place));
        }
        meetings.values().forEach(some -> some.sort(Comparator.comparingDouble(Meeting::s)));
        return meetings;
    }

    private boolean over(final Place one, final Place other) {
        return Math.hypot(one.x() - other.x(), one.z() - other.z()) < one.half() + other.half() - SHARED
                && !forking.at(one.road().name(), one.s(), other.road().name(), other.s());
    }

    private Meeting met(final Place one, final Place other) {
        return new Meeting(one.road(), one.s(), other.road(), other.s(), one.wayX() * other.wayZ() - one.wayZ()
                * other.wayX(), one.wayX() * other.wayX() + one.wayZ() * other.wayZ() > 0);
    }

    /** Which of the two is over, if either is. */
    private Optional<Separation> over(final Meeting meeting, final int number) {
        if (meeting.along() && !meeting.same()) {
            // the two ways of one road, side by side
            return Optional.empty();
        }
        if (meeting.along() && level(meeting.one(), meeting.s(), BESIDE) == level(meeting.other(), meeting.t(),
                BESIDE)) {
            // two that go side by side over one thing, the one's bridge begun a little before the other's
            return Optional.empty();
        }
        final int one = level(meeting.one(), meeting.s(), THERE);
        final int other = level(meeting.other(), meeting.t(), THERE);
        double upper = one - other;
        final boolean guess = upper == 0;
        if (upper == 0 && one == 0 && !meeting.along()) {
            // a bridge that stops a little short of it
            upper = level(meeting.one(), meeting.s(), BESIDE) - level(meeting.other(), meeting.t(), BESIDE);
        }
        if (upper == 0 && one == 0 && !meeting.along()) {
            final double faster = meeting.one().speed() / meeting.other().speed();
            upper = faster > FASTER ? 1 : faster < 1 / FASTER ? -1 : 0;
        }
        if (upper == 0) {
            return Optional.empty();
        }
        if (guess) {
            guessed.add("found " + number);
        }
        return Optional.of(new Separation("found " + number, (upper > 0 ? meeting.one() : meeting.other()).name(),
                (upper > 0 ? meeting.other() : meeting.one()).name(), new Given.Stated<>(upper > 0 ? meeting.s()
                        : meeting.t()), new Given.Derived<>()));
    }

    /** What carries a road there, or within {@code near}: 1 a bridge, -1 a tunnel, 0 neither. */
    private int level(final Sampled road, final double s, final double near) {
        for (final Stretch stretch : road.line().road().road().carried()) {
            if (s > stretch.from() - near && s < stretch.to() + near) {
                return stretch.carrier() instanceof Carrier.Tunnel ? -1 : 1;
            }
        }
        return 0;
    }

    /** Whether it is said already which of the two is over there. */
    private boolean known(final Meeting meeting) {
        return network.separations().stream().anyMatch(said -> {
            final boolean one = said.upper().equals(meeting.one().name()) && said.lower().equals(meeting.other()
                    .name());
            final boolean other = said.upper().equals(meeting.other().name()) && said.lower().equals(meeting.one()
                    .name());
            // one that does not say where is said of wherever they cross
            return (one || other) && (said.near().stated().isEmpty() || Math.abs(said.near().or(0.0) - (one
                    ? meeting.s() : meeting.t())) < SAME);
        });
    }
}
