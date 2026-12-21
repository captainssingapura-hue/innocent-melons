package melons.innocent.grounds.works.under;

import melons.innocent.grounds.core.Strip;
import melons.innocent.towers.core.Glue;

import java.util.ArrayList;
import java.util.List;

/**
 * A groundwork's surface, where it is not stated: the undersides of all that it supports, one going on from another,
 * raised by as much as what is built is set into its groundwork, and with a verge beside it. An earthwork has a verge
 * at its ends as well; a bridge and a tunnel end where what they support does.
 *
 * @param work  the groundwork
 * @param under the underside of each thing it supports
 */
record Bed(Supporting work, List<Strip> under) {

    /** How far it goes beyond what it supports, in centimetres. */
    private static final double VERGE = 50;

    /** One; and of a tower as many as there are roads round it, each as far as it goes on from one thing to another. */
    Surfaces surfaces() {
        if (!(work instanceof SpiralTower)) {
            return new Surfaces(List.of(strip()));
        }
        final List<Strip> floors = new ArrayList<>();
        for (final Strip next : under) {
            if (!floors.isEmpty() && floors.getLast().goesOn(next)) {
                floors.add(floors.removeLast().then(next));
            } else {
                floors.add(next);
            }
        }
        return new Surfaces(floors.stream().map(this::built).toList());
    }

    Strip strip() {
        return switch (work) {
            case Earthwork earth -> earth.surface().orElseGet(() -> joined().raised(new Glue().thick()).wider(VERGE));
            case Formation area -> throw new IllegalArgumentException(area.name() + " is under an area, and no strip");
            case Bridge bridge -> built(joined());
            case BoxTunnel box -> built(joined());
            case RoundTunnel round -> built(joined());
            case SpiralTower tower -> surfaces().only();
        };
    }

    private Strip built(final Strip on) {
        return on.raised(new Glue().thick()).sideways(VERGE);
    }

    private Strip joined() {
        Strip all = under.getFirst();
        for (final Strip next : under.subList(1, under.size())) {
            if (!all.goesOn(next)) {
                throw new IllegalArgumentException("what " + work.name() + " supports does not go on one from another,"
                        + " so it has no surface from that and has to state one");
            }
            all = all.then(next);
        }
        return all;
    }
}
