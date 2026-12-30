package melons.innocent.core.flying;

import java.util.List;
import java.util.stream.IntStream;

import melons.innocent.core.air.Air;
import melons.innocent.core.vehicles.Turbine;

/**
 * Gas turbines at a moment, which turn an aircraft's rotors through one gearbox. They come up to what is taken a
 * second or so behind it, with a little to spare, and go down again as slowly.
 *
 * @param by    what they are
 * @param still which of them do not run, the first nought
 * @param ready how much they could give at this moment, in watts
 * @param gives and how much is taken
 * @param fuel  how much fuel there is, in kilograms
 * @param thin  how much of what they could give by the sea they can in the air they are in
 */
public record Turbines(Turbine by, List<Integer> still, double ready, double gives, double fuel, double thin)
        implements Supply {

    public Turbines {
        still = List.copyOf(still);
    }

    /** How much of all they can do they keep ready beside what is taken, and with nothing taken at all. */
    private static final double SPARE = 0.12;
    /** How quickly they come up to that, a second, as a share of all; and how quickly they go down. */
    private static final double UP = 0.6;
    private static final double DOWN = 0.4;
    /** Stopped, how quickly what they still give is gone. */
    private static final double GONE = 1.5;
    /** How they spin faster the more they are ready for. */
    private static final double SPINS = 0.2;
    /** How much fuel each burns a second only to run, and for each watt it gives. */
    private static final double IDLES = 0.018;
    private static final double BURNS = 6.6e-8;

    /** All of them running, with a full tank. */
    public Turbines(final Turbine by) {
        this(by, List.of(), 2 * SPARE * by.many() * by.watts(), 0, by.fuel(), 1);
    }

    @Override
    public Turbines in(final Air air) {
        return new Turbines(by, still, ready, gives, fuel, Math.min(1, air.thick() / Air.USUAL));
    }

    @Override
    public Turbines switched(final Switched told) {
        final List<Integer> stopped = told.on() ? told.failed().stream().filter(one -> one < by.many()).toList()
                : IntStream.range(0, by.many()).boxed().toList();
        return stopped.equals(still) ? this : new Turbines(by, stopped, ready, gives, fuel, thin);
    }

    /** How many of them run. */
    public int run() {
        return by.many() - still.size();
    }

    @Override
    public boolean runs(final int k) {
        return runs() && !still.contains(k);
    }

    /** Whether any of them runs. */
    public boolean runs() {
        return run() > 0 && fuel > 0;
    }

    /** How fast what spins in them does, of its most: fast already with nothing asked, and long in running down. */
    public double turns() {
        return Math.pow(Math.clamp(ready / (by.many() * by.watts()), 0, 1), SPINS);
    }

    /** How hard they work, of all they can. */
    public double works() {
        return Math.clamp(gives / (by.many() * by.watts()), 0, 1);
    }

    /** How much fuel they burn a second, in kilograms. */
    public double burns() {
        return run() * IDLES + BURNS * gives;
    }

    @Override
    public double most() {
        return Math.min(by.limit(), ready);
    }

    @Override
    public double steady() {
        return runs() ? Math.min(by.limit(), thin * run() * by.watts()) : 0;
    }

    @Override
    public Turbines given(final double watts, final double seconds) {
        final double all = thin * run() * by.watts();
        final double to = runs() ? Math.min(all, watts + SPARE * all) : 0;
        final double next = !runs() ? ready * Math.max(0, 1 - GONE * seconds) : ready + Math.clamp(to - ready, -DOWN
                * all * seconds, UP * all * seconds);
        return new Turbines(by, still, next, watts, runs() ? Math.max(0, fuel - (run() * IDLES + BURNS * watts) *
                seconds) : fuel, thin);
    }
}
