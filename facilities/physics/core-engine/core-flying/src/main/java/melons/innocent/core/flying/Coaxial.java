package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Fan;

/**
 * Two large rotors on one shaft, one over the other, turned together opposite ways round. Both discs are tilted alike
 * to roll the aircraft and tip it. It is turned about by the one lifting harder and the other as much less, for the one
 * that lifts harder is held back harder by the air: which it is as long as the air goes down through them, less the
 * faster the aircraft goes, and the other way round where it comes up. So its rudders do what they can first.
 */
final class Coaxial implements Lifting {

    /** How much of what the upper one blows down comes down through the lower one, standing in the air and fast. */
    private static final double UNDER = 0.42;
    private static final double UNDER_FAST = 0.9;
    /** And of the lower one's through the upper. */
    private static final double OVER = 0.08;
    private static final double OVER_FAST = 0.7;
    /** How much of what both lift with one is let lift more than the other. */
    private static final double UNLIKE = 0.45;
    /** How little one may be the dearer to turn by, in newton metres for each newton, and still be gone by. */
    private static final double DEARER = 0.08;
    /** How much of what is still wanted is made up for in one step, and how much of what is not is let go again. */
    private static final double SOON = 0.5;
    private static final double FORGETS = 0.995;

    private final Craft craft;
    private final MovedBy.Stacked by;
    private final double pull;
    private final double thick;
    private final double high;
    private final LargeRotor upper;
    private final LargeRotor lower;
    private final Twins both;
    private Planes planes;

    /** As {@code spins} have them, so {@code high} over what is under it, the world pulling so; in air so {@code
     * thick}. */
    Coaxial(final Craft craft, final MovedBy.Stacked by, final List<Spin> spins, final double high,
            final double pull,
            final double thick) {
        this.craft = craft;
        this.by = by;
        this.planes = new Planes(by.fins(), thick);
        this.pull = pull;
        this.thick = thick;
        this.high = high;
        final double foot = high + craft.middle().up();
        this.upper = new LargeRotor(by.upper(), by.hub(), spins.getFirst(), foot + by.upper().fan().at().up(), thick);
        this.lower = new LargeRotor(by.lower(), by.hub(), spins.getLast(), foot + by.lower().fan().at().up(), thick);
        this.both = new Twins(upper, lower, by.upper().turns());
    }

    /** The same, knowing what the air does to it as {@code body} goes, lifting as it did. */
    Coaxial going(final Body body) {
        upper.going(body, 0);
        lower.going(body, 0);
        upper.going(body, over(body));
        lower.going(body, under(body));
        return this;
    }

    /** How fast the air comes down through the lower one for what the upper one blows down. */
    private double under(final Body body) {
        return from(upper, body, UNDER, UNDER_FAST);
    }

    /** And through the upper for the lower. */
    private double over(final Body body) {
        return from(lower, body, OVER, OVER_FAST);
    }

    private double from(final LargeRotor one, final Body body, final double still, final double fast) {
        final double goes = body.goes().length();
        final double blows = one.down(one.spin().lifts());
        return blows * (still + (fast - still) * goes / Math.max(1, goes + blows));
    }

    private double weighs() {
        return pull * craft.mass();
    }

    @Override
    public double thick() {
        return thick;
    }

    @Override
    public Leans leans(final Supply supply) {
        return both.leans(craft, supply);
    }

    @Override
    public List<Spin> spins() {
        return both.spins();
    }

    /** As far as both are tilted to hold against hanging off its middle, and against what the air does to its fins. */
    @Override
    public Spot balanced(final Body body) {
        return both.lifts() < weighs() / 4 ? new Spot(0, 1, 0) : upper.tilted(tilt(new Spot(0, 0, 0), body, upper.spin()
                .lifts(), lower.spin().lifts()));
    }

    @Override
    public Spot aside(final Body body) {
        return planes.pushes(body);
    }

    @Override
    public double most(final Body body, final Supply supply) {
        return both.governed().most(supply, high, weighs(), 2 * Math.min(upper.stalls(body), lower.stalls(body)));
    }

    /** How far both discs are to be tilted to turn the aircraft with {@code turns}, lifting so. */
    private Spot tilt(final Spot turns, final Body body, final double one, final double other) {
        final Fan top = upper.fan();
        final Fan under = lower.fan();
        final Spot others = top.at().cross(top.faces().times(one)).plus(under.at().cross(under.faces().times(other)))
                .plus(planes.turns(body)).plus(both.turns(upper)).plus(both.turns(lower));
        final Spot left = turns.minus(others).times(1 / (one * top.at().up() + other * under.at().up() + 2 * by.hub()
                .stiff()));
        return new Spot(left.across(), 0, left.along());
    }

    /**
     * How much harder the upper one is to lift than the lower, both lifting with {@code lifts}, for the aircraft to be
     * turned about with {@code turns}: from as much as it did, by how much dearer each comes to turn.
     */
    private double unlike(final double turns, final double lifts) {
        final double now = both.turns(upper).plus(both.turns(lower)).up();
        final double gains = upper.fan().way() * (upper.dearer() + lower.dearer()) / 2;
        final double more = SOON * (turns - now) * gains / (gains * gains + DEARER * DEARER);
        final double most = UNLIKE * lifts;
        return Math.clamp(FORGETS * (upper.spin().set() - lower.spin().set()) + more, -most, most);
    }

    @Override
    public double begun(final Body body, final Computer.Wants wants, final boolean stands, final double seconds) {
        final double lifts = both.comes(stands ? 0 : wants.lifts(), weighs(), seconds);
        final Spot turns = stands ? craft.steadied(body) : wants.turns();
        final Planes still = new Planes(by.fins(), thick);
        final double about = turns.up() - still.turns(body).up();
        planes = still.steered(body, about - both.turns(upper).plus(both.turns(lower)).up(), by.rudder());
        final double unlike = unlike(turns.up() - planes.turns(body).up(), lifts);
        final double one = upper.comes((lifts + unlike) / 2, weighs(), seconds);
        final double other = lower.comes((lifts - unlike) / 2, weighs(), seconds);
        final Spot tilt = wants.tilted(tilt(turns, body, one, other));
        final double fromUnder = over(body);
        final double fromOver = under(body);
        upper.told(body, one, tilt, fromUnder);
        lower.told(body, other, tilt, fromOver);
        return both.takes(stands);
    }

    @Override
    public void turned(final Body body, final double share, final double seconds) {
        planes.push(body);
        both.turned(body, share, seconds);
    }
}
