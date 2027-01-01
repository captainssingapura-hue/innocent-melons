package melons.innocent.demos.roads.ride;

import java.util.stream.Stream;
import com.example.fxsuite.vulkan.bench.play.Step;
import java.util.Optional;
import java.util.HashSet;
import java.util.List;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.function.IntToDoubleFunction;

import melons.innocent.core.onboard.Held;
import melons.innocent.core.onboard.Levered;

/**
 * What an aeroplane's autopilot, or whatever flies another aircraft, is set to in the console or on a dashboard, as a
 * step holds it: each only once it has been moved from
 * where its dial begins, and from then on.
 *
 * @param held    what it is set to, each as a step holds it
 * @param console what the console last had it set to; nothing, where that is not known yet, and is let be
 * @param now     which of them a dashboard has just set
 */
record Settings(Set<String> held, Optional<Set<String>> console, Set<String> now) {

    /** What a step holds for each, the figure after it: degrees, metres over where it was begun, kilometres an hour. */
    static final String HEADING = "SET-HEADING-";
    static final String HEIGHT = "SET-HEIGHT-";
    static final String SPEED = "SET-SPEED-";
    /** And for which of the ways strips are landed it is to fly to. */
    static final String TO = "FLY-TO-";
    /** And for an airliner's levers, each by the number of its place, the first to be seen to by itself. */
    static final String FLAPS = "SET-FLAPS-";
    static final String LEGS = "SET-LEGS-";
    static final String SPOILERS = "SET-SPOILERS-";
    static final String BRAKES = "SET-BRAKES-";
    /** How far open its spoilers are at each place of theirs, and how quickly it slows at each of its brakes', in
     * metres a second each second. */
    private static final double HALF = 0.5;
    private static final double EASY = 1.2;
    private static final double MORE = 0.8;
    private static final double KMH = 3.6;

    Settings {
        held = Set.copyOf(held);
        now = Set.copyOf(now);
    }

    /** Those that a step holds. */
    Settings(final Set<String> held) {
        this(held, Optional.of(held), Set.of());
    }

    /** Nothing set, whatever the console says already: that was meant for another. */
    Settings() {
        this(Set.of(), Optional.empty(), Set.of());
    }

    /** They after {@code step}: what the console has moved since, and what a dashboard sets with it. */
    Settings next(final Step step) {
        final Settings before = new Settings(console.orElse(step.held()));
        final Settings holds = new Settings(step.held());
        final Settings worked = new Settings(Set.copyOf(step.pressed()));
        final Set<String> all = new HashSet<>();
        final Set<String> just = new HashSet<>();
        for (final String what : words()) {
            if (worked.word(what).isPresent()) {
                just.add(what);
            }
            final Optional<String> kept = holds.word(what).equals(before.word(what)) ? word(what) : holds.word(what);
            worked.word(what).or(() -> kept).ifPresent(all::add);
        }
        if (just.contains(Hop.FAR)) {
            // where it is to go is said by the one or the other
            all.removeIf(one -> one.startsWith(TO));
        }
        return new Settings(all, Optional.of(step.held()), just);
    }

    /** What each of them begins with, as a step holds it. */
    private List<String> words() {
        return List.of(HEADING, HEIGHT, SPEED, TO, FLAPS, LEGS, SPOILERS, BRAKES, Hop.FAR, Help.GROUND, Help.UP, Help
                .ROUND);
    }

    /** {@code step} holding these, whatever the console has it hold of them. */
    Step on(final Step step) {
        final Set<String> all = new HashSet<>(step.held());
        all.removeIf(one -> words().stream().anyMatch(one::startsWith));
        all.addAll(held);
        return step.with(all, step.pressed());
    }

    /** Whether a dashboard has just set one of {@code any}. */
    boolean just(final String... any) {
        return Stream.of(any).anyMatch(now::contains);
    }

    /** Whether a dashboard has just set any of it. */
    boolean worked() {
        return !now.isEmpty();
    }

    private Optional<String> word(final String what) {
        return held.stream().filter(one -> one.startsWith(what)).findFirst();
    }

    private OptionalDouble of(final String what) {
        return held.stream().filter(one -> one.startsWith(what)).mapToDouble(one ->
                Double.parseDouble(one.substring(what .length()))).findFirst();
    }

    /** How high it is to fly over where it was begun, and how fast, in metres a second; so, where that is not set. */
    double high(final double usual) {
        return of(HEIGHT).orElse(usual);
    }

    double speed(final double usual) {
        return of(SPEED).isPresent() ? of(SPEED).getAsDouble() / KMH : usual;
    }

    /** Which way it is to point, to the right of the way along, in radians; so, where that is not set. */
    double way(final double usual) {
        return of(HEADING).isPresent() ? Math.toRadians(of(HEADING).getAsDouble()) : usual;
    }

    /** Which of the strips it is to land on; none, less than nothing. */
    int to() {
        return (int) of(TO).orElse(-1);
    }

    /** At which place the lever is that is told by {@code what}: nought, it is seen to by itself. */
    int lever(final String what) {
        return (int) of(what).orElse(0);
    }

    /** What is set by its levers, its flaps let down by those {@code stops} after the place where they are up. */
    Levered levered(final List<Double> stops) {
        return new Levered(at(FLAPS, k -> k == 1 ? 0 : stops.isEmpty() ? 1 : stops.get(Math.min(k - 2, stops.size()
                - 1))), at(LEGS, k -> k - 1), at(SPOILERS, k -> HALF * (k - 1)), at(BRAKES, k -> EASY + MORE * (k -
                        1)));
    }

    private OptionalDouble at(final String what, final IntToDoubleFunction does) {
        return lever(what) > 0 ? OptionalDouble.of(does.applyAsDouble(lever(what))) : OptionalDouble.empty();
    }

    /**
     * They as a whole flight is begun: what lets it down and what holds it back is seen to by itself again, but for
     * what has been set just then. How hard it brakes stays set.
     */
    Settings begun() {
        final Set<String> all = new HashSet<>(held);
        List.of(FLAPS, LEGS, SPOILERS).stream().filter(what -> !now.contains(what)).forEach(what -> all.removeIf(one ->
                one.startsWith(what)));
        return new Settings(all, console, now);
    }

    /** How far on one that stands in the air is to go, by its number ({@link Hop}). */
    int far() {
        return (int) of(Hop.FAR).orElse(0);
    }

    /**
     * Whether it is set to go somewhere else than {@code before}, and to go at once: a dashboard says only where it
     * is to go when it is next sent, unless it is on its way.
     */
    boolean sent(final Settings before, final boolean goes) {
        return moved(before, TO) && (goes || !now.contains(TO));
    }

    /** Whether only how high or how fast it flies is. */
    boolean eased(final Settings before) {
        return !moved(before, HEADING) && moved(before);
    }

    /** Whether anything is set otherwise than {@code before} it, or first. */
    boolean moved(final Settings before) {
        return moved(before, HEADING) || moved(before, HEIGHT) || moved(before, SPEED);
    }

    private boolean moved(final Settings before, final String what) {
        return of(what).isPresent() && (now.contains(what) || !of(what).equals(before.of(what)));
    }

    /** {@code now} with what of it is set otherwise than before, begun over what lies so high. */
    Held set(final Held now, final Settings before, final double ground, final double tops) {
        return new Held(moved(before, HEADING) ? Math.toRadians(of(HEADING).orElseThrow()) : now.heading(),
                moved(before, HEIGHT) ? ground + Math.min(tops, of(HEIGHT).orElseThrow()) : now.high(), moved(before,
                        SPEED) ? of(SPEED).orElseThrow() / KMH : now.speed());
    }
}
