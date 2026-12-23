package melons.innocent.frame.running;

import melons.innocent.glm.engine.TruckEngines;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.Turbine;
import melons.innocent.sound.voices.Voicing;

/**
 * The heavy pickup's V8 as the sound engine hears it: evenly fired, but not its banks, two of one's coming close
 * together and then a gap; big and slow, so its note is low.
 *
 * <p>Claude's estimates, its exhaust not made yet: its pipes are as long as a truck of this wheelbase leaves for them.
 * Its banks breathe out at their sides, so each has a pipe of its own down past the gearbox before the two meet, 1.1 m
 * on the right and 1.4 m on the left, crossing under; 3.7 m from there out behind the back wheel; and on the way a
 * silencer of 45 litres with 1.6 m of pipe 8.9 cm across after it, over the axle. Its way in is as long as its manifold
 * and the pipe to its filter. It is mixed as the light pickup's V8, but with more of its exhaust, there being more gas
 * in it, and less of its breath, its filter bigger. To be told its own pipes' lengths when they are made.
 */
public record HeavyVoice() {

    /** Its spec. */
    public PistonSpec spec() {
        return new PipedVoice("the heavy pickup's V8", new TruckEngines().v8(),
                new Pipes(12, 110, 140, 370, 0.045, 8.9, 160, 70), new HeavyWorks(HeavyAxles.STANDARD, 1).motor(),
                new Turbine(), new Voicing(3.6, 0.3, 0.45, 0.3)).spec();
    }
}
