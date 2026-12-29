package melons.innocent.demos.roads.ride;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.works.Course;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * How long a vehicle takes round a course. A lap begins each time it goes over the course's line, and is one once it
 * comes back to that through all the other gates, in their order; else it is let go, and the next one begun. Whoever
 * goes back over the line has begun none. Where in a step a line is gone over counts, so that a lap is told more
 * finely than by steps.
 *
 * @param course the course
 * @param going  how long the lap goes on for already, in seconds; nothing, where none is begun
 * @param next   which gate is the next to be gone through on it
 * @param done   how many have been gone round
 * @param last   how long the last of those took
 * @param best   and the shortest of them
 */
record Laps(Course course, Optional<Double> going, int next, int done, Optional<Double> last, Optional<Double> best) {

    private static final double CM = 100;
    private static final int MINUTE = 60;
    private static final int HUNDREDTHS = 100;

    /** None yet. */
    Laps(final Course course) {
        this(course, Optional.empty(), 0, 0, Optional.empty(), Optional.empty());
    }

    /** After a step of {@code seconds} that takes it from one spot to another, in metres. */
    Laps stepped(final Spot from, final Spot to, final double seconds) {
        final Course.Gate line = course.gates().getFirst();
        final OptionalDouble over = crossed(line, from, to);
        if (over.isPresent()) {
            final Laps ended = next == 0 ? ended(over.getAsDouble() * seconds) : this;
            return ended.with(Optional.of((1 - over.getAsDouble()) * seconds), 1 % course.gates().size());
        }
        if (going.isEmpty() || crossed(line, to, from).isPresent()) {
            return broken();
        }
        final boolean through = next > 0 && crossed(course.gates().get(next), from, to).isPresent();
        return with(going.map(already -> already + seconds), through ? (next + 1) % course.gates().size() : next);
    }

    /** The lap it is on let go: it has been set down somewhere else. */
    Laps broken() {
        return with(Optional.empty(), 0);
    }

    private Laps with(final Optional<Double> begun, final int gate) {
        return new Laps(course, begun, gate, done, last, best);
    }

    /** The lap it is on gone round, {@code more} seconds on from the last step; as it is, where it is on none. */
    private Laps ended(final double more) {
        return going.map(already -> already + more).map(took -> new Laps(course, going, next, done + 1, Optional.of(
                took), Optional.of(best.map(least -> Math.min(least, took)).orElse(took)))).orElse(this);
    }

    private OptionalDouble crossed(final Course.Gate gate, final Spot from, final Spot to) {
        return gate.crossed(from.times(CM), to.times(CM));
    }

    /** The lap it is on, and how long that goes on for. */
    String now() {
        return going.map(already -> "Lap " + (done + 1) + "  " + clock(already)).orElse("Lap begins at the line");
    }

    /** The last one and the shortest, a line each; none, before there is one. */
    List<String> gone() {
        return last.stream().flatMap(one -> List.of("Last  " + clock(one), "Best  " + clock(best.orElse(one)))
                .stream()).toList();
    }

    /** Whether there is anything to tell. */
    boolean any() {
        return going.isPresent() || last.isPresent();
    }

    private String clock(final double seconds) {
        final long all = Math.round(seconds * HUNDREDTHS);
        final long minutes = all / (MINUTE * HUNDREDTHS);
        return String.format(Locale.ROOT, "%d:%05.2f", minutes, (double) (all - minutes * MINUTE * HUNDREDTHS)
                / HUNDREDTHS);
    }
}
