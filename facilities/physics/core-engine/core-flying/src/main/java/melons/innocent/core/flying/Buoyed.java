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
 * An airship while a tick is worked out: held up by its gas but for a little, steered by its fins as far as the air is
 * fast enough for that, and by its propellers beside. Much air goes along with it, so it is far heavier to hurry aside
 * and up than it weighs. Nothing much pushes it aside: to go anywhere, or to stay anywhere in a wind, it points there.
 * On the ground it is held by those who stand there. By one thread.
 */
final class Buoyed implements Lifting {

    /** From how fast on its fins steer it, in metres a second, and from how fast on fully. */
    private static final double BEGINS = 4;
    private static final double FULLY = 12;
    /** How quickly it is held still where it stands, a second. */
    private static final double HELD = 2;

    private final Craft craft;
    private final MovedBy.Floating by;
    private final double pull;
    private final double thick;
    private final double high;
    private final Hull hull;
    private final Thrusts thrusts;
    private Spot wind = new Spot(0, 0, 0);
    private Course.Wanted wanted = new Course.Wanted(new Spot(0, 0, 0), new Spot(0, 0, 0), 0);
    private Levers levers = new Levers(0, 0, 0, 0);
    private boolean stood;

    /** As {@code spins} have its propellers, so {@code high} over what is under it. */
    Buoyed(final Craft craft, final MovedBy.Floating by, final List<Spin> spins, final double high, final double pull,
           final double thick) {
        this.craft = craft;
        this.by = by;
        this.pull = pull;
        this.thick = thick;
        this.high = high;
        this.hull = new Hull(by.sheet().bag(), thick);
        this.thrusts = new Thrusts(by, spins, craft.watts() / 3, thick);
    }

    @Override
    public double thick() {
        return thick;
    }

    @Override
    public Leans leans(final Supply supply) {
        return new Leans(1, 1);
    }

    @Override
    public List<Spin> spins() {
        return thrusts.spins();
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
        return hull.lifts(pull);
    }

    /** How {@code body} goes through the air, in its own ways. */
    private Flow flow(final Body body) {
        final Turn back = body.moves().turned().back();
        return new Flow(back.turned(body.goes()), back.turned(body.spins()), thick, List.of(), 1);
    }

    /** What the air and its gas do to it, in its own ways, what is hinged to its fins turned by {@code moved}. */
    private Hull.Does air(final Body body, final Flow flow, final Levers moved) {
        final Hull.Does bag = hull.does(flow);
        final Wings.Does fins = by.fins().does(flow, moved);
        final Spot up = body.moves().turned().back().turned(new Spot(0, hull.lifts(pull), 0));
        return new Hull.Does(bag.pushed().plus(fins.pushed()), bag.turned().plus(fins.turned()).plus(by.sheet().bag()
                .middle().cross(up)));
    }

    /** How heavy it is to hurry each of its ways, with the air that goes along. */
    private Spot heavy() {
        return hull.along().plus(new Spot(craft.mass(), craft.mass(), craft.mass()));
    }

    @Override
    public Computer.Wants wants(final Computer computer, final Body body, final Moment now, final Asked asked) {
        final Flow flow = flow(body);
        wind = now.moves().goes().minus(body.goes());
        final Hull.Does air = air(body, flow, new Levers(0, 0, 0, 0));
        wanted = new Course(craft, now, wind, heavy(), craft.mass() * pull - hull.lifts(pull), new Hull.Does(body.way(
                air.pushed()), air.turned()), by.lifts(), thick, high).wanted(body, computer, asked);
        return new Computer.Wants(wanted.pushed().up(), wanted.turned());
    }

    @Override
    public double begun(final Body body, final Computer.Wants wants, final boolean stands, final double seconds) {
        stood = stands;
        final Flow flow = flow(body);
        if (stands) {
            return thrusts.idle(flow);
        }
        final Spot left = hinged(flow, wanted.turned().minus(thrusts.tips()));
        return thrusts.told(flow, body.moves().turned().back().turned(wanted.pushed()), left, wanted.flies());
    }

    /** What is hinged to its fins moved to turn it by {@code turns}, as far as that goes; what is left of those. */
    private Spot hinged(final Flow flow, final Spot turns) {
        final double fast = flow.goes().along();
        final double share = Math.clamp((fast - BEGINS) / (FULLY - BEGINS), 0, 1);
        final Spot gives = by.fins().gives().times(0.5 * thick * fast * fast);
        final double pitch = share * moved(-turns.across(), gives.across());
        final double yaw = share * moved(turns.up(), gives.up());
        levers = new Levers(pitch, 0, yaw, 0);
        return turns.minus(new Spot(-pitch * gives.across(), yaw * gives.up(), 0));
    }

    private double moved(final double turns, final double gives) {
        return gives < 1 ? 0 : Math.clamp(turns / gives, -1, 1);
    }

    @Override
    public void turned(final Body body, final double share, final double seconds) {
        final Flow flow = flow(body);
        final List<Spot> pulls = thrusts.turned(flow, share, seconds);
        final Hull.Does air = air(body, flow, levers);
        if (stood) {
            body.pushed(new Spot(0, hull.lifts(pull), 0).minus(body.goes().plus(wind).times(HELD * craft.mass())));
            final Spot spins = flow.spins();
            body.wrung(body.way(new Spot(spins.across() * craft.turning().across(), spins.up() * craft.turning().up(),
                    spins.along() * craft.turning().along()).times(-HELD)));
            return;
        }
        Spot pushed = air.pushed();
        Spot turned = air.turned();
        final List<Feathered> propellers = by.propellers();
        for (int k = 0; k < pulls.size(); k++) {
            pushed = pushed.plus(pulls.get(k));
            turned = turned.plus(propellers.get(k).fan().at().cross(pulls.get(k)));
        }
        final Spot heavier = body.moves().turned().back().turned(new Spot(0, hull.lifts(pull) - craft.mass() * pull,
                0));
        body.pushed(body.way(hurried(pushed.plus(heavier), flow)).plus(new Spot(0, craft.mass() * pull, 0)));
        body.wrung(body.way(turned));
    }

    /** What pushes it as hard as {@code pushed} does, were it no heavier than it is without the air it takes along. */
    private Spot hurried(final Spot pushed, final Flow flow) {
        final Spot heavy = heavy();
        final Spot goes = flow.goes();
        final Spot rest = pushed.minus(flow.spins().cross(new Spot(heavy.across() * goes.across(), heavy.up() * goes
                .up(), heavy.along() * goes.along())));
        return new Spot(rest.across() / heavy.across(), rest.up() / heavy.up(), rest.along() / heavy.along()).plus(flow
                .spins().cross(goes)).times(craft.mass());
    }

    /** Its propellers turned toward where they are to be; standing, ahead. */
    @Override
    public Craft craft(final Craft was, final boolean stands, final double seconds) {
        return was.floating(stands ? by.toward(0, 0, seconds) : by.toward(thrusts.front(), thrusts.rear(), seconds));
    }

    @Override
    public Controls controls(final Controls was) {
        return new Controls(levers.pitch(), 0, levers.yaw(), was.power(), 0, was.brakes());
    }
}
