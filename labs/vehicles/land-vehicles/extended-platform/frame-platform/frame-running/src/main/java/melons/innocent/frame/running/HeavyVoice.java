package melons.innocent.frame.running;

import melons.innocent.frame.driveline.HeavyPipes;
import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.powertrain.alone.Pipes;
import melons.innocent.powertrain.petrol.TruckEngines;
import melons.innocent.powertrain.petrol.running.PipedVoice;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.Turbine;
import melons.innocent.sound.voices.Voicing;

/**
 * The heavy pickup's V8 as the sound engine hears it: evenly fired, but not its banks, two of one's coming close
 * together and then a gap; big and slow, so its note is low.
 *
 * <p>Its exhaust is as long and as wide as the one made for it is ({@link HeavyPipes}): a pipe from each bank to the
 * silencer, the left one longer for crossing under, and one from there out behind the back wheel. The rest is
 * Claude's estimates: its way in is as long as its manifold and the pipe to its filter. It is mixed as the light
 * pickup's V8, its silencer packed too, but with more of its exhaust, there being more gas in it, and less of its
 * breath, its filter bigger.
 */
public record HeavyVoice() {

    /** Over how many hertz its silencer's packing soaks up the sound; over how many its tail gives off all of it. */
    private static final double PACKED = 1_000;
    private static final double OVER = 60;

    /** Its spec. */
    public PistonSpec spec() {
        final HeavyPipes.Lengths made = new HeavyPipes(FrameSize.HEAVY.ground(), FrameSize.HEAVY.wheelbase())
                .lengths();
        return new PipedVoice("the heavy pickup's V8", new TruckEngines().v8(),
                new Pipes(12, made.right(), made.left(), made.tail(), made.room(), made.across(), made.after(), 70),
                PipedVoice.Meets.BACK, new PickupMotor(PickupEngine.TRUCK_V8).motor(), new Turbine(),
                new Voicing(5, 0.3, 0.45, OVER), PACKED).spec();
    }
}
