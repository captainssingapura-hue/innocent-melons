package melons.innocent.demos.roads.ride;

import java.nio.file.Path;
import java.util.Optional;
import melons.innocent.core.driving.Driven;
import melons.innocent.core.gauges.Gauges;
import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Tunings;
import melons.innocent.sound.device.Destination;
import melons.innocent.sound.device.Outlets;

/**
 * A ride's sound over its run, the motorcycle's or a car's: its voices, made before it is heard ({@link Voices}); a
 * step of their sound to each step of the ride ({@link Sounding}), into a film's track where one is asked, else the
 * speakers, unless {@code -Dride.sound=false}; mixed under {@code -Dsound.tuning=} (true unless said); gauged among
 * the walk's gauges ({@link Heard}).
 *
 * <p>What is slow to make is made before the run's first step: the voices when it is, and the speakers when a walk
 * gauges it, before its simulation begins; so that step makes only the sound's own state, from the machine as that
 * step leaves it, as it always has. A film is never gauged and opens no speakers.
 */
final class RideSound {

    private Voices voices;
    private Optional<Path> track = Optional.empty();
    private Optional<Destination> opened = Optional.empty();
    private Optional<Sounding> sounding = Optional.empty();
    private Optional<Heard> heard = Optional.empty();
    /** Whether it is made at all: a machine nobody is in, in a run of several, is not heard. */
    private boolean made = true;
    /** Whether the run is taken on faster than it went, and not heard meanwhile. */
    private boolean hushed;

    /** Heard by {@code voices}. */
    RideSound(final Voices voices) {
        this.voices = voices;
    }

    /** Heard by {@code others} from now on, the machine {@code now} being another. */
    void by(final Voices others, final Driven now) {
        voices = others;
        sounding = sounding.map(sound -> sound.by(others.heard(now.drive())));
    }

    /** Gauged among {@code gauges}, before the walk's simulation begins: the speakers opened now, where it is live. */
    void gauged(final Gauges gauges) {
        heard = Optional.of(new Heard(gauges));
        if (track.isEmpty() && opened.isEmpty() && sounding.isEmpty()) {
            opened = Optional.of(live());
        }
    }

    /** Its sound written into {@code track}, from its first step; refused where no sound is wanted. */
    boolean recording(final Path track) {
        if (!wanted()) {
            return false;
        }
        this.track = Optional.of(track);
        return true;
    }

    /** The step {@code tick}, the machine as it then is, {@code now}: its sound made, handed on and gauged. */
    void stepped(final Driven now, final Tick tick) {
        if (!made || hushed) {
            return;
        }
        final Sounding sound = sounding(now);
        final long sounded = System.nanoTime();
        final Block block = sound.stepped(now, tick);
        heard.ifPresent(gauged -> gauged.fed(System.nanoTime() - sounded, sound, block));
    }

    /**
     * Whether it is heard from now on: where it is not, its steps make no sound, and where it goes is left with
     * nothing, which the speakers fade to silence.
     */
    void heard(final boolean heard) {
        made = heard;
    }

    /** Not heard, whoever is in it, or heard again. */
    void hushed(final boolean now) {
        hushed = now;
    }

    /** The run over: the speakers or the track let go. */
    void ended() {
        sounding.ifPresent(Sounding::close);
        sounding = Optional.empty();
        opened.ifPresent(Destination::close);
        opened = Optional.empty();
    }

    /** How it is heard, made at its first step from the machine {@code now}: into the track, or the speakers. */
    private Sounding sounding(final Driven now) {
        if (sounding.isEmpty()) {
            final String tuning = System.getProperty("sound.tuning", "");
            final Destination to = track.map(new Outlets()::file).orElseGet(() -> opened.orElseGet(this::live));
            opened = Optional.empty();
            sounding = Optional.of(new Sounding(voices.heard(now.drive()), new Tunings().named(tuning)
                    .orElseThrow(() -> new IllegalArgumentException("no tuning is called " + tuning)), to));
            System.out.println("the ride heard by " + sounding.get().said());
        }
        return sounding.get();
    }

    private Destination live() {
        return new Outlets().live(wanted());
    }

    private boolean wanted() {
        return !"false".equals(System.getProperty("ride.sound", "true"));
    }
}
