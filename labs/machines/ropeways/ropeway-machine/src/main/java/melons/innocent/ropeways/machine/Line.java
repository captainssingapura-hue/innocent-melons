package melons.innocent.ropeways.machine;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleBinaryOperator;

/**
 * A lift's line on a land: straight, seen from above, from its lower station's great wheel to its upper one's, with a
 * tower wherever the rope would otherwise bring a carrier too near the land. The rope leaves each station as high over
 * the station's ground as the lift boards at, hangs in a shallow curve from tower to tower, and a tower is as tall as
 * a usual span sags and as
 * keeps what hangs from the rope clear over its own foot. Towers are first set a usual way apart; then, wherever the
 * rope between two still comes too near the land, another is set where it comes nearest, until it comes too near
 * nowhere. Between a station and its first tower the rope climbs from where carriers are boarded, and is not asked
 * to be clear. A line shorter than two stations and their first towers is refused.
 *
 * @param lift  the lift
 * @param lower its lower wheel's middle on the ground: across and along, in centimetres
 * @param upper its upper wheel's
 * @param land  how high the land is so far across and along
 */
public record Line(Lift lift, Spot lower, Spot upper, DoubleBinaryOperator land) {

    /** How far apart towers are set to begin with, how much of a span the rope sags in its middle, and how far apart
     * the rope is looked at. */
    private static final double APART = 7_000;
    private static final double SAG = 0.02;
    private static final double LOOKED = 250;
    private static final int MOST = 60;
    /** How far outside a station its first tower stands. */
    private static final double OUTSIDE = 1_500;

    /** A tower: how far along the line it stands, and how high over the land its rope is there. */
    public record Tower(double far, double high) {
    }

    public Line {
        if (Math.hypot(upper.across() - lower.across(), upper.along() - lower.along()) < 2 * (lift.station()
                + Math.max(OUTSIDE, 1.6 * (lift.clear() + lift.hangs()))) + 1_000) {
            throw new IllegalArgumentException("a line is longer than its two stations and their first towers");
        }
    }

    /** How long the line is over the ground, wheel to wheel. */
    public double length() {
        return Math.hypot(upper.across() - lower.across(), upper.along() - lower.along());
    }

    /** Which way it goes over the ground, as a unit. */
    public Spot goes() {
        return new Spot(upper.across() - lower.across(), 0, upper.along() - lower.along()).unit();
    }

    /** The ground under the line so far along it. */
    public Spot ground(final double far) {
        final Spot at = lower.plus(goes().times(far));
        return new Spot(at.across(), land.applyAsDouble(at.across(), at.along()), at.along());
    }

    /** What holds the rope up, in order: the lower station's end, each tower, the upper station's end. */
    public List<Tower> held() {
        final double length = length();
        // the first tower and the last stand just outside the stations, where the rope has climbed clear
        final double first = lift.station() + outside();
        final double last = length - lift.station() - outside();
        final List<Tower> all = new ArrayList<>(List.of(new Tower(lift.station(), lower.up() + lift.rope()
                - ground(lift.station()).up())));
        final int spans = Math.max(1, (int) Math.round((last - first) / APART));
        for (int at = 0; at <= spans; at++) {
            all.add(new Tower(first + (last - first) * at / spans, tall()));
        }
        // a station's rope is level all through it, at its own ground's height, whatever the land does under it
        all.add(new Tower(length - lift.station(), upper.up() + lift.rope() - ground(length - lift.station()).up()));
        for (int more = 0; more < MOST; more++) {
            double worst = 0;
            double where = -1;
            for (double far = first; far <= last; far += LOOKED) {
                final double short2 = ground(far).up() + lift.clear() + lift.hangs() - rope(all, far);
                if (short2 > worst + 1) {
                    worst = short2;
                    where = far;
                }
            }
            if (where < 0) {
                break;
            }
            final double at = where;
            all.add(new Tower(at, tall()));
            all.sort(java.util.Comparator.comparingDouble(Tower::far));
        }
        return all;
    }

    /**
     * How far outside a station its first tower stands: far enough that the rope climbs to it no steeper than a
     * carrier may be drawn up, the taller the tower the further.
     */
    private double outside() {
        return Math.max(OUTSIDE, 1.6 * (lift.clear() + lift.hangs()));
    }

    /** How high over its foot a tower holds the rope: clear of the land, and by as much again as a usual span sags. */
    private double tall() {
        return lift.clear() + lift.hangs() + SAG * APART;
    }

    /** The towers alone: what stands between the two stations. */
    public List<Tower> towers() {
        final List<Tower> held = held();
        return held.subList(1, held.size() - 1);
    }

    /** How high the rope is so far along the line, over the level heights are said from. */
    public double rope(final double far) {
        return rope(held(), far);
    }

    private double rope(final List<Tower> held, final double far) {
        if (far <= held.getFirst().far()) {
            return ground(Math.max(0, held.getFirst().far())).up() + held.getFirst().high();
        }
        for (int at = 1; at < held.size(); at++) {
            final Tower from = held.get(at - 1);
            final Tower to = held.get(at);
            if (far <= to.far()) {
                final double span = to.far() - from.far();
                final double share = span == 0 ? 0 : (far - from.far()) / span;
                final double low = ground(from.far()).up() + from.high();
                final double high = ground(to.far()).up() + to.high();
                return low + (high - low) * share - 4 * SAG * span * share * (1 - share);
            }
        }
        return ground(held.getLast().far()).up() + held.getLast().high();
    }
}
