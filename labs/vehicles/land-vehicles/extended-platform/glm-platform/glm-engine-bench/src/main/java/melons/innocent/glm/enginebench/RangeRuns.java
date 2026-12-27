package melons.innocent.glm.enginebench;

import com.example.fxsuite.avatar.sound.Vehicle;
import melons.innocent.glm.drive.Driven;
import melons.innocent.glm.drive.Driver;
import melons.innocent.glm.drive.Drivetrain;
import melons.innocent.powertrain.petrol.EngineFigures;

import java.util.Locale;
import java.util.Map;

/** One of the range's engines in the car nearest what it is after, heard in its own voice ({@link EngineVoices}). */
final class RangeRuns implements Runs {

    /**
     * The car each engine of the range drives, by its name, its own engine put in: the boxers the cars nearest the
     * sports cars they are after, the four the light coupe and the six the saloon of its power; the twin a motorcycle,
     * the cruiser of its torque.
     */
    private static final Map<String, Vehicle> CARS = Map.of("V2", Vehicle.CRUISER, "L4", Vehicle.HATCHBACK,
            "B4", Vehicle.RALLY, "L5", Vehicle.RALLY, "V6", Vehicle.SALOON, "B6", Vehicle.SALOON, "V8", Vehicle.MUSCLE,
            "V12", Vehicle.SUPERCAR);

    private final EngineVoices voices = new EngineVoices();
    private final EngineFigures engine;
    private final Drivetrain driven;
    private final EngineSound sound;

    /** {@code engine} stopped in its car, as {@code now} says; playing nothing if {@code quiet}. */
    RangeRuns(final EngineFigures engine, final EngineRun now, final boolean quiet) {
        this.engine = engine;
        final var voice = voices.voiced(engine, now.made(), now.turbo());
        this.driven = new Drivetrain(CARS.get(engine.name()).with(voice));
        this.sound = new EngineSound(voice, quiet);
    }

    @Override
    public Driven driven() {
        return driven;
    }

    @Override
    public void on(final Driver driver, final double seconds, final double volume) {
        driven.step(driver, seconds);
        sound.set(driven.rpm(), driven.firing(), driven.load());
        sound.volume(volume);
    }

    @Override
    public void fitted(final EngineRun now) {
        final var voice = voices.voiced(engine, now.made(), now.turbo());
        sound.engine(voice);
        driven.fitted(voice);
    }

    @Override
    public String in() {
        return driven.vehicle().name().toLowerCase(Locale.ENGLISH);
    }

    @Override
    public double boost() {
        return sound.boost();
    }

    @Override
    public String device() {
        return sound.device();
    }

    @Override
    public void close() {
        sound.close();
    }
}
