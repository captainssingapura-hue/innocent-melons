package melons.innocent.powertrain.diesel.running;

import melons.innocent.core.tick.Tick;
import melons.innocent.powertrain.diesel.DieselBuild;
import melons.innocent.powertrain.diesel.TruckBuilds;
import melons.innocent.sound.core.Fourier;
import melons.innocent.sound.core.Playing;
import melons.innocent.sound.core.Spectrum;
import melons.innocent.sound.core.Voice;
import melons.innocent.sound.voices.Diesel;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.Knock;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.PistonVoice;
import melons.innocent.sound.voices.Silencer;
import melons.innocent.sound.voices.TurboVoice;
import melons.innocent.sound.voices.Voicing;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A truck's diesel heard: in its order, knocking, blown, braked, and as loud each way as trucks were measured. */
@Tag("slow")
class DieselVoiceTest {

    private static final int RATE = 48_000;
    private static final int SIZE = 65_536;
    private static final int STEPS = 300;
    private static final List<Double> SWEPT = List.of(1_200.0, 1_350.0, 1_500.0, 1_650.0, 1_800.0, 1_950.0, 2_100.0);
    private final DieselBuild build = new TruckBuilds().six();
    private final DieselVoice voice = new DieselVoice(build, new DieselMotor().motor());
    private final PistonSpec spec = voice.spec();

    @Test
    void asStrongAsItsMakerSays() {
        final var pulling = new DieselMotor().motor().pulling();
        assertEquals(1_850 * 1.3558, pulling.pull(975), 1);
        assertEquals(505, pulling.pull(1_625) * 1_625 * 2 * Math.PI / 60 / 745.7, 2);
        assertEquals(505, pulling.pull(1_430) * 1_430 * 2 * Math.PI / 60 / 745.7, 2);
    }

    /** One, five, three, six, two, four, a sixth of its cycle apart; the ends' pipes the longest. */
    @Test
    void firesInItsOrderEachIntoItsOwnPipe() {
        assertEquals(6, spec.cylinders().size());
        for (int c = 0; c < 6; c++) {
            assertEquals(120.0 * c, spec.cylinders().get(c).fires(), 1e-9);
        }
        final double[] pipes = spec.cylinders().stream().mapToDouble(c -> c.pipe().length()).toArray();
        assertEquals(pipes[0], pipes[3], 1e-9, "one's as long as six's");
        assertTrue(pipes[0] > pipes[1] && pipes[1] > pipes[2], Arrays.toString(pipes));
    }

    /** Its gas goes out after its valves begin to open, its brake's just before the top, and then some goes back in. */
    @Test
    void whatGoesThroughItsValvesIsAsItsLobesHaveIt() {
        final CylinderGas gas = new CylinderGas(build.bottom(), build.top());
        for (final double revs : new double[] {1_000, 1_500, 2_100}) {
            final CylinderGas.Went burnt = gas.burnt(revs);
            final CylinderGas.Went released = gas.released(revs);
            final CylinderGas.Went gulped = gas.gulped(revs);
            System.out.printf(Locale.ROOT, "%.0f a minute: %.2f kg/s at %.0f; braked %.2f at %.0f, then %.2f at %.0f%n",
                    revs, burnt.most(), burnt.at(), released.most(), released.at(), gulped.most(), gulped.at());
            assertTrue(burnt.at() > build.top().exhaust().times().opens() && burnt.at() < 230);
            assertTrue(released.at() > build.top().brake().times().opens() && released.at() < 720);
            assertTrue(burnt.most() > 0 && released.most() > 0 && gulped.most() < 0);
        }
        assertTrue(gas.released(2_100).most() > 2 * gas.released(1_000).most(), "harder the faster");
        assertTrue(gas.idled(600).most() < 0.25 * gas.burnt(600).most(), "gently idling");
    }

    @Test
    void itsNoteIsItsFiringsPullingAndHalfThatHalfBraked() {
        final double firing = spec.firing(1_500);
        final Spectrum pulling = heard(voice.voice(3), new EngineFacts(1_500, 1, 1));
        assertEquals(firing, pulling.hertz(pulling.strongest(20, 400)), 1);
        final Spectrum half = heard(voice.voice(3), new EngineFacts(1_500, 0, 0, 0.5));
        final Spectrum whole = heard(voice.voice(3), new EngineFacts(1_500, 0, 0, 1));
        assertTrue(half.near(firing / 2) > whole.near(firing / 2) + 20, "three of six barking");
    }

    /**
     * Trucks were measured passing by, swept through their revs: with a straight pipe some 7 dB louder braking than
     * pulling, and with a silencer about 2 dB quieter; and their exhaust, silenced, some 7 dB under all of it.
     */
    @Test
    void asLoudEachWayAsTrucksWereMeasured() {
        final PistonSpec exhaust = alone(spec);
        final PistonSpec straight = exhaust.with(new Silencer(0.00001, spec.silencer().neck(), 0.05, 420, 0.7));
        final double silenced = swept(new PistonVoice(exhaust, 3), 1) - swept(new PistonVoice(exhaust, 3), 0);
        final double open = swept(new PistonVoice(straight, 3), 1) - swept(new PistonVoice(straight, 3), 0);
        final double under = swept(voice.voice(3), 0) - swept(new PistonVoice(exhaust, 3), 0);
        System.out.printf(Locale.ROOT, "braking over pulling: silenced %.1f dB, straight %.1f; exhaust under all"
                + " %.1f%n", silenced, open, under);
        assertEquals(-2, silenced, 2);
        assertEquals(7, open, 4);
        assertEquals(7, under, 2);
    }

