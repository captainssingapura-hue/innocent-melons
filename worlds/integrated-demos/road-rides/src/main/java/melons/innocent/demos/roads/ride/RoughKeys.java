package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.play.Step;
import melons.innocent.core.driving.Easing;
import melons.innocent.core.driving.Steering;
import melons.innocent.core.offroad.Asked;
import melons.innocent.core.offroad.Rough;

/**
 * The keys made into what the off-road engine is told, the layer before it: W the throttle; S the brake, and pressed
 * again as it stands, back; A and D its steering, a key held asking a bend that pulls so much across at the speed it
 * goes; Space the handbrake. Left alone as it stands, it is held by its brakes. What they have come to a step on.
 *
 * @param throttle how far the throttle is open
 * @param pedal    how far down the brake is
 * @param turned   how far the keys have it turned, to the right as it is more
 * @param steer    how far it is steered of its lock
 * @param hand     whether the handbrake is held
 * @param backing  whether S drives it back, and does not brake
 * @param holds    whether it is held as it stands
 */
record RoughKeys(double throttle, double pedal, double turned, double steer, boolean hand, boolean backing,
                 boolean holds) {

    /** Slower than this it stands, in metres a second. */
    private static final double STANDS = 0.8;
    private static final double HOLDS = 0.4;
    /** How far a tyre is turned past the way it goes to hold its most, about, in radians; and the world's pull. */
    private static final double PAST = 0.07;
    private static final double G = 9.81;
    /** How hard a car is dared pushed across, about: what is dared less has its tyres turned less past its way. */
    private static final double CARS = 0.5;
    /** From how near to what is dared it is given way to, as a share of that. */
    private static final double NEAR = 0.4;
    /** Up to this it is turned so far past; faster, as much less as the same turn pushes it across harder. */
    private static final double FAST = 25;
    /** With its middle of mass so far to one side, in metres, it does not go straight on by itself. */
    private static final double ASIDE = 0.05;
    /** How hard it is held to its way, how far its wheels are turned for that at the most, and from what speed less. */
    private static final double HOLDS_TO = 4;
    private static final double MOST = 0.15;
    private static final double SLOW = 3;

    RoughKeys() {
        this(0, 0, 0, 0, false, false, true);
    }

    /**
     * What they come to a step of {@code seconds} on, the car being as {@code now}, steered as {@code steering}, and
     * let be pushed across no harder than {@code dares}, as a share of its weight.
     */
    RoughKeys stepped(final Step step, final double seconds, final Rough now, final Steering steering,
                      final double dares) {
        final Easing pedals = new Easing(3, 5);
        final double speed = now.speed();
        final boolean on = step.held().contains("W");
        final boolean down = step.held().contains("S");
        final boolean back = down && !on && (backing || pedal == 0 && speed < STANDS);
        final double fast = Math.abs(speed);
        final double to = steering.turned(turned, step.held().contains("A"), step.held().contains("D"), fast, seconds);
        final double bend = Math.abs(to) * steering.asks(fast) * G;
        final double wheels = Math.min(Math.abs(to) * now.build().lock(), Math.atan(bend * now.build().wheelbase()
                / Math.max(fast * fast, 0.01)) + past(now, dares) * Math.abs(to) * room(now, dares));
        final double over = Math.signum(to) * wheels + against(now, Math.signum(to) * bend);
        return new RoughKeys(pedals.eased(throttle, on, seconds), pedals.eased(pedal, down, seconds), to, Math.clamp(
                over / now.build().lock(), -1, 1), step.held().contains("SPACE"), back, !on && !down
                        && now.moves().goes().length() < HOLDS);
    }

    /**
     * How much further it is steered to go round as a {@code bend} asks, or straight on where none is: what is heavier
     * on one side, as a sidecar makes it, goes to that as it is driven and from it as it is braked, and whoever drives
     * it holds against that without being told.
     */
    private double against(final Rough now, final double bend) {
        if (Math.abs(now.build().middle().across()) < ASIDE || now.speed() < STANDS) {
            return 0;
        }
        final double fast = Math.max(SLOW, now.speed());
        final double off = bend / fast - now.moves().spins().dot(now.over());
        return Math.clamp(HOLDS_TO * off * now.build().wheelbase() / fast, -MOST, MOST);
    }

    /**
     * How far past the way it goes a tyre is turned: not at all, of what leans or flies, whose rider sees to that; and
     * by as much less as it is dared pushed across less than a car, or what tips soon would be steered over and back.
     */
    private double past(final Rough now, final double dares) {
        if (now.build().leaning().isPresent() || now.rotor().isPresent()) {
            return 0;
        }
        return dares >= CARS ? PAST : PAST * dares / CARS * calmed(now.speed());
    }

    /** How much of what it is turned past its way is left, going so fast: how hard a turn pushes goes by its square. */
    private double calmed(final double speed) {
        final double over = Math.max(1, Math.abs(speed) / FAST);
        return 1 / (over * over);
    }

    /**
     * How much further than the bend asks its wheels may be turned, as a share of the most: all of that, till what it
     * is pushed across by comes near to what whoever steers it dares; at that nothing, and over it the other way.
     */
    private double room(final Rough now, final double dares) {
        final double pushed = Math.abs(now.speed() * now.moves().spins().dot(now.over())) / G;
        return Math.clamp((1 - pushed / dares) / NEAR, -1, 1);
    }

    /** What the engine is told, the car being as {@code now}. */
    Asked asked(final Rough now) {
        final double drive = backing ? -pedal : throttle;
        // going the other way it is stopped first
        final boolean against = now.speed() * drive < 0 && Math.abs(now.speed()) > STANDS;
        final double brake = holds ? 1 : against ? Math.abs(drive) : backing ? 0 : pedal;
        return new Asked(against || holds || brake > 0 ? 0 : drive, brake, steer, hand ? 1 : 0);
    }
}
