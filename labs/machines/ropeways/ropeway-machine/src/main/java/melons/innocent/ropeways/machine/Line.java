package melons.innocent.ropeways.machine;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * A lift's line being laid out on a land: straight, seen from above, from its lower station's great wheel to its upper
 * one's, with a tower wherever the rope would otherwise bring a carrier too near the land. The rope leaves each station
 * as high over the station's ground as the lift boards at, hangs in a shallow curve from tower to tower, and a tower is
 * as tall as a usual span sags and as keeps what hangs from the rope clear over its own foot. Towers are first set a
 * usual way apart; then, wherever the rope between two still comes too near the land, another is set where it comes
 * nearest, until it comes too near nowhere. Between a station and its first tower the rope climbs from where carriers
 * are boarded, and is not asked to be clear. A line shorter than two stations and their first towers is refused.
 *
 * <p>Laying it out goes along the whole line again for every tower more, so it is done once for a line, and what comes
 * of it, {@link Held}, is what anything else goes by.
 *
 * @param lift the lift
 * @param ends its two wheels' middles on the ground
 * @param land the land under it
 */
record Line(Lift lift, Ends ends, Hillside land) {

    /** How far apart towers are set to begin with, and how far apart the rope is looked at. */
    private static final double APART = 7_000;
    private static final double LOOKED = 250;
    private static final int MOST = 60;
    /** How far outside a station its first tower stands. */
    private static final double OUTSIDE = 1_500;

    Line {
        if (ends.length() < 2 * (lift.station() + Math.max(OUTSIDE, 1.6 * (lift.clear() + lift.hangs()))) + 1_000) {
            throw new IllegalArgumentException("a line is longer than its two stations and their first towers");
        }
    }

    /** What holds the rope up, all along it. */
    Held held() {
        final double length = ends.length();
        // the first tower and the last stand just outside the stations, where the rope has climbed clear
        final double first = lift.station() + outside();
        final double last = length - lift.station() - outside();
        final List<Tower> all = new ArrayList<>(List.of(end(lift.station(), ends.lower())));
        final int spans = Math.max(1, (int) Math.round((last - first) / APART));
        for (int at = 0; at <= spans; at++) {
            all.add(tower(first + (last - first) * at / spans));
        }
        all.add(end(length - lift.station(), ends.upper()));
        for (int more = 0; more < MOST; more++) {
            final double where = nearest(new Held(all), first, last);
            if (where < 0) {
                break;
            }
            all.add(tower(where));
            all.sort(Comparator.comparingDouble(Tower::far));
        }
        return new Held(all);
    }

    /** Where along the line, from {@code first} to {@code last}, a carrier comes nearest the land; less than nothing,
     * where it is clear all the way. */
    private double nearest(final Held held, final double first, final double last) {
        double worst = 0;
        double where = -1;
        for (double far = first; far <= last; far += LOOKED) {
            final double lacking = ground(far).up() + lift.clear() + lift.hangs() - held.rope(far);
            if (lacking > worst + 1) {
                worst = lacking;
                where = far;
            }
        }
        return where;
    }

    /** Where a station ends: its rope is level all through it, at its own ground's height, whatever the land does. */
    private Tower end(final double far, final Spot wheel) {
        final Spot foot = ground(far);
        return new Tower(far, wheel.up() + lift.rope() - foot.up(), foot);
    }

    /** A tower holds the rope clear of the land, and by as much again as a usual span sags. */
    private Tower tower(final double far) {
        return new Tower(far, lift.clear() + lift.hangs() + Held.SAG * APART, ground(far));
    }

    /**
     * How far outside a station its first tower stands: far enough that the rope climbs to it no steeper than a
     * carrier may be drawn up, the taller the tower the further.
     */
    private double outside() {
        return Math.max(OUTSIDE, 1.6 * (lift.clear() + lift.hangs()));
    }

    /** The ground under the line so far along it. */
    private Spot ground(final double far) {
        final Spot at = ends.over(far);
        return new Spot(at.across(), land.high(at.across(), at.along()), at.along());
    }
}
