package melons.innocent.frame.running;

import melons.innocent.extended.running.Motor;
import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.glm.engine.EngineFigures;
import melons.innocent.glm.engine.Firing;
import melons.innocent.sound.voices.Cylinder;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.Silencer;
import melons.innocent.sound.voices.Tube;
import melons.innocent.sound.voices.Turbine;
import melons.innocent.sound.voices.Voicing;

import java.util.ArrayList;
import java.util.List;

/**
 * The pickup's engine as the sound engine hears it. Each cylinder fires when its own crank and cam have it: the V6
 * evenly, its banks taking turns; the V8 evenly too, but not its banks, two of one's coming close together and then a
 * gap, which is what its burble is. Its pipes are as long as the exhaust under it is drawn: a cast manifold in the V
 * along each bank, a branch each to where they meet, 3.1 m on from there to the open air, and a silencer of 30 litres
 * on the way with 75 cm of pipe 6.4 cm across after it.
 *
 * <p>The V6 pulls as one with a turbocharger does, so it is heard through one, though none is drawn; the V8 breathes
 * freely. Claude's estimates: how much a turbocharger takes of each pulse, how fast sound goes in the gas, the intakes
 * and how it is mixed, as the GLM's V6 has them.
 *
 * @param engine which engine
 */
public record PickupVoice(PickupEngine engine) {

    private static final double METRE = 100;
    private static final double HOT = 500;
    private static final double WARM = 420;
    private static final double AIR = 343;
    /** A cylinder's port and its way into the manifold; each bank's branch; from there out; the silencer. */
    private static final double PORT = 12;
    private static final double RIGHT = 16;
    private static final double LEFT = 21;
    private static final double TAIL = 310;
    private static final double ROOM = 0.030;
    private static final double TAIL_ACROSS = 6.4;
    private static final double TAIL_AFTER = 75;
    private static final double TAKES = 0.35;
    private static final double SECOND = 0.97;
    private static final double BLOWDOWN = 60;
    private static final double BREATHES = 360;

    /** Its spec. */
    public PistonSpec spec() {
        final EngineFigures figures = engine.figures();
        final Firing firing = new Firing(figures);
        final int first = firing.order().getFirst();
        final double from = firing.fires(firing.bank(first), firing.k(first));
        final List<Cylinder> cylinders = new ArrayList<>();
        for (final int n : firing.order()) {
            final int bank = firing.bank(n);
            final double along = (figures.perBank() - 1 - firing.k(n)) * figures.spacing();
            cylinders.add(new Cylinder((firing.fires(bank, firing.k(n)) - from + Firing.CYCLE) % Firing.CYCLE,
                    new Tube((PORT + along + (bank == 0 ? RIGHT : LEFT)) / METRE, HOT, 0.9, -0.5, 0.6),
                    bank == 0 ? 1 : SECOND));
        }
        final boolean blown = engine == PickupEngine.V6;
        final Motor motor = new PickupWorks(engine, 1).motor();
        final double neck = Math.PI * TAIL_ACROSS * TAIL_ACROSS / 4 / (METRE * METRE);
        return new PistonSpec("the pickup's " + engine.title(), Firing.CYCLE, cylinders, new Silencer(ROOM, neck,
                TAIL_AFTER / METRE, WARM, 1.2), new Tube(TAIL / METRE, WARM, -0.4, -0.85, 0.5),
                new Tube(blown ? 0.9 : 0.55, AIR, 0.9, -0.85, 0.6), motor.idle(), motor.limit(), BLOWDOWN, BREATHES,
                blown ? new Turbine(TAKES) : new Turbine(), new Voicing(3, 0.3, blown ? 0.3 : 0.55, 0.3));
    }
}
