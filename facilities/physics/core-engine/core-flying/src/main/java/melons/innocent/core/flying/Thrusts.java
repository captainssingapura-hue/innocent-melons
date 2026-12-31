package melons.innocent.core.flying;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import melons.innocent.core.air.Blades;
import melons.innocent.core.air.Turned;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.wing.Airscrew;
import melons.innocent.core.wing.Flow;

/**
 * An airship's propellers while a tick is worked out: how hard each pulls, and which way those that swivel are to
 * point,
 * for how it is to be pushed and turned. Their blades can be turned to push back as well. By one thread.
 */
final class Thrusts {

    /** How quickly a propeller comes to pull as it is to, in seconds; to its speed, and runs down, a second. */
    private static final double COMES = 0.4;
    private static final double QUICKENS = 1.5;
    private static final double RUNS_DOWN = 0.25;
    private static final double STOPS = 1;
    /** How hard one pushes back at the most, of how hard it pulls; and how unlike each other those at its sides are. */
    private static final double BACK = 0.6;
    private static final double UNLIKE = 0.3;
    /**
     * The one at the tail points ahead once so much of the steering is the fins', and up from so much less down; only
     * pointing up no more than this does it pull ahead, or it would lift the tail with that.
     */
    private static final double AHEAD = 0.85;
    private static final double SWINGS = 0.25;
    private static final double LEVEL = 0.1;
    /** Told less than this, in newtons, those that swivel stay as they point. */
    private static final double LITTLE = 60;
    /** How much nearer the other way round has to be for one to push back, in radians. */
    private static final double NEARER = 1;
    /** How much more one takes than one with no losses of its own. */
    private static final double LOSES = 1.04;

    private final MovedBy.Floating by;
    private final List<Feathered> propellers;
    private final double each;
    private final double thick;
    private final double[] wanted = new double[4];
    private List<Spin> spins;
    private double front;
    private double rear;

    /** Those of {@code by}, as {@code spins} have them, with {@code each} so many watts for each engine. */
    Thrusts(final MovedBy.Floating by, final List<Spin> spins, final double each, final double thick) {
        this.by = by;
        this.propellers = by.propellers();
        this.spins = spins;
        this.each = each;
        this.thick = thick;
        this.front = by.front();
        this.rear = by.rear();
    }

    List<Spin> spins() {
        return spins;
    }

    /** How far those at its sides are to be turned up, and the one at its tail with its hind end down. */
    double front() {
        return front;
    }

    double rear() {
        return rear;
    }

    /** How they tip it as they pull now, beside what the one at its tail is there for, lifting that. */
    Spot tips() {
        final Fan sides = propellers.get(1).fan();
        final Fan tail = propellers.get(2).fan();
        return new Spot((spins.get(0).lifts() + spins.get(1).lifts()) * sides.at().cross(sides.faces()).across() + spins
                .get(2).lifts() * tail.at().up() * tail.faces().along(), 0, 0);
    }

    /** Nothing told: how many watts it takes. */
    double idle(final Flow flow) {
        Arrays.fill(wanted, 0);
        return taken(flow);
    }

    /** For it to be pushed with {@code push} and turned with {@code turns}, both its own ways: how many watts. */
    double told(final Flow flow, final Spot push, final Spot turns, final double flies) {
        final Fan sides = propellers.get(1).fan();
        final Fan tail = propellers.get(2).fan();
        final Fan beside = propellers.get(3).fan();
        // its tail pushed to either side first, then one of its sides pulled harder than the other
        final double aside = within(3, flow, turns.up() / beside.at().along(), each);
        final double left = turns.up() - beside.at().along() * aside;
        // pointing ahead, that turns it about; pointing up, it would roll it, and keeps it from that
        final double level = Math.max(0, sides.faces().along());
        final double unlike = Math.clamp((left * level - turns.along() * sides.faces().up()) / (2 *
                sides.at().across()), -UNLIKE * most(1), UNLIKE * most(1));
        // its tail lifted or pushed down, going slowly; ahead, going fast
        rear = Math.PI / 2 * Math.clamp((AHEAD - flies) / SWINGS, 0, 1);
        final double up = turns.across() / -tail.at().along();
        final double behind = within(2, flow, up * tail.faces().up() + (tail.faces().up() < LEVEL
                ? push.along() / 3 : 0), each
                - Math.min(each, takes(3, flow, aside)));
        final double ahead = push.along() - behind * tail.faces().along();
        final double over = push.up() - behind * tail.faces().up();
        pointed(ahead, over);
        final double pulls = (ahead * sides.faces().along() + over * sides.faces().up()) / 2;
        wanted[0] = within(0, flow, pulls + unlike, each);
        wanted[1] = within(1, flow, pulls - unlike, each);
        wanted[2] = behind;
        wanted[3] = aside;
        return taken(flow);
    }

