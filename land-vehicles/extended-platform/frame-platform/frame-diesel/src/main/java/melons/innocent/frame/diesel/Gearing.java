package melons.innocent.frame.diesel;

import melons.innocent.vehiclelab.forms.Meshing;
import melons.innocent.vehiclelab.forms.Spot;
import melons.innocent.vehiclelab.forms.Toothed;

/**
 * A row of teeth in its place: where its middle line is, how fast it turns, and how far round its teeth are with the
 * crank at rest, so that they go between those of the one it is turned by.
 *
 * @param at    where its middle line is, across and up
 * @param teeth how many teeth it has
 * @param cut   how they are cut
 * @param turns how often it turns for each turn of the crank, less than nought the other way
 * @param phase how far round from across toward up a tooth's middle is, at the block's rear face
 */
record Gearing(Spot at, int teeth, GearFigures.Cut cut, double turns, double phase) {

    /** One of {@code count} teeth at {@code place}, turned by this one, its teeth between this one's. */
    Gearing turning(final Spot place, final int count) {
        final double way = Math.atan2(place.v() - at.v(), place.u() - at.u());
        final double share = (double) teeth / count;
        return new Gearing(place, count, cut, -turns * share, new Meshing(teeth, phase).with(way, count).turned());
    }

    /** Another on the same piece as this one, of {@code count} teeth cut as {@code other}. */
    Gearing with(final int count, final GearFigures.Cut other) {
        return new Gearing(at, count, other, turns, Math.PI / 2);
    }

    /** Its teeth, {@code slack} thinner than their share, on a rim {@code thick}, {@code round} flat sides inside. */
    Toothed toothed(final double slack, final double thick, final int round) {
        final double root = new Toothed(teeth, cut.module(), 0, slack, cut.module(), round).root();
        return new Toothed(teeth, cut.module(), Math.signum(turns) * cut.lean(), slack, root - thick, round);
    }
}
