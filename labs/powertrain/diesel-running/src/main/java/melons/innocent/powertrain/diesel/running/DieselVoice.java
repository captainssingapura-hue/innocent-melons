package melons.innocent.powertrain.diesel.running;

import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.alone.Pipes;
import melons.innocent.powertrain.alone.Plumbing;
import melons.innocent.powertrain.diesel.DieselBuild;
import melons.innocent.powertrain.diesel.DieselFigures;
import melons.innocent.powertrain.parts.BladedWheel;
import melons.innocent.powertrain.parts.TurboManifold;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.sound.voices.BlownVoice;
import melons.innocent.sound.voices.Cylinder;
import melons.innocent.sound.voices.Diesel;
import melons.innocent.sound.voices.Gust;
import melons.innocent.sound.voices.Knock;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.PistonVoice;
import melons.innocent.sound.voices.Turbine;
import melons.innocent.sound.voices.TurboVoice;
import melons.innocent.sound.voices.Turbocharger;
import melons.innocent.sound.voices.Voicing;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A truck's diesel as the sound engine hears it, from what it is made to: its cylinders firing in their order, each
 * into a pipe as long as its own way along the manifold to the turbocharger under its middle; what goes through its
 * valves, pulling and braked, as {@link CylinderGas} works it out from its lobes; its air drawn as its inlet lobes have
 * it; and its turbocharger whistling as its air's wheel's blades go by.
 *
 * <p>Its knock is between 500 and 5,000 Hz and strongest at some 2,000, as diesels are measured. How loud each thing is
 * against the rest is set by trucks measured passing by: with a silencer an engine's exhaust is some 7 dB under the
 * whole truck, and its brake a decibel or two quieter than pulling; with a straight pipe the brake is some 7 dB louder.
 *
 * <p>Claude's estimates, all the rest: over what note what cleans its gas soaks up the rest; the pipe from its
 * turbocharger to what cleans its gas, how much room that has, and the stack after it, for none of those is made yet;
 * how long its way in is; how much its turbine takes; the notes its block rings at, and how
 * loud its gears and pumps whir; that what it gives off fades under 65 Hz; and that its air's wheel's rim goes
 * at 480 m/s flat out.
 *
 * @param build all the engine is made to
 * @param motor how it pulls
 */
public record DieselVoice(DieselBuild build, Motor motor) {

    private static final Pipes PIPES = new Pipes(12, 12, 12, 420, 0.12, 12.7, 200, 180);
    private static final Turbine TURBINE = new Turbine(0.35, 900);
    private static final Knock KNOCK = new Knock(0.35, 0.7, 0.35, 0.08, List.of(new Knock.Note(900, 1.2,
            0.9), new Knock.Note(2_000, 1.6, 0.8), new Knock.Note(3_600, 2, 0.25)));
    private static final Voicing VOICING = new Voicing(20, 0.1, 0.12, 65);
    private static final double CYCLE = 720;
    /**
     * How much of a gust's length more than half of it goes through in, as the voice shapes one; and where its most
     * is.
     */
    private static final double HALF = 0.577;
    private static final double MOST = 1.0 / 3;
    /** How fast it is worked out at for how strong a gust is, and for how long one lasts. */
    private static final double RATED = 1_625;
    private static final double MIDDLING = 1_500;
    private static final double RIM = 48_000;
    private static final double DULLS = 350;

    /** Its engine's spec. */
    public PistonSpec spec() {
        final DieselFigures figures = build.bottom();
        final Plumbing plumbing = new Plumbing(PIPES);
        final TurboManifold manifold = build.breathing().exhaust();
        final double middle = figures.main(figures.cylinders().count() / 2);
        final List<Cylinder> cylinders = new ArrayList<>();
        for (final int n : figures.cylinders().order()) {
            final double way = Math.abs(figures.along(n - 1) - middle) + manifold.foot().v() + PIPES.port();
            cylinders.add(new Cylinder(cylinders.size() * CYCLE / figures.cylinders().count(), plumbing.hot(way), 1));
        }
        return new PistonSpec("the truck's diesel", CYCLE, cylinders, plumbing.silencer(DULLS), plumbing.tail(),
                plumbing.intake(), motor.idle(), motor.limit(), diesel().fired().lasts(), build.top().inlet().times()
                .opens(), TURBINE, VOICING, Optional.of(diesel()));
    }

    /** Its turbocharger, letting no boost go: a diesel's has no need to. */
    public Turbocharger turbocharger() {
        final BladedWheel wheel = build.breathing().turbo().compressor().wheel();
        final double rim = wheel.tip().stream().mapToDouble(Spot::v).max().orElseThrow();
        return new Turbocharger(RIM / (2 * Math.PI * rim) * wheel.blades(), 0.15, 0.7, 1.6, 0.02,
                0.05, 0, 0.25, 0, 0.25, 0.3);
    }

    /** Both heard, their chances drawn from {@code seed}. */
    public BlownVoice voice(final long seed) {
        return new BlownVoice(new PistonVoice(spec(), seed), new TurboVoice(turbocharger(), seed + 1),
                boost());
    }

    /** How hard its turbocharger blows. */
    DieselBoost boost() {
        return new DieselBoost(motor.idle(), 1_100, motor.limit());
    }

    /** What it has that is a diesel's. */
    private Diesel diesel() {
        final CylinderGas gas = new CylinderGas(build.bottom(), build.top());
        final double full = gas.burnt(RATED).most();
        final double slow = motor.idle();
        final double fast = motor.limit();
        return new Diesel(gust(gas.burnt(MIDDLING), gas.burnt(slow).most() / full, gas.burnt(fast).most() / full),
                gas.idled(slow).most() / gas.burnt(slow).most(),
                List.of(gust(gas.released(MIDDLING), gas.released(slow).most() / full,
                                gas.released(fast).most() / full),
                        gust(gas.gulped(MIDDLING), gas.gulped(slow).most() / full, gas.gulped(fast).most() / full)),
                KNOCK);
    }

    /** {@code went} as the voice hears it, so strong slow and fast. */
    private Gust gust(final CylinderGas.Went went, final double slow, final double fast) {
        final double lasts = went.half() / HALF;
        return new Gust(went.at() - MOST * lasts, lasts, slow, fast);
    }
}
