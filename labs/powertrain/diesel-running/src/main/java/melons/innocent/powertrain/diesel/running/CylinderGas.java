package melons.innocent.powertrain.diesel.running;

import melons.innocent.powertrain.diesel.DieselFigures;
import melons.innocent.powertrain.diesel.TopFigures;

/**
 * How the gas in one of a diesel's cylinders goes out through its exhaust valves, and back in, as its piston, its lobes
 * and its valves have it: followed from a quarter of a degree of crank to the next, each time as much through as the
 * valves' opening and the pressure either side let. So what is heard of it, pulling and braked, is worked out from how
 * it is made, and changes with that.
 *
 * <p>Claude's estimates: how hot and how hard pressed the gas is as the valves open, 11 bar and 1,150 K with all its
 * fuel and 1.7 bar and 500 K idling; how hard the manifold holds back; how hard its turbocharger presses its air in
 * with the brake on, more the faster it turns; and that seven tenths of an opening is as good as open.
 *
 * @param figures what it is made to
 * @param top     its valves, and what opens them
 */
record CylinderGas(DieselFigures figures, TopFigures top) {

    private static final double BAR = 100_000;
    private static final double GAS = 287;
    private static final double GAMMA = 1.35;
    private static final double FINE = 0.25;
    private static final double GOOD = 0.7;
    /** Where its inlet valves shut, and where its brake's valve is long shut again. */
    private static final double SHUT = 570;
    private static final double PAST = 850;
    private static final double TOP = 360;
    private static final Gas PULLING = new Gas(11 * BAR, 1_150);
    private static final Gas PULLED = new Gas(2.6 * BAR, 800);
    private static final Gas IDLING = new Gas(1.7 * BAR, 500);
    private static final Gas IDLED = new Gas(1.05 * BAR, 450);
    private static final double COOL = 330;
    private static final double WARM = 600;

    /** Gas so hard pressed, in pascals, and so hot, in kelvins. */
    private record Gas(double pressed, double hot) {
    }

    /**
     * What went through its valves.
     *
     * @param most   the most at once, in kilograms a second: over nought out, under it in
     * @param at     when that was, in degrees of crank after it fired
     * @param half   for how many degrees more than half of that went through
     * @param after  what was left in it
     * @param worked how much it worked on its piston meanwhile, in joules: less than nought squeezed by it
     */
    record Went(double most, double at, double half, double[] after, double worked) {
    }

    /** What it lets out at {@code revs} when it has burnt all it can. */
    Went burnt(final double revs) {
        return through(PULLING, opens(), top.exhaust().times().shuts(), PULLED, revs, 1);
    }

    /** What it lets out at {@code revs} idling. */
    Went idled(final double revs) {
        return through(IDLING, opens(), top.exhaust().times().shuts(), IDLED, revs, 1);
    }

    /** What its brake lets out at {@code revs}, of the air it has squeezed. */
    Went released(final double revs) {
        return through(new Gas(boost(revs), COOL), SHUT, PAST, held(revs), revs, 1);
    }

    /** What goes back in then, when its valves next open. */
    Went gulped(final double revs) {
        final double[] left = released(revs).after();
        return through(new Gas(left[0], left[1]), opens(), top.exhaust().times().shuts(), held(revs), revs, -1);
    }

    /**
     * How hard it holds its crank back at {@code revs} with its brake on, evened out over its whole cycle, in newton
     * metres: what squeezing its air costs, less what that gives back; pushing out what is left; and less what its air,
     * pressed in, pushes it down with.
     */
    double holds(final double revs) {
        final double drawn = boost(revs) * (room(SHUT) - room(TOP));
        final double pushed = held(revs).pressed() * (room(TOP) - room(top.exhaust().times().shuts()));
        return -(released(revs).worked() + gulped(revs).worked() + drawn + pushed) / (4 * Math.PI);
    }

    private double opens() {
        return top.exhaust().times().opens();
    }

