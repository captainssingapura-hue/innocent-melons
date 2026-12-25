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
 *   <li>Off the throttle, the overrun's weak pulses; at the limit, the fuel cut.</li>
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
    private static final int BODY = 2;
    private static final int CHAMBER = 4;
    private static final int HISS = 6;
    private static final int AIRBOX = 8;
    private static final int OUT = 10;
    private static final int CENTRE = 12;
    private static final int RADIATED = 14;
    private static final int TURBINE = 15;
    private static final int PACKING = 17;
    private static final int FLOW = 19;
    private static final int MEMORY = 21;
    /** How much the air takes the higher more as it leaves the tail: the open end's push on the air. */
    private static final double RADIATES = 1.5;
    /** How the whole is scaled; how the exhaust, the thump and the intake are mixed is the spec's ({@link Voicing}). */
    private static final double GAIN = 1.8;
    /** How hard the soft limit is driven, worked flat out. */
    private static final double DRIVEN = 2;

    private final PistonSpec spec;
    private final Rate rate;
    private final Cranked cranked;
    private final Gushing gushing;
    private final Optional<Ringing> ringing;
    private final Chance chance;
    private final Filter rasp;
    private final Filter body;
    private final Filter chamber;
    private final Filter hiss;
    private final Filter airbox;
    private final Filter out;
    private final Filter turbine;
    private final Filter packing;
    private final double held;
    private final double gives;

    /** {@code spec}'s voice at {@code rate}, its chances drawn from {@code seed}. */
    public PistonVoice(final PistonSpec spec, final Rate rate, final long seed) {
        this.spec = spec;
        this.rate = rate;
        this.chance = new Chance(seed);
        this.gushing = new Gushing(rate);
        this.cranked = new Cranked(spec, rate, new Fired(spec, chance), chance);
        this.ringing = spec.diesel().map(diesel -> new Ringing(diesel.knock(), rate, MEMORY));
        this.rasp = new Filter(3_000, 0.7, rate);
        this.body = new Filter(160, 0.7, rate);
        this.chamber = new Filter(spec.silencer().note(), spec.silencer().q(), rate);
        this.hiss = new Filter(3 * spec.intake().note(), 1.2, rate);
        this.airbox = new Filter(700, 0.7, rate);
        this.out = new Filter(9_000, 0.7, rate);
        this.turbine = new Filter(spec.turbine().corner(), 0.6, rate);
        this.packing = new Filter(spec.silencer().dulls(), 0.6, rate);
        // high passes, of one pole: no creeping off centre; and what an open end hardly gives off
        this.held = 1 - 2 * StrictMath.PI * 15 / rate.samples();
        this.gives = 1 - 2 * StrictMath.PI * spec.voicing().over() / rate.samples();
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
        double struck = 0;
        for (int p = 0; p < working.pulses(); p++) {
            final double x = working.through(p);
            final double strong = working.strength(p);
            switch (working.of(p)) {
                case FIRING, BRAKED -> {
                    final double gush = gushing.gush(x, working.width(p));
                    working.into[working.cylinder(p)] += strong * (gush + rough * gushing.rough(x, working.width(p),
                            working.of(p) == Pulse.Of.BRAKED));
                    thump += strong * gush;
                }
                case INTAKE -> pull -= strong * 4 * x * (1 - x);
                case KNOCK -> struck += strong * (1 - x) * (1 - x);
            }
        }
        working.aged();
        final Voicing voicing = spec.voicing();
        final double sum = voicing.exhaust() * exhaust(working) + voicing.thump() * body.low(thump, memory,
                BODY) + voicing.breath() * intake(working, pull, step, at);
        final double given = voicing.over() > 0 ? centred(sum, gives, memory, FLOW) : sum;
        return mixed(working, ringing.isEmpty() ? given : given + ringing.get().rung(struck,
                working.revs / spec.limit(), chance.signed(step, at, 3), memory));
    }

    /**
     * What leaves the tail: the pipes met, through the turbine where one is fitted, in the chamber,
     * down the tail, into the air.
     */
    private double exhaust(final Working working) {
        double met = 0;
        for (int c = 0; c < working.pipes.size(); c++) {
            met += working.pipes.get(c).passed(working.into[c], spec.cylinders().get(c).pipe());
        }
        if (spec.turbine().fitted()) {
            met = (1 - spec.turbine().takes()) * turbine.low(met, working.memory, TURBINE);
        }
        final double chambered = chamber.low(met, working.memory, CHAMBER)
                + 0.3 * (spec.silencer().packed() ? packing.low(met, working.memory, PACKING) : met);
        final double tail = working.tail.passed(chambered, spec.tail());
        final double radiated = tail + RADIATES * (tail - working.memory[RADIATED]);
        working.memory[RADIATED] = tail;
        return radiated;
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
        return GAIN * centred(smooth, held, memory, CENTRE);
    }

    /** {@code x} kept off centre no longer than it is heard for, its memory at {@code slot} and the next. */
    private double centred(final double x, final double keeps, final double[] memory, final int slot) {
        final double centred = x - memory[slot] + keeps * memory[slot + 1];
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
