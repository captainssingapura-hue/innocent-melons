package melons.innocent.frame.running;

import melons.innocent.extended.running.Gearboxes;
import melons.innocent.extended.running.HaulWorks;
import melons.innocent.extended.running.Hauler;
import melons.innocent.extended.running.Road;
import melons.innocent.extended.running.Shifting;
import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.diesel.running.DieselMotor;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;

import java.util.OptionalDouble;

/**
 * What a road tractor's diesel turns: its gearbox, and all of the truck behind that.
 *
 * <p>Its maker's: its gearbox; and its axles', 2.41, as the driven pair is made. Laden it is as heavy as the law of the
 * United States lets it be, 80,000 pounds, 36,287 kg. Claude's estimates, all the rest: when its gearbox changes; how
 * far round its wheels roll, 0.4955 m, which has it at 1,290 turns a minute at 100 km/h; how heavy it is empty; how the
 * air, the road and its brakes hold it; and what is lost on the way to its wheels.
 */
public record TruckHaul() {

    private static final double AXLES = 2.41;
    private static final double WHEEL = 0.4955;
    private static final double LADEN = 36_287;
    private static final double EMPTY = 15_000;
    private static final double AIR = 5.5;
    /** What holds its wheels back rolling, for each kilogram; and how hard its brakes do, all on. */
    private static final double ROLLS = 0.06;
    private static final double STOPS = 5;
    private static final double HOLDS = 120_000;
    private static final double PASSES = 0.93;
    /** When it changes up and down, the pedal hardly down and all the way, by where it first pulls its hardest. */
    private static final double EASY = 1.25;
    private static final double LUGS = 0.95;
    private static final double SOONER = 1.1;
    /** How many of its gears it goes over at once at most. */
    private static final int OVER = 3;

    /**
     * What makes it go with a lever over its gearbox, its engine running as {@code runs}, as heavy as each step says. In
     * its gear for going back the gearbox's first shaft turns {@code back} times to its last one's once.
     */
    public HaulWorks works(final EngineRuns<?> runs, final double back) {
        final Hauler truck = hauler();
        return new HaulWorks(runs.motor(), runs.brake(), truck.own().gears(), truck.shifting(), back,
                truck.haul(truck.own(), false));
    }

    /** How much air it pushes, its trailer behind it, in square metres: an estimate. */
    public double air() {
        return AIR;
    }

    /** The truck with its trailer. */
    public Hauler hauler() {
        final Motor motor = new DieselMotor().motor();
        return new Hauler(motor, shifting(motor.pulling()), Gearboxes.TRUCK_TWELVE_SPEED, behind(EMPTY), behind(LADEN),
                OptionalDouble.of(AXLES));
    }

    private Hauler.Behind behind(final double mass) {
        return new Hauler.Behind(WHEEL, new Road(mass, AIR, ROLLS * mass, HOLDS), STOPS * mass, PASSES);
    }

    /** Up a little over where the engine first pulls its hardest, or with the pedal down where it is most powerful. */
    private Shifting shifting(final Pulling pulling) {
        final double strong = pulling.at().stream().filter(a -> a.metres() > 0.98 * pulling.most()).findFirst()
                .orElseThrow().revs();
        final double powerful = pulling.at().stream().max((a, b) -> Double.compare(a.revs() * a.metres(), b.revs()
                * b.metres())).orElseThrow().revs();
        return new Shifting(EASY * strong, Math.max(EASY * strong, powerful), LUGS * strong, SOONER * strong, OVER, 1);
    }
}
