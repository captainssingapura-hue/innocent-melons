package melons.innocent.demos.roads.ride;

import melons.innocent.core.driving.Driven;
import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Mix;
import melons.innocent.sound.core.Tuning;
import melons.innocent.sound.device.Destination;
import melons.innocent.sound.voices.PistonVoice;

/**
 * A machine heard: each step it says its drivetrain's facts, a step of its voice's sound is made from them
 * ({@link Voiced}), mixed under the tuning, and handed to where it goes, 400 samples to a step whatever the wall clock
 * did, so a film of the ride has the run's own sound. Dry: the machine alone, with no place, distance or direction.
 * The motorcycle's and the cars' alike.
 *
 * <p>What the engine says, from the motorcycle's drivetrain ({@link Geared}): its revs; how far its throttle is
 * open as its cylinders get it, nought while a gear is changed or the limiter cuts, a blip going down; and its load,
 * the torque it makes over the most it could make at those revs. In that drivetrain the torque is the most at the revs
 * times the fuel let in, while the clutch carries it, and nothing while it is out; so the load is the fuel while the
 * clutch is in or slipping, and nought revving free or changing gear. The pull asked against the pull available, as
 * the drivetrain itself reckons it, with no figure of the sound's own. A car's says the same of itself
 * ({@link Powered}).
 */
final class Sounding implements AutoCloseable {

    private final Voiced voiced;
    private final Mix mix;
    private final Destination to;

    /** {@code voice} alone, first told {@code first}'s facts, mixed under {@code tuning}, into {@code to}. */
    Sounding(final PistonVoice voice, final Driven first, final Tuning tuning, final Destination to) {
        this(new Voices(voice).heard(first.drive()), tuning, to);
    }

    /** {@code voiced}, mixed under {@code tuning}, into {@code to}. */
    Sounding(final Voiced voiced, final Tuning tuning, final Destination to) {
        this(voiced, new Mix(tuning), to);
    }

    private Sounding(final Voiced voiced, final Mix mix, final Destination to) {
        this.voiced = voiced;
        this.mix = mix;
        this.to = to;
    }

    /** {@code other} heard in its voice's place, going where it goes. */
    Sounding by(final Voiced other) {
        return new Sounding(other, mix, to);
    }

    /** The step {@code tick}, the machine as it then is, {@code now}: its sound made and handed on. */
    Block stepped(final Driven now, final Tick tick) {
        final Block mixed = mix.mixed(voiced.parts(now.drive(), tick));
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
}