    /**
     * Those at its sides to point the way they are to push, or, pushing back, straight away from it, where that is far
     * nearer to a way they can point.
     */
    private void pointed(final double ahead, final double up) {
        if (Math.hypot(ahead, up) < LITTLE) {
            return;
        }
        final double way = Math.atan2(up, ahead);
        final double other = way > 0 ? way - Math.PI : way + Math.PI;
        front = lacks(way) <= lacks(other) + NEARER ? held(way) : held(other);
    }

    private double held(final double way) {
        return Math.clamp(way, -by.sheet().down(), by.sheet().up());
    }

    private double lacks(final double way) {
        return Math.abs(way - held(way));
    }

    private double most(final int k) {
        final Feathered one = propellers.get(k);
        return blades(k, new Spot(0, 0, 0), 1, one.turns()).most();
    }

    private Turned blades(final int k, final Spot goes, final int way, final double turns) {
        final Fan fan = propellers.get(k).fan();
        return new Turned(new Blades(fan.reach(), fan.blade(), 0), thick, goes, fan.faces().times(way), turns);
    }

    /** As hard as the {@code k}th can pull, wanted to with {@code pulls}, on no more than {@code watts}. */
    private double within(final int k, final Flow flow, final double pulls, final double watts) {
        final int way = pulls < 0 ? -1 : 1;
        final double hard = Math.min(Math.abs(pulls), (pulls < 0 && k != 3 ? BACK : 1) * most(k));
        if (takes(k, flow, way * hard) <= watts) {
            return way * hard;
        }
        final Fan fan = propellers.get(k).fan();
        return way * Math.max(0, Math.min(hard, new Airscrew(new Blades(fan.reach(), fan.blade(), 0), fan.faces()
                .times(way), propellers.get(k).turns()).does(watts, there(k, flow), thick).pulls()));
    }

    private Spot there(final int k, final Flow flow) {
        return flow.goes().plus(flow.spins().cross(propellers.get(k).fan().at()));
    }

    private double takes(final int k, final Flow flow, final double pulls) {
        final double turns = propellers.get(k).turns();
        return Math.max(0, -LOSES * blades(k, there(k, flow), pulls < 0 ? -1 : 1, turns).lift(Math.abs(pulls)).wrung()
                * turns);
    }

    private double taken(final Flow flow) {
        double all = 0;
        for (int k = 0; k < wanted.length; k++) {
            all += takes(k, flow, wanted[k]);
        }
        return all;
    }

    /** How hard each pulls and which way, its own ways, given that {@code share} of what they take. */
    List<Spot> turned(final Flow flow, final double share, final double seconds) {
        final List<Spin> next = new ArrayList<>();
        final List<Spot> pulls = new ArrayList<>();
        for (int k = 0; k < wanted.length; k++) {
            final Spin was = spins.get(k);
            final Feathered one = propellers.get(k);
            final double to = share > 0 ? one.turns() : 0;
            final double comes = was.turns() + (to - was.turns()) * (to > 0 ? QUICKENS : RUNS_DOWN) * seconds;
            final double turns = to > 0 || comes > STOPS ? comes : 0;
            final double fast = turns / one.turns();
            final double pull = was.lifts() + (wanted[k] * share * fast * fast - was.lifts()) * Math.min(1, seconds
                    / COMES);
            next.add(new Spin(turns, was.round() + one.fan().way() * turns * seconds, pull));
            pulls.add(one.fan().faces().times(pull));
        }
        spins = List.copyOf(next);
        return pulls;
    }
}
