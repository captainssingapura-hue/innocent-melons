package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.standard.Standards;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * What is wrong between the roads of a network as it is said, with nothing built and no land under it: what would have
 * to be decided by whoever builds it, which is not theirs to decide. What is wrong with each road by itself, and
 * whether one comes out where it joins another, {@link Checks} says.
 *
 * @param standards what they are built to
 */
public record Soundness(Standards standards) implements StatelessFunctionalObject {

    /** How much room there is between two roads, at least, for what keeps the one's traffic from the other's. */
    private static final double ROOM = 120;
    /** How little of it may be wanting and not be told of. */
    private static final double HAIR = 5;
    /** How near where a crossing is said to be the two go across each other. */
    private static final double ABOUT = 15_000;

    /** Everything wrong with {@code network}, nothing being wrong with what its pieces say of one another. */
    public List<Fault> faults(final Network network) {
        final Layout layout = new Layout(network, standards);
        final Set<Separation> there = new HashSet<>();
        final List<Fault> faults = new ArrayList<>();
        for (final Meeting meeting : unsettled(layout, there)) {
            if (meeting.across()) {
                faults.add(new Fault(Fault.Kind.UNSAID, meeting.road(), meeting.other(), meeting.from(), meeting.to(),
                        0, 0));
            } else {
                beside(network, meeting).ifPresent(near -> faults.add(new Fault(Fault.Kind.CLOSE, near.road(),
                        near.other(), near.from(), near.to(), near.nearest(), ROOM)));
            }
        }
        network.separations().stream().filter(over -> !there.contains(over)).forEach(over -> faults.add(new Fault(
                Fault.Kind.NOWHERE, over.upper(), over.lower(), over.near().or(0.0), over.near().or(0.0), 0, 0)));
        faults.addAll(new Stopping(layout).faults());
        faults.addAll(new Joining(layout).faults());
        return faults;
    }

    /** Where any two roads of {@code layout} have too little room between them: every place that is so. */
    public List<Meeting> close(final Layout layout) {
        return unsettled(layout, new HashSet<>()).stream().filter(meeting -> !meeting.across()).flatMap(meeting ->
                beside(layout.network(), meeting).stream()).toList();
    }

    /** Where two are near each other that are not to be, and none is said to be over; those said {@code there}. */
    private List<Meeting> unsettled(final Layout layout, final Set<Separation> there) {
        final Together together = new Together(layout);
        final List<Meeting> unsettled = new ArrayList<>();
        for (final Meeting meeting : new Meetings(layout, ROOM - HAIR).all()) {
            final List<Separation> said = meeting.across() || meeting.onto() ? layout.network().separations().stream()
                    .filter(over -> said(over, meeting)).toList() : List.of();
            there.addAll(said);
            if (!together.on(meeting)) {
                meeting.where(spot -> said.stream().noneMatch(over -> about(over, meeting, spot)))
                        .flatMap(together::but).ifPresent(unsettled::add);
            }
        }
        return unsettled;
    }

    /** Where in {@code meeting} the two are beside each other, and not the one in a tunnel and the other over it. */
    private Optional<Meeting> beside(final Network network, final Meeting meeting) {
        return meeting.where(spot -> spot.gap() < ROOM - HAIR && under(network, meeting.road(), spot.s())
                == under(network, meeting.other(), spot.t()));
    }

    private boolean under(final Network network, final String road, final double s) {
        return network.road(road).orElseThrow().carried().stream().anyMatch(stretch -> stretch.carrier()
                instanceof Carrier.Tunnel && s >= stretch.from() && s <= stretch.to());
    }

    /** Whether a place is about where {@code over} says: on from there they are to be as far apart as any two. */
    private boolean about(final Separation over, final Meeting meeting, final Meeting.Spot spot) {
        return over.near().stated().isEmpty() || Math.abs((over.upper().equals(meeting.road()) ? spot.s() : spot.t())
                - over.near().or(0.0)) < ABOUT;
    }

    /** Whether {@code over} is said of where the two roads go across each other there. */
    private boolean said(final Separation over, final Meeting meeting) {
        final boolean first = over.upper().equals(meeting.road()) && over.lower().equals(meeting.other());
        final boolean second = over.upper().equals(meeting.other()) && over.lower().equals(meeting.road());
        if (!first && !second || over.near().stated().isEmpty()) {
            return first || second;
        }
        final double near = over.near().or(0.0);
        return near > (first ? meeting.from() : meeting.otherFrom()) - ABOUT
                && near < (first ? meeting.to() : meeting.otherTo()) + ABOUT;
    }
}
