package melons.innocent.glm.testdrive;

import com.example.fxsuite.avatar.sim.Clock;
import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.Driver;
import melons.innocent.extended.running.Lever;
import melons.innocent.extended.running.Moment;
import melons.innocent.extended.running.Vehicle;
import melons.innocent.extended.running.Works;
import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.alone.EngineSaid;
import melons.innocent.powertrain.alone.PowerUnit;
import melons.innocent.sound.core.Rate;
import melons.innocent.sound.core.Recent;
import melons.innocent.sound.device.Live;
import melons.innocent.sound.device.Outlets;
import melons.innocent.sound.voices.EngineFacts;

import java.util.Optional;

/**
 * The engine in the car heard as it is test driven: turned through its own gearbox by the car, which the avatar engine
 * moves, and worked by its pedal ({@link Works}); on the speakers as it runs, or kept quiet. Standing with no pedal
 * down it is out of gear, and going back in reverse. No engine in the car, nothing is heard.
 */
final class EngineHeard implements AutoCloseable {

    /** A centimetre a second, in metres a second; and under how many of those the car stands. */
    private static final double METRES = 0.01;
    private static final double STANDS = 0.3;
    private static final int KEPT = 1_024;

    private final Optional<Works> works;
    private final Optional<Live<EngineFacts, ?>> live;
    private Moment now = new Moment();

    /** {@code unit} heard driving {@code vehicle}, or none; played, or kept {@code quiet}. */
    EngineHeard(final Vehicle vehicle, final Optional<PowerUnit<?>> unit, final boolean quiet) {
        this.works = unit.map(u -> new Works(vehicle, u.powertrain()));
        this.live = quiet ? Optional.empty() : unit.map(u -> heard(u.engine()));
        live.ifPresent(Live::started);
    }

    private <S> Live<EngineFacts, S> heard(final EngineRuns<S> engine) {
        return new Live<>(engine.voice(1), new EngineSaid(now.hauled().stood()).facts(), new Outlets().live(true),
                new Recent(KEPT), new Rate());
    }

    /** Driven at {@code ahead} centimetres a second, the pedal at {@code pedal}, ahead positive, for a step. */
    void driven(final double ahead, final double pedal) {
        final double speed = Math.abs(ahead * METRES);
        final Lever lever = lever(ahead * METRES, pedal);
        final double throttle = lever == Lever.R ? Math.max(0, -pedal) : Math.max(0, pedal);
        works.ifPresent(w -> now = w.stepped(now.at(speed), new Driver(true, throttle, 0, lever, 0, Axles.REAR), 0,
                Clock.STEP));
        live.ifPresent(l -> l.told(new EngineSaid(now.hauled().stood()).facts()));
    }

    /** Where its lever is put: out of gear until its engine runs, too. */
    private Lever lever(final double ahead, final double pedal) {
        if (!now.hauled().stood().engine().fires() || Math.abs(ahead) < STANDS && pedal == 0) {
            return Lever.N;
        }
        return ahead < -STANDS || ahead < STANDS && pedal < 0 ? Lever.R : Lever.D;
    }

    /** How fast the engine turns. */
    double rpm() {
        return now.hauled().stood().engine().revs();
    }

    /** The gear it is in: its number, or R or N. */
    String gear() {
        return now.going().box().shown();
    }

    @Override
    public void close() {
        live.ifPresent(Live::close);
    }
}
