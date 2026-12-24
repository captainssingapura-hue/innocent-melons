package melons.innocent.glm.voice;

import java.util.ArrayList;
import java.util.List;
import melons.innocent.glm.engine.EngineFigures;
import melons.innocent.glm.engine.EngineRange;
import melons.innocent.glm.engine.Firing;
import melons.innocent.sound.voices.Cylinder;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.PistonVoice;
import melons.innocent.sound.voices.Silencer;
import melons.innocent.sound.voices.Tube;
import melons.innocent.sound.voices.Turbine;
import melons.innocent.sound.voices.Voicing;

/**
 * The GLM platform's V6 as the sound engine hears it in a car, a piston voice's spec made from the platform's own
 * description: when each cylinder fires from its {@link Firing} (its split pins fire it every 120 degrees, 1-4-3-6-2-5,
 * the banks taking turns), each cylinder's pipe as long as its runner from its port and its bank's own pipe after it,
 * the farther a cylinder from where its bank's runners gather the longer its runner, by the block's own spacing.
 *
 * <ul>
 *   <li>Breathing freely, as the large SUV has it: each bank's runners gather at the back of its bank into its own
 *       downpipe, the second bank's the longer, crossing under; the two meet before the one silencer and the tail.</li>
 *   <li>Turbocharged, as the saloon has it: the turbine sits in the V, its two scrolls one to a bank, so each runner
 *       is short, as far as its cylinder from the V's middle, and the banks meet at the turbine; one pipe after it,
 *       the longer for the turbine and its downpipe, to the same silencer; the intake longer, through the compressor
 *       and the charge's cooler.</li>
 * </ul>
 *
 * <p>Estimates, Claude's, all here, as no car of the platform states its exhaust: how fast sound goes in the gas (500
 * m/s in the hot pipes, 420 in the cooler tail, 343 in the air drawn in), as the twin's; the runners 35 cm before the
 * cylinder's distance to its bank's back end, freely, and 22 cm before its distance from the V's middle, turbocharged;
 * the downpipes 85 and 105 cm; the tail 3.6 m from where the banks meet, 3.9 m from the turbine; the silencer 22 litres
 * with a tail 6 cm across and 45 cm long after it; the intake 55 cm, 90 turbocharged; the second bank firing 0.97 as
 * strongly as the first; the idle and the limit, 800 and 6,500, the drivetrain's own, so its overrun reckons from where
 * the car truly idles; the exhaust's first gush 60 degrees of crank, and the intake opening 360 degrees after its
 * cylinder fires, as the twin's; and how it is mixed, what leaves its tail 3, its thump 0.3 and its intake 0.55 (0.3
 * turbocharged, the compressor and the cooler between), its bangs on the overrun 0.3 as strong as the twin's, so as
 * loud as the twin's through its louder exhaust, set by the spectrum so its exhaust is what is mostly heard, as a
 * car's is, where the twin's mixing left a car's six pulses a hum under its thump.
 *
 * @param figures the V6's figures
 */
public record V6Voice(EngineFigures figures) {

    private static final double HOT = 500;
    private static final double WARM = 420;
    private static final double AIR = 343;
    private static final double METRE = 100;
    private static final double RUNNER = 35;
    private static final double SCROLL = 22;
    private static final double DOWNPIPE = 85;
    private static final double CROSSING = 105;
    private static final double TAIL = 360;
    private static final double BLOWN_TAIL = 390;
    private static final double ROOM = 0.022;
    private static final double TAIL_ACROSS = 6;
    private static final double TAIL_AFTER = 45;
    private static final double INTAKE = 55;
    private static final double BLOWN_INTAKE = 90;
    private static final double SECOND = 0.97;
    private static final double IDLE = 800;
    private static final double LIMIT = 6_500;
    private static final double EXHAUST = 3;
    private static final double THUMP = 0.3;
    private static final double BREATH = 0.55;
    private static final double BLOWN_BREATH = 0.3;
    private static final double POPS = 0.3;

    /** The range's V6. */
    public V6Voice() {
        this(new EngineRange().v6());
    }

    /** Its spec, breathing freely: each bank's runners into its own downpipe, the banks met before the silencer. */
    public PistonSpec spec() {
        return spec(false, TAIL, INTAKE, new Turbine(), new Voicing(EXHAUST, THUMP, BREATH, POPS));
    }

    /** Its spec turbocharged, the banks met at {@code turbine} in the V, through its scrolls. */
    public PistonSpec turbocharged(final Turbine turbine) {
        return spec(true, BLOWN_TAIL, BLOWN_INTAKE, turbine, new Voicing(EXHAUST, THUMP, BLOWN_BREATH, POPS));
    }

    /** Its voice breathing freely, its chances drawn from {@code seed}. */
    public PistonVoice voice(final long seed) {
        return new PistonVoice(spec(), seed);
    }

    /** Its voice through {@code turbine}, its chances drawn from {@code seed}. */
    public PistonVoice voice(final Turbine turbine, final long seed) {
        return new PistonVoice(turbocharged(turbine), seed);
    }

    /** Its firing, as its crank and cam make it. */
    public Firing firing() {
        return new Firing(figures);
    }

    private PistonSpec spec(final boolean blown, final double tail, final double intake, final Turbine turbine,
                            final Voicing voicing) {
        final Firing firing = firing();
        final int first = firing.order().getFirst();
        final double from = firing.fires(firing.bank(first), firing.k(first));
        final List<Cylinder> cylinders = new ArrayList<>();
        for (final int n : firing.order()) {
            final int bank = firing.bank(n);
            final double fires = (firing.fires(bank, firing.k(n)) - from + Firing.CYCLE) % Firing.CYCLE;
            cylinders.add(new Cylinder(fires, pipe(blown, bank, firing.k(n)), bank == 0 ? 1 : SECOND));
        }
        final double neck = Math.PI * TAIL_ACROSS * TAIL_ACROSS / 4 / (METRE * METRE);
        final Silencer silencer = new Silencer(ROOM, neck, TAIL_AFTER / METRE, WARM, 1.2);
        final Tube out = new Tube(tail / METRE, WARM, -0.4, -0.85, 0.5);
        final Tube in = new Tube(intake / METRE, AIR, 0.9, -0.85, 0.6);
        return new PistonSpec(blown ? "the GLM V6, turbocharged" : "the GLM V6", Firing.CYCLE, cylinders, silencer,
                out, in, IDLE, LIMIT, 60, 360, turbine, voicing);
    }

    /**
     * Bank {@code bank}'s cylinder {@code k}'s pipe: its runner and, breathing freely, its bank's downpipe; from a shut
     * valve, where the pipes meet less than open.
     */
    private Tube pipe(final boolean blown, final int bank, final int k) {
        final double last = figures.perBank() - 1;
        final double runner = blown ? SCROLL + Math.abs(k - last / 2) * figures.spacing()
                : RUNNER + (last - k) * figures.spacing() + bank * figures.offset()
                + (bank == 0 ? DOWNPIPE : CROSSING);
        return new Tube(runner / METRE, HOT, 0.9, -0.5, 0.6);
    }
}
