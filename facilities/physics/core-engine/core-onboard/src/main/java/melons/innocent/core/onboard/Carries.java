package melons.innocent.core.onboard;

import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Slung;
import melons.innocent.core.motion.Spot;

/**
 * What whoever flies by itself reckons with for what is on the hook.
 *
 * @param now how the aircraft goes, with that
 */
record Carries(Flight now) {

    /** Lower than this and not pulling, it stands, in metres. */
    private static final double STANDS = 0.1;
    /** Not off the ground after so long, it is too heavy, in seconds. */
    private static final double LONG = 40;
    /** How much room is left beside it once it is let go, in metres. */
    private static final double ROOM = 6;

    /** How far under the aircraft's own nought all of it is, in metres; nothing, with nothing on the hook. */
    double under() {
        return now.slung().filter(Slung::on).map(one -> one.under() - now.craft().middle().up() - one.hook().up())
                .orElse(0.0);
    }

    /** Whether it is to be let go as things are on {@code trip}: set down, too heavy, or nothing turns the rotors. */
    boolean lets(final Trip trip) {
        return now.slung().filter(Slung::on).map(one -> switch (trip.leg()) {
            case SETS -> one.high() < STANDS && !one.hangs(now.gravity());
            case RISES -> trip.since() > LONG && one.high() < STANDS;
            case GLIDES -> true;
            case GOES, COMES, CIRCLES, NEARS, STANDS -> false;
        }).orElse(false);
    }

    /** Where to come down then: beside it, clear of it. */
    Spot beside() {
        final Spot ahead = now.ahead();
        return now.nought().plus(new Spot(ahead.along(), 0, -ahead.across()).unit().times(2 * now.craft().reach()
                + ROOM));
    }

    /** What is seen of the land with it lying there, once it was let go. */
    Lookout on(final Lookout sees) {
        return now.slung().filter(one -> !one.on()).<Lookout>map(one -> new Lying(sees, one, now.craft().reach()))
                .orElse(sees);
    }

    /**
     * The land with a load lying on it.
     *
     * @param sees  the land
     * @param lies  the load
     * @param reach how far what is to come down beside it reaches
     */
    private record Lying(Lookout sees, Slung lies, double reach) implements Lookout {

        @Override
        public double tops(final Spot at) {
            return sees.tops(at);
        }

        @Override
        public boolean clear(final Spot at) {
            final Spot off = at.minus(lies.moves().at());
            return Math.hypot(off.across(), off.along()) > reach / 2 + lies.asks() && sees.clear(at);
        }
    }
}
