package melons.innocent.powertrain.petrol.running;

import java.util.ArrayList;
import java.util.List;
import melons.innocent.powertrain.petrol.EngineFigures;
import melons.innocent.powertrain.petrol.EngineRange;
import melons.innocent.powertrain.petrol.Firing;
import melons.innocent.sound.voices.Cylinder;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.PistonVoice;
import melons.innocent.sound.voices.Silencer;
import melons.innocent.sound.voices.Tube;

/**
 * The range's V twin as the sound engine hears it, a piston voice's spec: when each cylinder fires from its
 * {@link Firing} (270 degrees after the first, then 450 to the first again), each into its own header, the first
 * bank's into the back header and the second's into the front, as long as whatever has the engine says its pipes are
 * ({@link TwinPipes}); the headers meeting in the muffler, a chamber of the muffler's own room, left by its tailpipe;
 * the tail the gas runs along to the air the collector, the muffler and the tailpipe one after another.
 *
 * <p>Estimates, Claude's, as no source was checked: how fast sound goes in the gas (500 m/s in the hot headers, 420
 * in the cooler muffler, 343 in the air drawn in); how much each end of each pipe throws back and how dull its ring
 * is; the idle and the limit, 1,100 and 9,500, as the engine bench takes them for the twin it is after; how long the
 * exhaust's first gush lasts, 60 degrees of crank; that the intake opens 360 degrees after its cylinder fires; and
 * that the back cylinder fires a little less strongly than the front, as no two are quite alike.
 *
 * @param figures the twin's figures
 * @param pipes   its exhaust and its way in
 */
public record TwinVoice(EngineFigures figures, TwinPipes pipes) {

    private static final double HOT = 500;
    private static final double WARM = 420;
    private static final double AIR = 343;
    private static final double METRE = 100;

    /** The range's twin, its pipes {@code pipes}. */
    public TwinVoice(final TwinPipes pipes) {
        this(new EngineRange().v2(), pipes);
    }

    /** Its spec. */
    public PistonSpec spec() {
        final Firing firing = new Firing(figures);
        final int first = firing.order().getFirst();
        final double from = firing.fires(firing.bank(first), firing.k(first));
        final List<Cylinder> cylinders = new ArrayList<>();
        for (final int n : firing.order()) {
            final double fires = (firing.fires(firing.bank(n), firing.k(n)) - from + Firing.CYCLE) % Firing.CYCLE;
            final boolean back = firing.bank(n) == 0;
            cylinders.add(new Cylinder(fires, header(back ? pipes.rear() : pipes.front()), back ? 0.94 : 1));
        }
        final Silencer silencer = new Silencer(pipes.room(), pipes.neck(), pipes.tail() / METRE, WARM, 1.2);
        final Tube tail = new Tube(pipes.out() / METRE, WARM, -0.4, -0.85, 0.5);
        final Tube intake = new Tube(pipes.intake() / METRE, AIR, 0.9, -0.85, 0.6);
        return new PistonSpec("the V twin", Firing.CYCLE, cylinders, silencer, tail, intake, 1_100, 9_500, 60, 360);
    }

    /** Its voice, its chances drawn from {@code seed}. */
    public PistonVoice voice(final long seed) {
        return new PistonVoice(spec(), seed);
    }

    /** A header {@code length} centimetres long: from a shut valve, where the pipes meet less than open. */
    private Tube header(final double length) {
        return new Tube(length / METRE, HOT, 0.9, -0.5, 0.6);
    }
}
