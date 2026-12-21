package melons.innocent.glm.rider;

import com.example.fxsuite.life.body.Dof;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.life.body.Reach;
import com.example.fxsuite.life.body.Rig;

import java.util.ArrayList;
import java.util.List;

/**
 * A figure seated: sat where a seat's point is, under its sitting bones; its hands brought to what they hold and the
 * balls of its feet to what they rest on, as its {@link Places} say; its pelvis tipped, its spine bent and its head
 * lifted to look ahead, each joint kept as near as it may be to how it is held easily ({@link Ease}), and no further
 * than it turns. Of the many ways to sit so, the easiest: every joint turned at once, by small steps, each the
 * least-squares best for every reach at once, a miss weighed against how far each joint is from easy (damped
 * Gauss-Newton), as an arm reaches ({@link Reach}); but the figure hanging from where it sits, not standing on the
 * ground. So how it sits is the seat's: astride a motorcycle, tucked down where the bars are low and ahead, upright
 * where they are high and near. The same solver for any seat: a car's or a chair's is another set of places.
 */
public final class Seated {

    private static final int STEPS = 120;
    private static final double NUDGE = 0.5;
    private static final double LONGEST = 15;
    private static final double STILL = 0.02;
    private static final double DAMPED = 1e-4;
    /** How much more freely its arms turn to hold the grips than an arm reaching does ({@link Reach#arm}). */
    private static final double SUPPLE = 0.3;
    /** How near every reach must come, cm, for its feet to be kept levelled so firmly. */
    private static final double CLOSE = 0.5;

    private final Goals goals = new Goals();
    private final Ease ease;
    /** How firmly it is asked to keep its feet level, the firmest first, at the last not at all. */
    private final double[] flats = {0.3, 0.1, 0.03, 0.01, 0};

    /** A figure seated astride. */
    public Seated() {
        this(new Ease());
    }

    /** A figure seated as easily as {@code ease} says it is held. */
    public Seated(final Ease ease) {
        this.ease = ease;
    }

    /** How a figure sits, {@code seating} putting it on the seat, reaching where {@code places} says. */
    public Sitting sat(final Seating seating, final Places places) {
        return sat(seating, places, 0);
    }

    /**
     * The same, the figure in boots or other footwear, resting each foot through {@code under} cm under its skin, in
     * the papers' figure's. Its feet as near level as it can keep them and still reach: asked to keep them level
     * firmly first, and less and less as long as that makes it miss a reach by more than {@link #CLOSE}; not at all,
     * at the last, the reaches before all. Every try begun from how it is held easily.
     */
    public Sitting sat(final Seating seating, final Places places, final double under) {
        return sat(seating, places, under, start(ways()));
    }

    /**
     * The same, begun not from how it is held easily but from how it sat {@code before}: where the places have moved
     * a little since, it keeps to the same way of holding them, where sat afresh it may find another (near full lock
     * the far hand may be found turned the other way round its grip). It costs as much as sitting afresh.
     */
    public Sitting resat(final Sitting before, final Seating seating, final Places places, final double under) {
        return sat(seating, places, under, before.pose());
    }

    private Sitting sat(final Seating seating, final Places places, final double under, final Pose from) {
        final List<Goals.Goal> asked = goals.of(seating, places, under);
        Sitting best = null;
        for (final double flat : flats) {
            best = sat(seating, asked, flat, from);
            if (best.worst() < CLOSE) {
                return best;
            }
        }
        return best;
    }

    /** How it sits, {@code seating} putting it on the seat, reaching as {@code asked}, its feet levelled as asked. */
    private Sitting sat(final Seating seating, final List<Goals.Goal> asked, final double flat, final Pose from) {
        final List<Reach.Way> ways = ways();
        Pose p = from;
        for (int step = 0; step < STEPS; step++) {
            final double[] miss = goals.misses(asked, seating.rig(p), flat);
            final int n = ways.size();
            final double[][] j = new double[n][];
            for (int k = 0; k < n; k++) {
                final Reach.Way w = ways.get(k);
                final double v = p.get(w.part(), w.dof());
                final double h = v + NUDGE <= w.dof().max() ? NUDGE : -NUDGE;
                final double[] moved = goals.misses(asked, seating.rig(p.with(w.part(), w.dof(), v + h)), flat);
                j[k] = new double[miss.length];
                for (int r = 0; r < miss.length; r++) {
                    j[k][r] = (miss[r] - moved[r]) / h;
                }
            }
            final double[] d = new Normal().solved(normal(ways, j), along(ways, p, j, miss));
            Pose next = p;
            double most = 0;
            for (int k = 0; k < n; k++) {
                final Reach.Way w = ways.get(k);
                final double turn = Math.clamp(d[k], -LONGEST, LONGEST);
                next = next.with(w.part(), w.dof(), p.get(w.part(), w.dof()) + turn);
                most = Math.max(most, Math.abs(turn));
            }
            p = next;
            if (most < STILL) {
                break;
            }
        }
        final Rig rig = seating.rig(p);
        return new Sitting(p, rig, goals.reached(asked, rig, seating));
    }

