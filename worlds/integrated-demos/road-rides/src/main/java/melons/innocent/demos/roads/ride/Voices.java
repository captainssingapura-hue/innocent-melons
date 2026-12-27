package melons.innocent.demos.roads.ride;

import com.example.fxsuite.avatar.sound.Engine;
import com.example.fxsuite.avatar.sound.Turbo;
import java.util.Optional;
import melons.innocent.core.driving.Drive;
import melons.innocent.glm.running.MotorcycleAlone;
import melons.innocent.powertrain.petrol.running.V6Voice;
import melons.innocent.sound.voices.PistonVoice;
import melons.innocent.sound.voices.Turbine;
import melons.innocent.sound.voices.Turbocharger;
import melons.innocent.sound.voices.TurboVoice;

/**
 * The voices a machine is heard by, made before it is heard: its engine's, and its turbocharger's where it has one.
 *
 * <p>A GLM car's are its V6's, as the engine's lab has it ({@link V6Voice}); and where its drivetrain's engine is
 * turbocharged, the V6's pipes meet at a turbine taking as much of each pulse as the drivetrain's turbocharger softens
 * its exhaust, and the turbocharger whistles at the drivetrain's own note flat out and lets its boost go as loudly: so
 * the one turbocharger that makes the car pull harder is the one heard, said once, here.
 *
 * @param engine the engine's voice
 * @param turbo  the turbocharger's voice, where it has one
 */
record Voices(PistonVoice engine, Optional<TurboVoice> turbo) {

    /** The motorcycle's: its twin, breathing freely. */
    Voices() {
        this(new MotorcycleAlone().voice().voice(1), Optional.empty());
    }

    /** {@code car}'s: its V6, turbocharged where its drivetrain's engine is. */
    Voices(final GlmCar car) {
        final Engine engine = car.vehicle().engine();
        final Optional<Turbo> fitted = engine.charger() instanceof Turbo turbo ? Optional.of(turbo) : Optional.empty();
        final V6Voice v6 = new V6Voice();
        this(fitted.map(t -> v6.voice(new Turbine(t.muffle()), 1)).orElseGet(() -> v6.voice(1)),
                fitted.map(t -> new TurboVoice(new Turbocharger(t.whistle(), t.dump()), 2)));
    }

    /** Them heard from now, first told what {@code first} says. */
    Voiced heard(final Drive first) {
        return new Voiced(engine, turbo, first);
    }
}
