package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;

/**
 * Two large rotors, one behind the other, turned together opposite ways round. What the aircraft is to be lifted with
 * is shared between them so as to tip it as it is to be, and their discs are tilted aside, together to roll it and each
 * its own way to turn it about. Each blows down on the other as far as it reaches over it, and the one that goes behind
 * has all the other left in the air.
 */
final class Tandem implements Lifting {

    /** How much of what goes down behind a rotor going along comes down through one that follows it. */
    private static final double FOLLOWS = 1.3;
    /** How hard each is taken to lift at the least, of all the aircraft weighs, in telling how far to tilt it. */
    private static final double LEAST = 0.1;

    private final Craft craft;
    private final MovedBy.Paired by;
    private final Planes planes;
    private final double pull;
    private final double thick;
    private final double high;
    private final LargeRotor front;
    private final LargeRotor rear;
    private final Twins both;

    /** As {@code spins} have them, so {@code high} over what is under it, the world pulling so; in air so {@code
     * thick}. */
    Tandem(final Craft craft, final MovedBy.Paired by, final List<Spin> spins, final double high, final double pull,
            final double thick) {
        this.craft = craft;
        this.by = by;
        this.planes = new Planes(by.fins(), thick);
        this.pull = pull;
        this.thick = thick;
        this.high = high;
        final double foot = high + craft.middle().up();
        this.front = new LargeRotor(by.front(), by.hub(), spins.getFirst(), foot + by.front().fan().at().up(), thick);
        this.rear = new LargeRotor(by.rear(), by.hub(), spins.getLast(), foot + by.rear().fan().at().up(), thick);
        this.both = new Twins(front, rear, by.front().turns());
    }

    /** The same, knowing what the air does to it as {@code body} goes, lifting as it did. */
    Tandem going(final Body body) {
        front.going(body, 0);
        rear.going(body, 0);
        front.going(body, from(rear, front, body));
        rear.going(body, from(front, rear, body));
        return this;
    }

    /** How fast the air comes down through {@code to} for what {@code one} blows down. */
    private double from(final LargeRotor one, final LargeRotor to, final Body body) {
        final Spot apart = body.way(to.fan().at().minus(one.fan().at())).unit();
        final Spot goes = body.goes();
        final double follows = goes.length() < 0.1 ? 0 : Math.max(0, -apart.dot(goes.unit()));
        final double blows = one.down(one.spin().lifts());
        final double left = goes.length() / Math.max(1, goes.length() + blows);
        return blows * (over() / 2 * (1 - left) + FOLLOWS * follows * follows * left);
    }

    /** How much of the ring one goes round in is under or over the other's. */
    private double over() {
        final double far = by.front().fan().at().minus(by.rear().fan().at()).length() / (by.front().fan().reach() + by
                .rear().fan().reach());
        return far >= 1 ? 0 : 2 / Math.PI * (Math.acos(far) - far * Math.sqrt(1 - far * far));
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

    /** The way both together lift: ahead of its own way up, as their shafts lean. */
    @Override
    public Spot balanced(final Body body) {
        if (both.lifts() < weighs() / 4) {
            return new Spot(0, 1, 0);
        }
        final Shares shares = shares(new Spot(0, 0, 0), body, both.lifts());
        return shares.front().tilted().plus(shares.rear().tilted()).unit();
    }

    @Override
    public Spot aside(final Body body) {
        return planes.pushes(body);
    }

    /** As hard as they can and still keep it level: the one that has more to lift comes to its most first. */
    @Override
    public double most(final Body body, final Supply supply) {
        final double share = -tips(rear) / (tips(front) - tips(rear));
        return both.governed().most(supply, high, weighs(), Math.min(front.stalls(body) / share, rear.stalls(body) / (1
                - share)));
    }

    /** How hard each newton of its lift tips the aircraft, its nose down as that is more. */
    private double tips(final LargeRotor rotor) {
        return rotor.fan().at().cross(rotor.fan().faces()).across();
    }

    /** What one is to do: how hard to lift, and how far to tilt its disc. */
    private record Does(LargeRotor by, double lifts, Spot tilt) {

        Spot tilted() {
            return by.tilted(tilt).times(lifts);
        }
    }

    private record Shares(Does front, Does rear) {
    }

    /** What each is to do for all to be lifted with {@code lifts} and turned with {@code turns}. */
    private Shares shares(final Spot turns, final Body body, final double lifts) {
        final Spot others = planes.turns(body).plus(both.turns(front)).plus(both.turns(rear));
        final Spot left = turns.minus(others);
        final double more = Math.clamp((left.across() - lifts * tips(rear)) / (tips(front) - tips(rear)), 0, lifts);
        final double least = LEAST * weighs();
        final double one = Math.max(least, more);
        final double other = Math.max(least, lifts - more);
        // tilted about the way along, each pushes aside at its own end, and rolls it from over its middle
        final double rolls = one * front.fan().at().up() + by.hub().stiff();
        final double rollsToo = other * rear.fan().at().up() + by.hub().stiff();
        final double turnsIt = -one * front.fan().at().along();
        final double turnsBack = -other * rear.fan().at().along();
        final double all = rolls * turnsBack - rollsToo * turnsIt;
        final double ahead = (left.along() * turnsBack - rollsToo * left.up()) / all;
        final double behind = (rolls * left.up() - left.along() * turnsIt) / all;
        return new Shares(new Does(front, more, new Spot(0, 0, ahead)), new Does(rear, lifts - more, new Spot(0, 0,
                behind)));
    }

    @Override
    public double begun(final Body body, final Computer.Wants wants, final boolean stands, final double seconds) {
        final double lifts = both.comes(stands ? 0 : wants.lifts(), weighs(), seconds);
        final Shares shares = shares(stands ? craft.steadied(body) : wants.turns(), body, lifts);
        final double fromRear = from(rear, front, body);
        final double fromFront = from(front, rear, body);
        front.told(body, front.comes(shares.front().lifts(), weighs(), seconds), wants.tilted(shares.front()
                .tilt()), fromRear);
        rear.told(body, rear.comes(shares.rear().lifts(), weighs(), seconds), wants.tilted(shares.rear()
                .tilt()), fromFront);
        return both.takes(stands);
    }

    @Override
    public void turned(final Body body, final double share, final double seconds) {
        planes.push(body);
        both.turned(body, share, seconds);
    }
}