    /** The normal equations' matrix: how each pair of ways moves the misses together, and what each costs. */
    private double[][] normal(final List<Reach.Way> ways, final double[][] j) {
        final int n = ways.size();
        final double[][] a = new double[n][n];
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                a[r][c] = dot(j[r], j[c]);
            }
            a[r][r] += ways.get(r).cost() + DAMPED;
        }
        return a;
    }

    /** The normal equations' other side: how far each way would close the misses, and bring it back toward easy. */
    private double[] along(final List<Reach.Way> ways, final Pose p, final double[][] j, final double[] miss) {
        final double[] b = new double[ways.size()];
        for (int r = 0; r < b.length; r++) {
            final Reach.Way w = ways.get(r);
            b[r] = dot(j[r], miss) + w.cost() * (w.easy() - p.get(w.part(), w.dof()));
        }
        return b;
    }

    private double dot(final double[] a, final double[] b) {
        double sum = 0;
        for (int i = 0; i < a.length; i++) {
            sum += a[i] * b[i];
        }
        return sum;
    }

    /** At rest, but each way it reaches by held as it is easily: where it begins. */
    private Pose start(final List<Reach.Way> ways) {
        Pose p = Pose.REST;
        for (final Reach.Way w : ways) {
            p = p.with(w.part(), w.dof(), w.easy());
        }
        return p;
    }

    /** Every way it turns to sit and reach: pelvis, spine, neck, each leg, each arm, its twist and its wrist. */
    private List<Reach.Way> ways() {
        final List<Reach.Way> ways = new ArrayList<>(List.of(new Reach.Way(Part.PELVIS, Dof.TILT, 0, 0.01),
                new Reach.Way(Part.ABDOMEN, Dof.SPINE_BEND, 0, 0.01), new Reach.Way(Part.CHEST, Dof.SPINE_BEND, 0,
                        0.01), new Reach.Way(Part.ABDOMEN, Dof.SPINE_SIDE, 0, 0.05),
                new Reach.Way(Part.CHEST, Dof.SPINE_TWIST, 0, 0.05), new Reach.Way(Part.NECK, Dof.NECK_BEND, 0, 0.01),
                new Reach.Way(Part.HEAD, Dof.NECK_BEND, 0, 0.01)));
        for (final int side : List.of(1, -1)) {
            final Part thigh = side > 0 ? Part.RIGHT_THIGH : Part.LEFT_THIGH;
            final Part shin = side > 0 ? Part.RIGHT_SHIN : Part.LEFT_SHIN;
            final Part foot = side > 0 ? Part.RIGHT_FOOT : Part.LEFT_FOOT;
            ways.addAll(List.of(new Reach.Way(thigh, Dof.HIP_FORWARD, ease.hip(), 0.001),
                    new Reach.Way(thigh, Dof.HIP_SIDEWAYS, ease.spread(), 0.002),
                    new Reach.Way(thigh, Dof.HIP_ROTATION, 0, 0.003), new Reach.Way(shin, Dof.KNEE, ease.knee(), 0.001),
                    new Reach.Way(foot, Dof.ANKLE, 0, 0.003)));
            ways.addAll(Reach.arm(side, ease.arm(), ease.armOut(), ease.elbow()).stream().map(w -> new Reach.Way(
                    w.part(), w.dof(), w.easy(), w.cost() * SUPPLE)).toList());
            final Part fore = side > 0 ? Part.RIGHT_FOREARM : Part.LEFT_FOREARM;
            final Part hand = side > 0 ? Part.RIGHT_HAND : Part.LEFT_HAND;
            ways.addAll(List.of(new Reach.Way(fore, Dof.FOREARM_TWIST, Pose.REST.get(fore, Dof.FOREARM_TWIST), 0.002),
                    new Reach.Way(hand, Dof.WRIST_BEND, 0, 0.003), new Reach.Way(hand, Dof.WRIST_SIDE, 0, 0.005)));
        }
        return ways;
    }
}
