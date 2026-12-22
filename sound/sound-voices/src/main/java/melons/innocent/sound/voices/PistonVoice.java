package melons.innocent.sound.voices;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Chance;
import melons.innocent.sound.core.Rate;
import melons.innocent.sound.core.Sounded;
import melons.innocent.sound.core.Voice;

/**
 * A piston engine's voice, worked out sample by sample from what it is ({@link PistonSpec}) and what it is told
 * ({@link EngineFacts}), never a recording sped up.
 *
 * <ul>
 *   <li>The crank turns at the revs; as it comes to each cylinder's place in the cycle, that cylinder fires
 *       ({@link Fired}): a gush of gas into its pipe, rising fast and dying away, rough with turbulence, as strong as
 *       the charge it burnt; and, with the intake open a little later, a pull on the intake.</li>
 *   <li>Each gush travels down its cylinder's pipe ({@link Tube}), part of it thrown back where the pipes meet, so
 *       each pipe rings at its own note; the pipes meet in the silencer, a chamber that passes what is under its own
 *       note ({@link Silencer}); then down the tail and out into the air, the air taking more of the higher. Where a
 *       turbine is fitted ({@link Turbine}), the pipes meet at it first: it takes a share of each pulse and blunts
 *       what is left.</li>
 *   <li>The firings' thump comes through the engine itself too, low.</li>
 *   <li>The intake rings in its own tube with the throttle open, rougher the faster it turns.</li>
 *   <li>Off the throttle, the overrun's weak, uneven pulses and its pops; at the limit, the fuel cut.</li>
 *   <li>Worked hard, it is driven into a soft limit: louder and harsher.</li>
 * </ul>
 *
 * <p>The facts are eased across a step's samples, and chance is drawn from the seed, the step and the sample, so the
 * same state and facts give the same samples whoever works them out and however the steps are grouped. Only the strict
 * functions are used, and the square root, which every machine rounds alike.
 *
 * <p>Its figures for loudness and colour (the shares below) are Claude's, set by eye on its spectrum and by ear.
 */
public final class PistonVoice implements Voice<EngineFacts, PistonState> {

    private static final int RASP = 0;
    private static final int BANG = 2;
    private static final int BODY = 4;
    private static final int CHAMBER = 6;
    private static final int HISS = 8;
    private static final int AIRBOX = 10;
    private static final int OUT = 12;
    private static final int DC_IN = 14;
    private static final int DC_OUT = 15;
    private static final int RADIATED = 16;
    private static final int TURBINE = 17;
    private static final int MEMORY = 19;
    /** The shortest a gush is, and the longest, in seconds; and the longest an intake's pull. */
    private static final double SHORTEST = 0.0006;
    private static final double LONGEST = 0.006;
    private static final double PULL = 0.02;
    /**
     * A gush of the usual length, in seconds: a shorter one, the revs higher, is stronger, its gas out more quickly,
     * though not as much stronger as it is shorter, the pipe's walls taking some of it.
     */
    private static final double GUSH = 0.003;
    private static final double SHARPER = 0.7;
    /** How long a bang in the pipe lasts, in seconds. */
    private static final double BANGING = 0.008;
    /** How much rough gas comes with a gush, against the gush itself. */
    private static final double ROUGH = 0.8;
    /** How much the air takes the higher more as it leaves the tail: the open end's push on the air. */
    private static final double RADIATES = 1.5;
    /** How the whole is scaled; how the exhaust, the thump and the intake are mixed is the spec's ({@link Voicing}). */
    private static final double GAIN = 1.8;
    /** How hard the soft limit is driven, worked flat out. */
    private static final double DRIVEN = 2;

    private final PistonSpec spec;
    private final Rate rate;
    private final Fired fired;
    private final Chance chance;
    private final Filter rasp;
    private final Filter bang;
    private final Filter body;
    private final Filter chamber;
    private final Filter hiss;
    private final Filter airbox;
    private final Filter out;
    private final Filter turbine;
    private final double held;

