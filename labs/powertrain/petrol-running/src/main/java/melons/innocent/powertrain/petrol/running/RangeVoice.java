package melons.innocent.powertrain.petrol.running;

import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.alone.Pipes;
import melons.innocent.powertrain.petrol.EngineFigures;
import melons.innocent.powertrain.petrol.running.Blowing;
import melons.innocent.powertrain.petrol.running.BlownRuns;
import melons.innocent.powertrain.petrol.running.PetrolRuns;
import melons.innocent.powertrain.petrol.running.PipedVoice;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.sound.voices.Turbine;
import melons.innocent.sound.voices.Turbocharger;
import melons.innocent.sound.voices.Voicing;

/**
 * One of the range's engines running in a car and heard, its cylinders firing as its crank and cam have them.
 *
 * <p>No car says what its exhaust is, so its pipes and all of what follows are Claude's estimates, as the V6's are
 * ({@link V6Voice}). In line and in a V, a turbocharger is at the middle of its cylinders and they meet there, each
 * by a short way of its own. A boxer's turbocharger is behind it, so its cylinders' pipes gather at the back of each
 * side; the flat four's one takes both sides', the left's coming the longer way under, which gives it its uneven
 * beat, and the flat six has one to a side, their ways alike. A boxer is by the back axle, so its pipe out is short.
 * The V12 has none: each side has its own pipe to one silencer, and with no turbocharger to smooth what comes that is
 * packed, soaking up what is over 1,000 hertz. A turbocharger takes 0.35 of each pulse. What is heard is mixed as the
 * V6's, the V12's exhaust more; its tail gives off less what is under 60 hertz.
 *
 * @param title   what it is called
 * @param figures the engine
 * @param motor   how hard it pulls
 */
record RangeVoice(String title, EngineFigures figures, Motor motor) {

    private static final Turbine TURBINE = new Turbine(0.35);
    private static final double BOOSTS = 1_000;
    /** Over how many hertz its silencer's packing soaks up the sound; over how many its tail gives off all of it. */
    private static final double PACKED = 1_000;
    private static final double OVER = 60;
    /** What a turbocharger whistles at, spinning flat out; and how loud its boost is let go, back into the intake. */
    static final double WHISTLES = 5_200;
    static final double DUMPS = 0.25;

    /** Blown by a turbocharger at its middle, its pipe out {@code tail} long, its silencer with {@code room}. */
    EngineRuns<?> middle(final double tail, final double room, final double across, final double full) {
        return blown(new Pipes(12, 12, 12, tail, room, across, 45, 90), PipedVoice.Meets.MIDDLE, full);
    }

    /** Blown from behind, the right side's pipe {@code right} long on its way there and the left's {@code left}. */
    EngineRuns<?> behind(final double right, final double left, final double full) {
        return blown(new Pipes(12, right, left, 150, 0.018, 6, 35, 80), PipedVoice.Meets.BACK, full);
    }

    /** Breathing freely. */
    EngineRuns<?> freely() {
        return new PetrolRuns(title, motor, new PipedVoice(title, figures, new Pipes(35, 85, 105, 380, 0.035, 7, 45,
                60), PipedVoice.Meets.BACK, motor, new Turbine(),
                new Voicing(4.5, 0.3, 0.55, OVER), PACKED).spec());
    }

    private EngineRuns<?> blown(final Pipes pipes, final PipedVoice.Meets meets, final double full) {
        return new BlownRuns(title, motor, new PipedVoice(title, figures, pipes, meets, motor, TURBINE,
                new Voicing(3, 0.3, 0.3, OVER)).spec(), new Turbocharger(WHISTLES, DUMPS), new Blowing(BOOSTS, full));
    }
}