    /** How hard its air is pressed in, its brake on: 1.4 bar at 1,000 turns a minute, 2.8 at 2,100. */
    private double boost(final double revs) {
        return Math.max(1, 1.4 + 1.4 * (revs - 1_000) / 1_100) * BAR;
    }

    /** What is in its manifold then: pressed harder than its air, to turn what presses that. */
    private Gas held(final double revs) {
        return new Gas(1.1 * boost(revs) + 0.3 * BAR, WARM);
    }

    /**
     * {@code gas} in it followed from {@code from} to {@code to}, {@code outside} its valves; the most of it one
     * way.
     */
    private Went through(final Gas gas, final double from, final double to, final Gas outside, final double revs,
                         final int way) {
        final double seconds = FINE / (6 * revs);
        double pressed = gas.pressed();
        double hot = gas.hot();
        double mass = pressed * room(from) / (GAS * hot);
        final int steps = (int) Math.round((to - from) / FINE);
        final double[] went = new double[steps];
        int most = 0;
        double worked = 0;
        for (int k = 0; k < steps; k++) {
            final double at = from + k * FINE;
            final boolean out = pressed > outside.pressed();
            // no more than would bring the two level
            final double level = Math.abs(pressed - outside.pressed()) * room(at) / (GAMMA * GAS
                    * (out ? hot : outside.hot())) / seconds;
            final double open = open(at);
            went[k] = out ? Math.min(level, rate(open, pressed, hot, outside.pressed()))
                    : -Math.min(level, rate(open, outside.pressed(), outside.hot(), pressed));
            final double carried = went[k] * seconds * (out ? hot : outside.hot()) * GAS * GAMMA / (GAMMA - 1);
            final double next = room(at + FINE);
            final double energy = pressed * room(at) / (GAMMA - 1) - pressed * (next - room(at)) - carried;
            worked += pressed * (next - room(at));
            pressed = energy * (GAMMA - 1) / next;
            mass -= went[k] * seconds;
            hot = pressed * next / (mass * GAS);
            most = way * went[k] > way * went[most] ? k : most;
        }
        return new Went(went[most], from + most * FINE, half(went, most) * FINE, new double[] {pressed, hot},
                worked);
    }

    /** Over how many steps about step {@code most} it was more than half of that. */
    private int half(final double[] went, final int most) {
        int from = most;
        int to = most;
        while (from > 0 && went[from - 1] / went[most] > 0.5) {
            from--;
        }
        while (to < went.length - 1 && went[to + 1] / went[most] > 0.5) {
            to++;
        }
        return to - from + 1;
    }

    /** How much room there is in it {@code since} degrees after it fired, in cubic metres. */
    private double room(final double since) {
        final DieselFigures.Cylinders c = figures.cylinders();
        final double turned = Math.toRadians(since);
        final double throwing = c.stroke() / 2;
        final double across = throwing * Math.sin(turned);
        final double down = throwing + c.rod() - throwing * Math.cos(turned) - Math.sqrt(c.rod() * c.rod()
                - across * across);
        return (c.swept() / (c.compression() - 1) + c.swept() * down / c.stroke()) / 1_000_000;
    }

    /** How far open it is out to its manifold, in square metres: both valves by their lobe, or one by its brake's. */
    private double open(final double since) {
        final double both = since < SHUT ? 2 * top.exhaust().times().lift(since) : 0;
        final double one = since < SHUT ? 0 : top.brake().opened(since);
        return GOOD * 2 * Math.PI * top.exhaust().valve().radius() * Math.max(both, one) / 10_000;
    }

    /** How much goes through so much opening each second, from so hard pressed and so hot to {@code to}. */
    private double rate(final double open, final double pressed, final double hot, final double to) {
        final double choked = Math.pow(2 / (GAMMA + 1), GAMMA / (GAMMA - 1));
        final double falls = Math.max(to / pressed, choked);
        return open * pressed / Math.sqrt(GAS * hot) * Math.sqrt(2 * GAMMA / (GAMMA - 1)
                * (Math.pow(falls, 2 / GAMMA) - Math.pow(falls, (GAMMA + 1) / GAMMA)));
    }
}
