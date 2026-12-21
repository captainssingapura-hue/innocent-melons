package melons.innocent.demos.roads.ride;

import com.example.fxsuite.avatar.sound.Driving;
import java.util.List;
import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Kind;
import melons.innocent.sound.core.Mix;
import melons.innocent.sound.core.Part;
import melons.innocent.sound.core.Playing;
import melons.innocent.sound.core.Tuning;
import melons.innocent.sound.device.Destination;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonState;
import melons.innocent.sound.voices.PistonVoice;

/**
 * The ride heard: each step the motorcycle says its engine's facts, a step of the twin's sound is made from them, mixed
 * under the tuning, and handed to where it goes, 400 samples to a step whatever the wall clock did, so a film of the
 * ride has the run's own sound. Dry: the machine alone, with no place, distance or direction.
 *
 * <p>What the engine says, from the drivetrain the ride steps ({@link Geared}): its revs; how far its throttle is
 * open as its cylinders get it, nought while a gear is changed or the limiter cuts, a blip going down; and its load,
 * the torque it makes over the most it could make at those revs. In that drivetrain the torque is the most at the revs
 * times the fuel let in, while the clutch carries it, and nothing while it is out; so the load is the fuel while the
 * clutch is in or slipping, and nought revving free or changing gear. The pull asked against the pull available, as
 * the drivetrain itself reckons it, with no figure of the sound's own.
 */
final class Sounding implements AutoCloseable {

    private final Playing<EngineFacts, PistonState> playing;
    private final Mix mix;
    private final Destination to;

    /** {@code voice}, first told {@code first}'s facts, mixed under {@code tuning}, into {@code to}. */
    Sounding(final PistonVoice voice, final Balanced first, final Tuning tuning, final Destination to) {
        this.playing = new Playing<>(voice, facts(first.drive()));
        this.mix = new Mix(tuning);
        this.to = to;
    }

    /** The step {@code tick}, the machine as it then is, {@code now}: its sound made and handed on. */
    Block stepped(final Balanced now, final Tick tick) {
        final Block engine = playing.next(facts(now.drive()), tick);
        final Block mixed = mix.mixed(List.of(new Part(Kind.ENGINE, engine)));
        to.played(mixed);
        return mixed;
    }

    /** Whether where its sound goes takes it as fast as it is heard: the speakers. */
    boolean paced() {
        return to.paced();
    }

    /** How many samples wait to be heard, where it goes to the speakers. */
    int waiting() {
        return to.waiting();
    }

    /** How many times what waits to be heard ran dry while it was heard, where it goes to the speakers. */
    long dry() {
        return to.dry();
    }

    /** How many samples it has made, all told. */
    long samples() {
        return to.samples();
    }

    /** Where its sound goes, in a line. */
    String said() {
        return to.said();
    }

    @Override
    public void close() {
        to.close();
    }

    /** What {@code drive}'s engine says of itself: the ride's own drivetrain's; of any other, its revs alone. */
    private EngineFacts facts(final Drive drive) {
        if (drive instanceof Geared geared) {
            final Driving driving = geared.driving();
            return new EngineFacts(Math.clamp(driving.rpm(), 0, 40_000), Math.clamp(driving.firing(), 0, 1),
                    Math.clamp(driving.load(), 0, 1));
        }
        return new EngineFacts(Math.clamp(drive.rpm(), 0, 40_000));
    }
}
