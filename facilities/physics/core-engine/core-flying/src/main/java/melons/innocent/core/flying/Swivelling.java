package melons.innocent.core.flying;

import java.util.List;
import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.wing.Flow;
import melons.innocent.core.wing.Levers;
import melons.innocent.core.wing.Wings;

/**
 * Two large rotors on pods at the ends of a wing, turned together opposite ways round, while a tick is worked out. What
 * turns the aircraft is what is hinged to its wings and its tail, as far as the air is fast enough for that, and its
 * rotors do the rest: one lifting harder than the other, and their discs tilted together or each its own way. What
 * either does depends on how far the pods are turned, and all of that is reckoned with. By one thread.
 */
final class Swivelling implements Lifting {

    /** How fast its rotors turn with the pods ahead, of how fast they do with them up. */
    private static final double SLOWER = 0.84;
    /** How much harder than the other one may lift, of both together. */
    private static final double MORE = 0.35;
    /** How hard both are taken to lift at the least, of what it weighs, in telling how far to tilt them. */
    private static final double LEAST = 0.15;
    /** From how fast on what is hinged to it is moved, in metres a second, and from how fast on all it is worth. */
    private static final double BEGINS = 15;
    private static final double FULLY = 45;
    /** Its flaps are down going slower than this, and up from so much faster on. */
    private static final double FLAPS = 55;
    private static final double UP = 35;

    private final Craft craft;
    private final MovedBy.Swivelled by;
    private final double pull;
    private final double thick;
    private final double high;
    private final LargeRotor left;
    private final LargeRotor right;
    private final Twins both;
    private double to;
    private Levers levers = new Levers(0, 0, 0, 1);

    /** As {@code spins} have them, so {@code high} over what is under it, the world pulling so; in air so {@code
     * thick}. */
    Swivelling(final Craft craft, final MovedBy.Swivelled by, final List<Spin> spins, final double high,
               final double pull, final double thick) {
        this.craft = craft;
        this.by = by;
        this.pull = pull;
        this.thick = thick;
        this.high = high;
        this.to = by.up();
        final double foot = high + craft.middle().up();
        this.left = rotor(by.turned(by.left()), spins.getFirst(), foot);
        this.right = rotor(by.turned(by.right()), spins.getLast(), foot);
        this.both = new Twins(left, right, by.right().turns() * (SLOWER + (1 - SLOWER) * Math.clamp(Math.sin(by.up()),
                0, 1)));
    }

    private LargeRotor rotor(final Feathered one, final Spin spin, final double foot) {
        return new LargeRotor(one, by.hub(), spin, foot + one.fan().at().up(), thick);
    }

    /** The same, knowing what the air does to it as {@code body} goes, lifting as it did. */
    Swivelling going(final Body body) {
        left.going(body, 0);
        right.going(body, 0);
        return this;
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

    @Override
    public Spot balanced(final Body body) {
        return new Spot(0, 1, 0);
    }

    @Override
    public Spot aside(final Body body) {
        return new Spot(0, 0, 0);
    }

    @Override
    public double most(final Body body, final Supply supply) {
        return both.governed().most(supply, high, weighs(), left.stalls(body) + right.stalls(body));
    }

    /** How {@code body} goes through the air, in its own ways. */
    private Flow flow(final Body body) {
        final Turn back = body.moves().turned().back();
        return new Flow(back.turned(body.goes()), back.turned(body.spins()), thick, List.of(), 1);
    }

    /** What the air does to its wings with nothing moved but the flaps. */
    private Wings.Does wings(final Body body) {
        return by.wings().does(flow(body), new Levers(0, 0, 0, levers.flaps()));
    }

    @Override
    public Computer.Wants wants(final Computer computer, final Body body, final Moment now, final Asked asked) {
        final Flow flow = flow(body);
        levers = new Levers(0, 0, 0, Math.clamp(1 - (flow.goes().along() - FLAPS) / UP, 0, 1));
        final Between between = new Between(craft, by, now, computer.supply(), most(body, computer.supply()), 0.5
                * thick);
        final Between.Does does = between.does(body, body.way(wings(body).pushed()), computer.hurried(now, asked),
                computer.helped().round().turns(now, asked));
        to = does.pods();
        return does.wants();
    }

    @Override
    public double begun(final Body body, final Computer.Wants wants, final boolean stands, final double seconds) {
        final double lifts = both.comes(stands ? 0 : wants.lifts(), weighs(), seconds);
        final Spot turns = (stands ? craft.steadied(body) : wants.turns()).minus(wings(body).turned());
        final Spot rest = hinged(flow(body), turns);
        final Spot at = right.fan().at();
        final Spot faces = right.fan().faces();
        final double up = faces.up();
        final double ahead = faces.along();
        // one lifting harder than the other, and both tilted unlike, each roll it and turn it about, by how far the
        // pods are turned; both tilted alike tip it
        final double harder = rest.along() * up - rest.up() * ahead;
        final double unlike = -rest.up() * up - rest.along() * ahead;
        final double all = Math.max(lifts, LEAST * weighs());
        final double more = Math.clamp(harder / (2 * at.across()), -MORE * lifts, MORE * lifts);
        final double alike = (rest.across() - lifts * (at.up() * ahead - at.along() * up)) / (all * Math.max(0.5, at
                .up() * up + at.along() * ahead) + 2 * by.hub().stiff());
        final double apart = (unlike / at.across() - 2 * more * alike) / all;
        told(body, left, lifts / 2 - more, wants, alike - apart, seconds);
        told(body, right, lifts / 2 + more, wants, alike + apart, seconds);
        return both.takes(stands);
    }

    private void told(final Body body, final LargeRotor rotor, final double lifts, final Computer.Wants wants,
                      final double tilt, final double seconds) {
        rotor.told(body, rotor.comes(lifts, weighs(), seconds), wants.tilted(new Spot(tilt, 0, 0)), 0);
    }

    /** What is hinged to it moved to turn it by {@code turns}, as far as that goes; what is left of those. */
    private Spot hinged(final Flow flow, final Spot turns) {
        final double fast = flow.goes().length();
        final double share = Math.clamp((fast - BEGINS) / (FULLY - BEGINS), 0, 1);
        final Spot gives = by.wings().gives().times(0.5 * thick * fast * fast);
        final double pitch = share * moved(-turns.across(), gives.across());
        final double roll = share * moved(-turns.along(), gives.along());
        final double yaw = share * moved(turns.up(), gives.up());
        levers = new Levers(pitch, roll, yaw, levers.flaps());
        return turns.minus(new Spot(-pitch * gives.across(), yaw * gives.up(), -roll * gives.along()));
    }

    private double moved(final double turns, final double gives) {
        return gives < 1 ? 0 : Math.clamp(turns / gives, -1, 1);
    }

    @Override
    public void turned(final Body body, final double share, final double seconds) {
        final Wings.Does does = by.wings().does(flow(body), levers);
        body.pushed(body.way(does.pushed()));
        body.wrung(body.way(does.turned()));
        both.turned(body, share, seconds);
    }

    /** Its pods turned toward where they are to be; standing, up. */
    @Override
    public Craft craft(final Craft was, final boolean stands, final double seconds) {
        return was.swivelled(by.toward(stands ? Math.PI / 2 : to, seconds));
    }

    @Override
    public Controls controls(final Controls was) {
        return new Controls(levers.pitch(), levers.roll(), levers.yaw(), was.power(), levers.flaps(), was.brakes());
    }
}
