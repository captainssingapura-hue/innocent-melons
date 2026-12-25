package melons.innocent.sound.voices;

import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Chance;
import melons.innocent.sound.core.Rate;
import melons.innocent.sound.core.Sounded;
import melons.innocent.sound.core.Voice;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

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
 *   <li>A diesel has its own ways ({@link Diesel}): it knocks, its block ringing, it breathes with its pedal up as with
 *       it down, and its brake barks.</li>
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
    private static final int CENTRE = 14;
    private static final int RADIATED = 16;
    private static final int TURBINE = 17;
    private static final int PACKING = 19;
    private static final int FLOW = 21;
    private static final int MEMORY = 23;
    /** How much rough gas comes with a gush, against the gush itself. */
    private static final double ROUGH = 0.8;
    /** How much with what a diesel's brake lets out, its way so narrow that it goes as fast as sound. */
    private static final double HISSING = 2;
    /** How much the air takes the higher more as it leaves the tail: the open end's push on the air. */
    private static final double RADIATES = 1.5;
    /** How the whole is scaled; how the exhaust, the thump and the intake are mixed is the spec's ({@link Voicing}). */
    private static final double GAIN = 1.8;
    /** How hard the soft limit is driven, worked flat out. */
    private static final double DRIVEN = 2;

    private final PistonSpec spec;
    private final Rate rate;
    private final Cranked cranked;
    private final Optional<Ringing> ringing;
    private final Chance chance;
    private final Filter rasp;
    private final Filter bang;
    private final Filter body;
    private final Filter chamber;
    private final Filter hiss;
    private final Filter airbox;
    private final Filter out;
    private final Filter turbine;
    private final Filter packing;
    private final double held;

    /** {@code spec}'s voice at {@code rate}, its chances drawn from {@code seed}. */
    public PistonVoice(final PistonSpec spec, final Rate rate, final long seed) {
        this.spec = spec;
        this.rate = rate;
        this.chance = new Chance(seed);
        this.cranked = new Cranked(spec, rate, new Fired(spec, chance), chance);
        this.ringing = spec.diesel().map(diesel -> new Ringing(diesel.knock().notes(), rate, MEMORY));
        this.rasp = new Filter(3_000, 0.7, rate);
        this.bang = new Filter(1_800, 0.7, rate);
        this.body = new Filter(160, 0.7, rate);
        this.chamber = new Filter(spec.silencer().note(), spec.silencer().q(), rate);
        this.hiss = new Filter(3 * spec.intake().note(), 1.2, rate);
        this.airbox = new Filter(700, 0.7, rate);
        this.out = new Filter(9_000, 0.7, rate);
        this.turbine = new Filter(spec.turbine().corner(), 0.6, rate);
        this.packing = new Filter(spec.silencer().dulls(), 0.6, rate);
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
                spec.intake().still(rate.samples()),
                new double[MEMORY + ringing.map(Ringing::memory).orElse(0)]);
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
            working.told(was, now, (i + 1.0) / n);
            cranked.turned(working, tick.count(), i);
            samples[i] = sample(working, tick.count(), i);
        }
        return new Sounded<>(working.kept(), new Block(samples));
    }

    /** One sample: the pulses into the pipes, the pipes into the chamber and out of the tail, the intake, mixed. */
    private double sample(final Working working, final long step, final int at) {
        final double[] memory = working.memory;
        final double rough = rasp.low(chance.signed(step, at, 0), memory, RASP);
        Arrays.fill(working.into, 0);
        double thump = 0;
        double pull = 0;
        double banged = 0;
        double struck = 0;
        for (int p = 0; p < working.pulses(); p++) {
            final double x = working.through(p);
            final double strong = working.strength(p);
            switch (working.of(p)) {
                case FIRING, BRAKED -> {
                    final double gush = x < 1 ? 6.75 * x * (1 - x) * (1 - x) : 0;
                    final double fading = (1.5 - x) / 1.5;
                    final double rushes = working.of(p) == Pulse.Of.BRAKED ? HISSING : ROUGH;
                    working.into[working.cylinder(p)] += strong * (gush + rushes * fading * fading * rough);
                    thump += strong * gush;
                }
                case INTAKE -> pull -= strong * 4 * x * (1 - x);
                case POP -> banged += strong * (1 - x) * (1 - x) * (1 - x);
                case KNOCK -> struck += strong * (1 - x) * (1 - x);
            }
        }
        working.aged();
        final double popped = spec.voicing().pops() * popped(banged, memory, step, at);
        final Voicing voicing = spec.voicing();
        final double sum = voicing.exhaust() * exhaust(working, popped) + voicing.thump() * body.low(thump, memory,
                BODY) + voicing.breath() * intake(working, pull, step, at);
        return mixed(working, ringing.isEmpty() ? sum
                : sum + ringing.get().rung(struck, chance.signed(step, at, 3), memory));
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
     * added, down the tail, into the air. What of it only streams out steadily is taken off a diesel, which lets out so
     * much, so evenly, and any other said to be so, for that is not heard.
     */
    private double exhaust(final Working working, final double popped) {
        double met = 0;
        for (int c = 0; c < working.pipes.size(); c++) {
            met += working.pipes.get(c).passed(working.into[c], spec.cylinders().get(c).pipe());
        }
        if (spec.turbine().fitted()) {
            met = (1 - spec.turbine().takes()) * turbine.low(met, working.memory, TURBINE);
        }
        final double chambered = chamber.low(met, working.memory, CHAMBER)
                + 0.3 * (spec.silencer().packed() ? packing.low(met, working.memory, PACKING) : met);
        final double tail = working.tail.passed(chambered + popped, spec.tail());
        final double radiated = tail + RADIATES * (tail - working.memory[RADIATED]);
        working.memory[RADIATED] = tail;
        return ringing.isPresent() || spec.voicing().centred() ? centred(radiated, working.memory, FLOW) : radiated;
    }

    /**
     * What the intake gives: the pulls and the rush of air in its tube, through the airbox, with the throttle open; a
     * diesel's always is.
     */
    private double intake(final Working working, final double pull, final long step, final int at) {
        final double throttle = ringing.isEmpty() ? working.throttle : 1;
        final double rush = 0.2 * throttle * cranked.share(working.revs)
                * hiss.band(chance.signed(step, at, 2), working.memory, HISS);
        final double rung = working.intake.passed(pull + rush, spec.intake());
        return airbox.low(rung, working.memory, AIRBOX) * (0.2 + 0.8 * throttle);
    }

    /** {@code sum} of its parts driven into the soft limit as hard as it is worked, smoothed, and kept off centre. */
    private double mixed(final Working working, final double sum) {
        final double[] memory = working.memory;
        final double drive = 1 + DRIVEN * working.throttle * working.load;
        final double limited = soft(drive * sum) / Math.sqrt(drive);
        final double smooth = out.low(limited, memory, OUT);
        return GAIN * centred(smooth, memory, CENTRE);
    }

    /** {@code x} kept off centre no longer than it is heard for, its memory at {@code slot} and the next. */
    private double centred(final double x, final double[] memory, final int slot) {
        final double centred = x - memory[slot] + held * memory[slot + 1];
        memory[slot] = x;
        memory[slot + 1] = centred;
        return centred;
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
