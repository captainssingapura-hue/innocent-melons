package melons.innocent.grounds.works.earth;

import melons.innocent.grounds.core.Strip;
import melons.innocent.towers.core.Glue;

import java.util.List;

/**
 * An earthwork's surface: as it is stated, if it is. Else the undersides of all that it supports, one going on from
 * another, raised by as much as what is built is set into its groundwork, and with a verge all round.
 *
 * @param work  the earthwork
 * @param under the underside of each thing it supports
 */
record Bed(Earthwork work, List<Strip> under) {

    /** How far it goes beyond what it supports, every way, in centimetres. */
    private static final double VERGE = 50;

    Strip strip() {
        return work.surface().orElseGet(() -> joined().raised(new Glue().thick()).wider(VERGE));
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
