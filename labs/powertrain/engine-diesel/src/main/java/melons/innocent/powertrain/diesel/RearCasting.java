package melons.innocent.powertrain.diesel;

import melons.innocent.parts.core.Made;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.GearWheel;

/**
 * How what closes a diesel's gears in is cast, in centimetres, each length ahead from the block's rear face: behind the
 * block a deep case, on whose rear stands the bell its flywheel turns in and its gearbox is bolted to; and on that,
 * behind the head, a shallower one. Their walls go round as far from the gears as the plate's figures say.
 *
 * @param seam how far behind the block the shallower is hollow, and the deeper open to it above
 * @param deep how far the deeper is
 * @param rear how thick the deeper's rear is
 * @param back how thick the shallower's rear is, and what closes it ahead either side of the head
 * @param gap  half how wide they are open to each other
 * @param hole how far round the hole for the crank is
 * @param bell what its flywheel turns in
 * @param seat where its starter is bolted to it
 * @param made what they are made of
 */
public record RearCasting(double seam, double deep, double rear, double back, double gap, double hole, Bell bell,
                          Seat seat, Made made) {

    /**
     * Where its starter is bolted to it: a ring that stands ahead of the bell, and a pocket in the bell behind that for
     * the starter's small gear.
     *
     * @param at     where its middle is
     * @param round  how far round it is
     * @param hole   how far round the hole the starter's nose goes in is
     * @param face   how far ahead its face is
     * @param pocket the pocket: how far round, and how far ahead it ends
     */
    public record Seat(Spot at, double round, double hole, double face, Spot pocket) {
    }

    /**
     * What its flywheel turns in.
     *
     * @param bore   how far round it is inside
     * @param wall   how thick it is
     * @param to     how far behind the block it ends
     * @param flange what a gearbox is bolted to, at its end: how far round, and how thick
     * @param bolts  that flange's holes
     */
    public record Bell(double bore, double wall, double to, Spot flange, GearWheel.Holes bolts) {
    }
}
