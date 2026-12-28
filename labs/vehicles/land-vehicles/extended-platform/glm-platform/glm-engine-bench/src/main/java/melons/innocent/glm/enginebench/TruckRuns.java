package melons.innocent.glm.enginebench;

import melons.innocent.extended.running.Road;
import melons.innocent.extended.running.Works;
import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.frame.running.HeavyVoice;
import melons.innocent.frame.running.PickupAlone;
import melons.innocent.frame.running.PickupHaul;
import melons.innocent.frame.spec.FrameSize;
import melons.innocent.glm.drive.Driven;
import melons.innocent.glm.drive.Driver;
import melons.innocent.sound.core.Rate;
import melons.innocent.sound.core.Recent;
import melons.innocent.sound.device.Destination;
import melons.innocent.sound.device.Live;
import melons.innocent.sound.device.Louder;
import melons.innocent.sound.device.Outlets;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonState;
import melons.innocent.sound.voices.PistonVoice;

import java.util.concurrent.atomic.AtomicReference;

/**
 * The truck's V8 in the heavy pickup, with its own gearbox and its own sound. The pickup is as heavy as its maker's
 * with four doors, 3,040 kg, on the tyres it comes with; how much air it pushes, how it rolls and how hard it grips are
 * Claude's estimates. It takes no turbocharger, and its crank is steel whatever is asked.
 */
final class TruckRuns implements Runs {

    private static final int LOOKED = 4_800;

    private final TruckDriven driven = new TruckDriven(new Works(new PickupHaul(FrameSize.HEAVY).hauler().empty(),
            new PickupAlone(PickupEngine.TRUCK_V8).unit().powertrain()),
            new Road(3_040, 1.7, 360, 13_000));
    private final AtomicReference<Double> volume;
    private final Destination to;
    private final Live<EngineFacts, PistonState> live;

    /** Idling, as {@code now} says; playing nothing if {@code quiet}. */
    TruckRuns(final EngineRun now, final boolean quiet) {
        volume = new AtomicReference<>(now.volume());
        to = new Outlets().live(!quiet);
        live = new Live<>(new PistonVoice(new HeavyVoice().spec(), 1), facts(), new Louder(to, volume),
                new Recent(LOOKED), new Rate());
        live.started();
    }

    private EngineFacts facts() {
        return new EngineFacts(driven.rpm(), driven.firing(), driven.load());
    }

    @Override
    public Driven driven() {
        return driven;
    }

    @Override
    public void on(final Driver driver, final double seconds, final double loud) {
        driven.step(driver, seconds);
        volume.set(loud);
        live.told(facts());
    }

    @Override
    public void fitted(final EngineRun now) {
        // it has no turbocharger to be fitted with, and one crank
    }

    @Override
    public String in() {
        return "heavy pickup";
    }

    @Override
    public double boost() {
        return 0;
    }

    @Override
    public String device() {
        return to.said();
    }

    @Override
    public void close() {
        live.close();
        to.close();
    }
}
