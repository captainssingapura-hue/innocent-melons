package melons.innocent.core.wing;

import melons.innocent.core.motion.Spot;

/**
 * One strip of a wing, a tail or a fin, in metres, from the aircraft's middle of mass, in the aircraft's own ways.
 *
 * @param at     where its quarter is, at its own middle
 * @param faces  which way it lifts, one long
 * @param ahead  which way its edge points, one long
 * @param area   how large it is
 * @param chord  how deep, from edge to edge
 * @param foil   what it is seen cut across
 * @param ends   how much less steeply the air comes at it for how hard the wing it is of lifts
 * @param behind whether it flies in what a wing ahead of it has pushed down
 * @param hinged what is hinged to it
 * @param washed which propeller blows over it, by number; less than nothing, none
 */
public record Strip(Spot at, Spot faces, Spot ahead, double area, double chord, Foil foil, double ends, boolean behind,
                    Hinged hinged, int washed) {

    /** Slower than this, in metres a second, the air does nothing to it. */
    private static final double STILL = 0.5;

    public Strip {
        if (!(area > 0 && chord > 0 && ends >= 0)) {
            throw new IllegalArgumentException("a strip has some size: " + area + ", " + chord);
        }
    }

    /**
     * What the air does to it: how hard it is pushed and turned, in the aircraft's own ways.
     *
     * @param pushed in newtons, at its quarter
     * @param turned in newton metres, by itself
     * @param lifts  how much of the first is the way it faces, as a share of how hard the air would push a plate
     */
    record Does(Spot pushed, Spot turned, double lifts) {
    }

    /** It going through the air as {@code goes}, that so {@code thick}, its control moved so far. */
    Does does(final Spot goes, final double thick, final double moved, final double near) {
        final double on = goes.dot(ahead);
        final double up = goes.dot(faces);
        final double fast = Math.hypot(on, up);
        if (fast < STILL) {
            return new Does(new Spot(0, 0, 0), new Spot(0, 0, 0), 0);
        }
        final Foil.Does does = foil.at(Math.atan2(-up, on), hinged.turned(moved), ends * near);
        final double hard = 0.5 * thick * fast * fast * area;
        final double lift = hard * does.lift() / fast;
        final double drag = hard * does.drag() / fast;
        // the lift square to the way it goes, the drag against it
        return new Does(faces.times(lift * on - drag * up).plus(ahead.times(-lift * up - drag * on)), ahead.cross(faces)
                .times(hard * chord * does.pitch()), does.lift());
    }

    /** How near it is to stalling, going through the air as {@code goes}: one, it does. */
    double nears(final Spot goes, final double moved) {
        return foil.nears(Math.atan2(-goes.dot(faces), goes.dot(ahead)), hinged.turned(moved), ends);
    }

    /** How hard its control all the way over turns the aircraft, for each newton a square metre of the air's push. */
    Spot gives() {
        final double steeper = (hinged.more() + hinged.less()) / 2;
        return at.cross(faces).times(area * foil.slope() / (1 + foil.slope() * ends) * steeper);
    }

    /** How hard it holds the aircraft back from turning about its own ways, for each radian a metre gone. */
    Spot damps() {
        final Spot arm = at.cross(faces);
        final double hard = area * foil.slope() / (1 + foil.slope() * ends);
        return new Spot(hard * arm.across() * arm.across(), hard * arm.up() * arm.up(), hard * arm.along() * arm
                .along());
    }
}
