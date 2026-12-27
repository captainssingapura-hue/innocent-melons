package melons.innocent.frame.diesel;

import melons.innocent.parts.core.Made;
import melons.innocent.vehiclelab.forms.Spot;

/**
 * How a diesel's head is cast, in centimetres, heights from its face up: a box as long as its block, its floor over the
 * fire thick, water inside it round the ports.
 *
 * @param half     half how wide it is
 * @param high     how high it is
 * @param walls    how thick its two sides are, and its two ends
 * @param fire     how thick its floor is
 * @param roof     how thick its top is
 * @param bolts    the wells its bolts stand in
 * @param guide    what is cast round a valve's guide: from how high, and how far round
 * @param injector where an injector goes down over each cylinder's middle
 * @param port     its ports
 * @param water    how high the places are that what its water goes out into is bolted to
 * @param made     what it is made of
 */
public record HeadCasting(double half, double high, Spot walls, double fire, double roof, Wells bolts, Spot guide,
                          Injector injector, Port port, double water, Made made) {

    /**
     * What its bolts go down: a hole, and over it a well open at its top, so a bolt's head is under it.
     *
     * @param hole  how far round a hole is
     * @param boss  how far round what is cast round it is
     * @param seat  how high a bolt's head sits
     * @param floor how thick what it sits on is
     * @param well  how far round a well is
     * @param wall  how thick what is round that is
     */
    public record Wells(double hole, double boss, double seat, double floor, double well, double wall) {
    }

    /**
     * Where an injector goes.
     *
     * @param nozzle how far round the hole through its floor is
     * @param bore   how far round it is over that
     * @param boss   how far round what is cast round it is
     * @param feed   where its fuel comes in to it through the head's side
     */
    public record Injector(double nozzle, double bore, double boss, Feed feed) {
    }

    /**
     * Where an injector's fuel comes in, over the inlets' ports.
     *
     * @param high how high it is
     * @param hole how far round
     * @param boss how far round what is cast round it is
     */
    public record Feed(double high, double hole, double boss) {
    }

    /**
     * A port, from over one valve round to its side of the head, beside the one from the valve next to it: between the
     * two bolts by its cylinder there is room for both, each tall and narrow.
     *
     * @param from how high it starts to bend
     * @param bend how far from the middle of its bend its middle is
     * @param wide how wide it is at the head's side, along the engine
     * @param high how high it is there
     * @param off  how far fore or aft of the cylinder's middle its middle is there
     * @param wall how thick its wall is
     */
    public record Port(double from, double bend, double wide, double high, double off, double wall) {
    }
}
