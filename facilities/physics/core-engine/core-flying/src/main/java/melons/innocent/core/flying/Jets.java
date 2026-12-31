package melons.innocent.core.flying;

import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

import melons.innocent.core.air.Air;
import melons.innocent.core.vehicles.FanJet;

/**
 * An aeroplane's jets at a moment. Each comes up to what is asked of it by itself, and slowly: from idling hardly at
 * all at first, for it is what it burns already that turns it faster. How hard it pulls then is the less the faster it
 * goes and the thinner the air is.
 *
 * @param by    what they are
 * @param still which of them do not run, the first nought
 * @param works how hard each works, of all it can
 * @param fuel  how much fuel there is, in kilograms
 * @param gives how hard each can pull just now, of how hard it does standing by the sea
 * @param burns how much fuel each burns a second for each newton, in kilograms
 */
public record Jets(FanJet by, List<Integer> still, List<Double> works, double fuel, double gives, double burns)
        implements Supply {

    /** How hard one works that is asked nothing. */
    static final double IDLES = 0.05;
    /** How quickly it comes up, a second, by itself and for how hard it works; and it goes down as quickly. */
    private static final double COMES = 0.04;
    private static final double SOONER = 0.3;
    /** Stopped, how quickly it runs down, a second. */
    private static final double STOPS = 0.4;
    /** How it gives less the thinner the air is. */
    private static final double THINNER = 0.8;
    /** What it burns a second for each newton, standing, and how much more at the speed of sound. */
    private static final double BURNS = 8e-6;
    private static final double FASTER = 1.1;

    public Jets {
        still = List.copyOf(still);
        works = List.copyOf(works);
    }

    /** All of them idling by the sea, with a full tank. */
    public Jets(final FanJet by) {
        this(by, List.of(), Collections.nCopies(by.many(), IDLES), by.fuel(), 1, BURNS);
    }

    /** As the drag of all it swallows has it, which it has first to bring up to its own speed. */
    @Override
    public Jets in(final Air air, final double fast) {
        final double mach = fast / air.sound();
        final double less = 0.377 * (1 + by.bypass()) / Math.sqrt(1.2 * (1 + 0.82 * by.bypass()));
        final double more = 0.23 + 0.19 * Math.sqrt(by.bypass());
        return new Jets(by, still, works, fuel, Math.pow(Math.min(1, air.thick() / Air.USUAL), THINNER) * Math.max(0, 1
                - less * mach + more * mach * mach), BURNS * (1 + FASTER * mach));
    }

    @Override
    public Jets switched(final Switched told) {
        final List<Integer> stopped = IntStream.range(0, by.many()).filter(k -> !told.on() || told.failed().contains(k))
                .boxed().toList();
        return stopped.equals(still) ? this : new Jets(by, stopped, works, fuel, gives, burns);
    }

    @Override
    public boolean runs(final int k) {
        return fuel > 0 && !still.contains(k);
    }

    /** How many of them run. */
    public int run() {
        return fuel > 0 ? by.many() - still.size() : 0;
    }

    /** How hard the {@code k}th pulls, in newtons. */
    public double pulls(final int k) {
        return by.newtons() * gives * works.get(k);
    }

    /** How hard all of them do. */
    public double pulls() {
        return IntStream.range(0, by.many()).mapToDouble(this::pulls).sum();
    }

    /** How fast the fan of the {@code k}th turns, of its fastest. */
    public double turns(final int k) {
        return Math.sqrt(works.get(k));
    }

    /** How much fuel they burn a second, in kilograms. */
    public double burnt() {
        return IntStream.range(0, by.many()).filter(this::runs).mapToDouble(this::pulls).sum() * burns;
    }

    @Override
    public double most() {
        return by.limit() * gives * run() / by.many();
    }

    @Override
    public double steady() {
        return most();
    }

    /** Asked for {@code watts}, of all they give standing by the sea: that much of all each can, however little that
     * is. */
    @Override
    public Jets given(final double watts, final double seconds) {
        final double asked = Math.max(IDLES, watts / by.limit());
        return new Jets(by, still, IntStream.range(0, by.many()).mapToObj(k -> come(works.get(k), runs(k) ? asked : 0,
                runs(k), seconds)).toList(), Math.max(0, fuel - burnt() * seconds), gives, burns);
    }

    private double come(final double from, final double to, final boolean runs, final double seconds) {
        final double most = (runs ? COMES + SOONER * from : STOPS) * seconds;
        return from + Math.clamp(to - from, -most, most);
    }
}