    /** {@code spec}'s voice at {@code rate}, its chances drawn from {@code seed}. */
    public PistonVoice(final PistonSpec spec, final Rate rate, final long seed) {
        this.spec = spec;
        this.rate = rate;
        this.chance = new Chance(seed);
        this.fired = new Fired(spec, chance);
        this.rasp = new Filter(3_000, 0.7, rate);
        this.bang = new Filter(1_800, 0.7, rate);
        this.body = new Filter(160, 0.7, rate);
        this.chamber = new Filter(spec.silencer().note(), spec.silencer().q(), rate);
        this.hiss = new Filter(3 * spec.intake().note(), 1.2, rate);
        this.airbox = new Filter(700, 0.7, rate);
        this.out = new Filter(9_000, 0.7, rate);
        this.turbine = new Filter(spec.turbine().corner(), 0.6, rate);
        // a high pass at 15 Hz, of one pole: no creeping off centre
        this.held = 1 - 2 * StrictMath.PI * 15 / rate.samples();
    }

    /** {@code spec}'s voice at 48,000 samples a second, its chances from {@code seed}. */
    public PistonVoice(final PistonSpec spec, final long seed) {
        this(spec, new Rate(), seed);
    }

    /** The engine it is the voice of. */
    public PistonSpec spec() {
        return spec;
    }

    @Override
    public PistonState rest() {
        final List<Rails> pipes = new ArrayList<>();
        spec.cylinders().forEach(c -> pipes.add(c.pipe().still(rate.samples())));
        return new PistonState(0, List.of(), pipes, spec.tail().still(rate.samples()),
                spec.intake().still(rate.samples()), new double[MEMORY]);
    }

    @Override
    public Sounded<PistonState> sounded(final PistonState before, final EngineFacts was, final EngineFacts now,
                                        final Tick tick) {
        if (tick.rate() != rate.steps()) {
            throw new IllegalArgumentException("a voice of " + rate.steps() + " steps a second, not " + tick.rate());
        }
        final Working working = new Working(before);
        final int n = rate.perStep();
        final double[] samples = new double[n];
        for (int i = 0; i < n; i++) {
            final double share = (i + 1.0) / n;
            final double revs = was.revs() + (now.revs() - was.revs()) * share;
            final double throttle = was.throttle() + (now.throttle() - was.throttle()) * share;
            final double load = was.load() + (now.load() - was.load()) * share;
            turned(working, revs, throttle, load, tick.count(), i);
            samples[i] = sample(working, revs, throttle, load, tick.count(), i);
        }
        return new Sounded<>(working.kept(), new Block(samples));
    }

    /** The crank a sample on, at {@code revs}: each cylinder whose firing, or whose intake opening, it passes. */
    private void turned(final Working working, final double revs, final double throttle, final double load,
                        final long step, final int at) {
        if (revs <= 0) {
            return;
        }
        final double was = working.crank;
        final double cycle = spec.cycle();
        working.crank = (was + 6 * revs / rate.samples()) % cycle;
        for (int c = 0; c < spec.cylinders().size(); c++) {
            final double fires = spec.cylinders().get(c).fires();
            if (passed(was, working.crank, fires)) {
                final Fired.Shot shot = fired.shot(c, revs, throttle, load, step, at);
                final double lasts = Math.clamp(spec.blowdown() / (6 * revs), SHORTEST, LONGEST);
                final double gush = shot.gush() * StrictMath.pow(GUSH / lasts, SHARPER);
                working.started(Pulse.Of.FIRING, c, 0, rate.of(lasts), gush);
                working.started(Pulse.Of.POP, c, 0, rate.of(BANGING), shot.bang());
            }
            if (passed(was, working.crank, (fires + spec.intakeOpen()) % cycle)) {
                final double pulls = Math.min(PULL, 180 / (6 * revs));
                working.started(Pulse.Of.INTAKE, c, 0, rate.of(pulls), throttle * (0.3 + 0.7 * share(revs)));
            }
        }
    }

    /** Whether the crank, going from {@code was} to {@code is}, has passed {@code mark}, round the cycle's end too. */
    private boolean passed(final double was, final double is, final double mark) {
        return is >= was ? mark > was && mark <= is : mark > was || mark <= is;
    }

    /** How far up its range {@code revs} is, from nought at its idle to one at its limit. */
    private double share(final double revs) {
        return Math.clamp((revs - spec.idle()) / (spec.limit() - spec.idle()), 0, 1);
    }