    /** With hardly any fuel its knock is what is heard; coasting there is none of the fuel's, and no bang. */
    @Test
    void knocksIdlingAndIsQuieterCoasting() {
        final Spectrum idle = heard(voice.voice(3), new EngineFacts(spec.idle()));
        assertTrue(loud(idle) > loud(heard(new PistonVoice(alone(spec), 3), new EngineFacts(spec.idle()))) + 10);
        assertTrue(loud(idle) < loud(heard(voice.voice(3), new EngineFacts(1_300, 1, 1))) - 12);
        assertTrue(loud(heard(voice.voice(3), new EngineFacts(1_300, 0, 0)))
                < loud(heard(voice.voice(3), new EngineFacts(1_300, 0, 0, 1))) - 2, "its brake heard");
    }

    /**
     * From its idle up it is one steady sound, not a beat felt more than heard, nor a click now and then in silence.
     */
    @Test
    void isHeardAsOneSoundTurningSlowly() {
        for (final double revs : new double[] {600, 700, 800, 900, 1_000, 1_100}) {
            for (final double worked : new double[] {0, 0.4, 1}) {
                final double[] heard = played(voice.voice(3), new EngineFacts(revs, worked, worked));
                final Spectrum spectrum = new Fourier(65_536).spectrum(heard, 48_000);
                double low = 0;
                double all = 0;
                for (int k = 1; k < spectrum.strengths().length; k++) {
                    final double strong = spectrum.strengths()[k] * spectrum.strengths()[k];
                    low += k * 48_000.0 / 65_536 < 60 ? strong : 0;
                    all += strong;
                }
                assertTrue(low < 0.5 * all, revs + ", " + worked + ": felt, " + low / all);
            }
        }
    }

    /** Its turbocharger's whistle is its air's wheel's seven blades going by, and it lets no boost go. */
    @Test
    void itsTurbochargerWhistlesAsItsBladesGoBy() {
        assertEquals(480 / (Math.PI * 0.099) * 7, voice.turbocharger().whistle(), 1);
        final DieselBoost boost = new DieselBoost(600, 1_100, 2_100);
        assertEquals(1, boost.apply(new EngineFacts(1_300, 1, 1)).boost(), 1e-9);
        assertEquals(0, boost.apply(new EngineFacts(600)).boost(), 1e-9);
        assertTrue(boost.apply(new EngineFacts(1_800, 0, 0, 1)).boost() > 0.5, "its brake turns it");
        assertTrue(new TurboVoice(voice.turbocharger(), 1).spec().dump() == 0);
    }

    @Test
    void silentStoppedWithinFullScaleAndTheSameEachTime() {
        for (final double s : played(voice.voice(3), new EngineFacts(0))) {
            assertEquals(0, s, 1e-9);
        }
        for (final double revs : SWEPT) {
            for (final EngineFacts facts : List.of(new EngineFacts(revs, 1, 1), new EngineFacts(revs, 0, 0, 1))) {
                assertTrue(Arrays.stream(played(voice.voice(3), facts)).allMatch(s -> Math.abs(s) <= 1), facts + "");
            }
        }
        final EngineFacts braked = new EngineFacts(1_700, 0, 0, 1);
        assertArrayEquals(played(voice.voice(5), braked), played(voice.voice(5), braked));
    }

    /** {@code of} with only its exhaust heard. */
    private PistonSpec alone(final PistonSpec of) {
        final Diesel d = of.diesel().orElseThrow();
        return new PistonSpec(of.name(), of.cycle(), of.cylinders(), of.silencer(), of.tail(), of.intake(), of.idle(),
                of.limit(), of.blowdown(), of.intakeOpen(), of.turbine(), new Voicing(of.voicing().exhaust(), 0, 0,
                        of.voicing().over()),
                Optional.of(new Diesel(d.fired(), d.idling(), d.braked(), new Knock(0, 0, 0, 0, d.knock().notes()))));
    }

    /** How loud {@code heard} is as an ear has it, through its revs: braked, or pulling its hardest. */
    private double swept(final Voice<EngineFacts, ?> heard, final double braking) {
        final double all = SWEPT.stream().mapToDouble(revs -> Math.pow(10, loud(heard(heard, braking > 0
                ? new EngineFacts(revs, 0, 0, braking) : new EngineFacts(revs, 1, 1))) / 10)).sum();
        return 10 * Math.log10(all / SWEPT.size());
    }

    /** How loud, in decibels, each note counted as an ear does: the A weighting. */
    private double loud(final Spectrum heard) {
        double all = 0;
        for (int k = 1; k < heard.bins(); k++) {
            final double q = heard.hertz(k) * heard.hertz(k);
            final double high = 12_194.0 * 12_194;
            final double ear = 1.2589 * high * q * q / ((q + 20.6 * 20.6) * Math.sqrt((q + 107.7 * 107.7)
                    * (q + 737.9 * 737.9)) * (q + high));
            all += Math.pow(Math.pow(10, heard.decibels(k) / 20) * ear, 2);
        }
        return 10 * Math.log10(all);
    }

    private Spectrum heard(final Voice<EngineFacts, ?> heard, final EngineFacts facts) {
        final double[] all = played(heard, facts);
        return new Fourier(SIZE).spectrum(Arrays.copyOfRange(all, all.length - SIZE, all.length), RATE);
    }

    private <S> double[] played(final Voice<EngineFacts, S> heard, final EngineFacts facts) {
        final Playing<EngineFacts, S> playing = new Playing<>(heard, facts);
        final double[] all = new double[STEPS * RATE / 120];
        for (int k = 0; k < STEPS; k++) {
            playing.next(facts, new Tick(k, 120)).copied(all, k * RATE / 120);
        }
        return all;
    }
}
