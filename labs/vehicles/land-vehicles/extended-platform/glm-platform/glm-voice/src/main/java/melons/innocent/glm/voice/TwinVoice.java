package melons.innocent.glm.voice;

import java.util.ArrayList;
import java.util.List;
import melons.innocent.glm.motorcycle.Motorcycle;
import melons.innocent.glm.motorcycle.Piping;
import melons.innocent.powertrain.petrol.EngineFigures;
import melons.innocent.powertrain.petrol.EngineRange;
import melons.innocent.powertrain.petrol.Firing;
import melons.innocent.sound.voices.Cylinder;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.PistonVoice;
import melons.innocent.sound.voices.Silencer;
import melons.innocent.sound.voices.Tube;

/**
 * The GLM motorcycle's V twin as the sound engine hears it, a piston voice's spec made from the platform's own
 * description: when each cylinder fires from its {@link Firing} (270 degrees after the first, then 450 to the first
 * again), each into its own header, the first bank's into the back header and the second's into the front, their
 * lengths along the very pipes the motorcycle is drawn with ({@link Piping}); the headers meeting in the muffler, a
 * chamber of the muffler's own room, left by its tailpipe; the tail the gas runs along to the air the collector, the
 * muffler and the tailpipe one after another; the intake as long as the motorcycle says it is.
 *
 * <p>Estimates, Claude's, as no source was checked: how fast sound goes in the gas (500 m/s in the hot headers, 420
 * in the cooler muffler, 343 in the air drawn in); how much each end of each pipe throws back and how dull its ring
 * is; the idle and the limit, 1,100 and 9,500, as the engine bench takes them for the twin it is after; how long the
 * exhaust's first gush lasts, 60 degrees of crank; that the intake opens 360 degrees after its cylinder fires; and
 * that the back cylinder fires a little less strongly than the front, as no two are quite alike.
 *
 * @param figures the twin's figures
 * @param piping  the motorcycle's exhaust, as piped
 */
public record TwinVoice(EngineFigures figures, Piping piping) {

    private static final double HOT = 500;
    private static final double WARM = 420;
    private static final double AIR = 343;
    private static final double METRE = 100;

    /** The range's twin in the motorcycle round it. */
    public TwinVoice() {
        this(new EngineRange().v2(), new Motorcycle().piping());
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
            cylinders.add(new Cylinder(fires, header(back ? piping.rear() : piping.front()), back ? 0.94 : 1));
        }
        final double neck = Math.PI * piping.tailRound() * piping.tailRound() / (METRE * METRE);
        final Silencer silencer = new Silencer(piping.room() / (METRE * METRE * METRE), neck,
                piping.tail() / METRE, WARM, 1.2);
        final Tube tail = new Tube((piping.collector() + piping.muffler() + piping.tail()) / METRE, WARM, -0.4, -0.85,
                0.5);
        final Tube intake = new Tube(piping.intake() / METRE, AIR, 0.9, -0.85, 0.6);
        return new PistonSpec("the GLM twin", Firing.CYCLE, cylinders, silencer, tail, intake, 1_100, 9_500, 60, 360);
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
