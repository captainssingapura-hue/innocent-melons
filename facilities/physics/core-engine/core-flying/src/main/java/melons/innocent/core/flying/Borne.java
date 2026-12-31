package melons.innocent.core.flying;

import melons.innocent.core.motion.Spot;

/**
 * What an aircraft's system knows of a load on its hook: what the hook feels, and how the load swings.
 *
 * @param pulls  how the rope pulls, for each kilogram of the aircraft
 * @param off    how far off under it the load is, level, in metres
 * @param swings how much faster than the aircraft it goes, level, in metres a second
 * @param stands whether it may stand on something yet
 */
record Borne(Spot pulls, Spot off, Spot swings, boolean stands) {

    /** How quickly the aircraft goes after its load, a second, so that it stops swinging. */
    private static final double AFTER = 0.55;
    /** To lift one that stands, how quickly it comes over that. */
    private static final double OVER = 0.25;
    /** And how hard at the most, in metres a second each second. */
    private static final double MOST = 2;
    /** Of what there is to lift with, so much at the most goes to lifting, so that something is left to steer with. */
    private static final double LEAVES = 0.96;
    /** Lower than this its load may stand on something yet, in metres. */
    private static final double CLEAR = 0.3;

    /** What of {@code all} is level. */
    private record Level(Spot all) {

        private Spot spot() {
            return new Spot(all.across(), 0, all.along());
        }
    }

    /** Nothing on it. */
    Borne() {
        this(new Spot(0, 0, 0), new Spot(0, 0, 0), new Spot(0, 0, 0), false);
    }

    /** {@code slung}, hanging under what goes as {@code now} says. */
    Borne(final Slung slung, final Flight now) {
        this(slung.pulls().times(1 / now.craft().mass()), new Level(slung.moves().at().minus(now.moves().at())).spot(),
                new Level(slung.moves().goes().minus(now.moves().goes())).spot(), slung.high() < CLEAR);
    }

    /**
     * How hard the aircraft is to be hurried for it. What hangs free is held up, and gone after till it no longer
     * swings; what stands is only held up while the aircraft is told to climb, which first comes over it.
     */
    Spot hurries(final boolean climbs) {
        final Spot after = swings.plus(stands && climbs ? off.times(OVER) : new Spot(0, 0, 0)).times(AFTER);
        final Spot eased = after.length() > MOST ? after.times(MOST / after.length()) : after;
        return stands ? eased.plus(new Spot(0, climbs ? -pulls.up() : 0, 0)) : eased.minus(pulls);
    }

    /** How much of what there is to lift with goes to that, at the most. */
    double leaves() {
        return pulls.up() < 0 ? LEAVES : 1;
    }
}
