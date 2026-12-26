package melons.innocent.grounds.works.under;

import melons.innocent.grounds.core.Area;
import melons.innocent.grounds.core.Slant;
import melons.innocent.towers.core.Glue;

/**
 * A formation's surface, from the underside of what it supports: raised by as much as what is built is set into its
 * groundwork, and with a verge all round it. And what goes out from that.
 *
 * @param work  the formation
 * @param under the underside of what it supports
 */
record AreaBed(Formation work, Area under) {

    /** How far it goes beyond what it supports, in centimetres. */
    private static final double VERGE = 50;
    private static final double METRE = 100;

    Area surface() {
        return under.raised(new Glue().thick()).wider(VERGE);
    }

    /** How its side goes up, where it is dug in. */
    Slant dug() {
        return new Slant(work.dug().steep(), work.dug().out() * METRE);
    }

    /** And down, where it is banked up. */
    Slant banked() {
        return new Slant(-work.banked().steep(), work.banked().out() * METRE);
    }
}