    /** One sample: the pulses into the pipes, the pipes into the chamber and out of the tail, the intake, mixed. */
    private double sample(final Working working, final double revs, final double throttle, final double load,
                          final long step, final int at) {
        final double[] memory = working.memory;
        final double rough = rasp.low(chance.signed(step, at, 0), memory, RASP);
        Arrays.fill(working.into, 0);
        double thump = 0;
        double pull = 0;
        double banged = 0;
        for (int p = 0; p < working.pulses(); p++) {
            final double x = working.through(p);
            final double strong = working.strength(p);
            switch (working.of(p)) {
                case FIRING -> {
                    final double gush = x < 1 ? 6.75 * x * (1 - x) * (1 - x) : 0;
                    final double fading = (1.5 - x) / 1.5;
                    working.into[working.cylinder(p)] += strong * (gush + ROUGH * fading * fading * rough);
                    thump += strong * gush;
                }
                case INTAKE -> pull -= strong * 4 * x * (1 - x);
                case POP -> banged += strong * (1 - x) * (1 - x) * (1 - x);
            }
        }
        working.aged();
        final double popped = spec.voicing().pops() * popped(banged, memory, step, at);
        return mixed(working, exhaust(working, popped), body.low(thump, memory, BODY),
                intake(working, pull, revs, throttle, step, at), throttle, load);
    }

    /** A bang in the pipe, its rough gas smoothed; nothing, where none is under way and the last has died away. */
    private double popped(final double banged, final double[] memory, final long step, final int at) {
        if (banged == 0 && Math.abs(memory[BANG]) < 1e-12 && Math.abs(memory[BANG + 1]) < 1e-12) {
            memory[BANG] = 0;
            memory[BANG + 1] = 0;
            return 0;
        }
        return bang.low(banged * chance.signed(step, at, 1), memory, BANG);
    }

    /**
     * What leaves the tail: the pipes met, through the turbine where one is fitted, in the chamber, a bang in the pipe
     * added, down the tail, into the air.
     */
    private double exhaust(final Working working, final double popped) {
        double met = 0;
        for (int c = 0; c < working.pipes.size(); c++) {
            met += working.pipes.get(c).passed(working.into[c], spec.cylinders().get(c).pipe());
        }
        if (spec.turbine().fitted()) {
            met = (1 - spec.turbine().takes()) * turbine.low(met, working.memory, TURBINE);
        }
        final double chambered = chamber.low(met, working.memory, CHAMBER) + 0.3 * met;
        final double tail = working.tail.passed(chambered + popped, spec.tail());
        final double radiated = tail + RADIATES * (tail - working.memory[RADIATED]);
        working.memory[RADIATED] = tail;
        return radiated;
    }

    /** What the intake gives: the pulls and the rush of air in its tube, through the airbox, with the throttle open. */
    private double intake(final Working working, final double pull, final double revs, final double throttle,
                          final long step, final int at) {
        final double rush = 0.2 * throttle * share(revs) * hiss.band(chance.signed(step, at, 2), working.memory, HISS);
        final double rung = working.intake.passed(pull + rush, spec.intake());
        return airbox.low(rung, working.memory, AIRBOX) * (0.2 + 0.8 * throttle);
    }

    /** The parts mixed, driven into the soft limit as hard as it is worked, smoothed, and kept off centre. */
    private double mixed(final Working working, final double exhaust, final double thump, final double breath,
                         final double throttle, final double load) {
        final double[] memory = working.memory;
        final double drive = 1 + DRIVEN * throttle * load;
        final Voicing voicing = spec.voicing();
        final double sum = voicing.exhaust() * exhaust + voicing.thump() * thump + voicing.breath() * breath;
        final double limited = soft(drive * sum) / Math.sqrt(drive);
        final double smooth = out.low(limited, memory, OUT);
        final double centred = smooth - memory[DC_IN] + held * memory[DC_OUT];
        memory[DC_IN] = smooth;
        memory[DC_OUT] = centred;
        return GAIN * centred;
    }

    /** A soft limit: nearly as it is when small, bending smoothly to one by three, a rational form of tanh. */
    private double soft(final double x) {
        if (x >= 3) {
            return 1;
        }
        if (x <= -3) {
            return -1;
        }
        final double xx = x * x;
        return x * (27 + xx) / (27 + 9 * xx);
    }
}
