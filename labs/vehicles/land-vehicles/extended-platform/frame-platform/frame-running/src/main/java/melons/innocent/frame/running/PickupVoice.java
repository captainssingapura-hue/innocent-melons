package melons.innocent.frame.running;

import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.powertrain.alone.Pipes;
import melons.innocent.powertrain.petrol.running.PipedVoice;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.Turbine;
import melons.innocent.sound.voices.Voicing;

/**
 * A pickup's engine as the sound engine hears it: the heavy one's as {@link HeavyVoice} has it, the light one's as
 * said here.
 *
 * <p>The V6 fires evenly, its banks taking turns; the V8 evenly too, but not its banks, two of one's coming close
 * together and then a gap, which is what its burble is. Its pipes are as long as the exhaust under it is drawn: a cast
 * manifold in the V along each bank, a branch each to where they meet, 3.1 m on from there to the open air, and a
 * silencer of 30 litres on the way with 75 cm of pipe 6.4 cm across after it.
 *
 * <p>The V6 pulls as one with a turbocharger does, so it is heard through one, though none is drawn; the V8 breathes
 * freely, so its silencer is packed. Claude's estimates: how much a turbocharger takes of each pulse, the intakes and
 * how it is mixed, as the GLM's V6 has them.
 *
 * @param engine which engine
 */
public record PickupVoice(PickupEngine engine) {

    private static final double TAKES = 0.35;
    /** Over how many hertz its silencer's packing soaks up the sound; over how many its tail gives off all of it. */
    private static final double PACKED = 1_000;
    private static final double OVER = 60;

    /** Its spec. */
    public PistonSpec spec() {
        if (engine.size() == FrameSize.HEAVY) {
            return new HeavyVoice().spec();
        }
        final boolean blown = engine == PickupEngine.V6;
        return new PipedVoice("the pickup's " + engine.title(), engine.figures(),
                new Pipes(12, 16, 21, 310, 0.030, 6.4, 75, blown ? 90 : 55), PipedVoice.Meets.BACK,
                new PickupMotor(engine).motor(),
                blown ? new Turbine(TAKES) : new Turbine(),
                blown ? new Voicing(3, 0.3, 0.3, OVER) : new Voicing(4.5, 0.3, 0.55, OVER),
                blown ? Double.POSITIVE_INFINITY : PACKED).spec();
    }
}
