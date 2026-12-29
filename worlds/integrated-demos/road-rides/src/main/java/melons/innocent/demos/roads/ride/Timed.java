package melons.innocent.demos.roads.ride;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.works.Course;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * How long a vehicle takes round each of the courses of a map, and which of them it is on: the one whose line it went
 * over last. The others are timed all the same.
 *
 * @param all its laps, course by course
 * @param on  which of them it is on; nothing, before it has gone over any's line
 */
record Timed(List<Laps> all, Optional<Integer> on) implements Scalar {

    Timed {
        all = List.copyOf(all);
    }

    /** None yet round any of {@code courses}. */
    Timed(final List<Course> courses) {
        this(courses.stream().map(Laps::new).toList(), Optional.empty());
    }

    /** After a step of {@code seconds} that takes it from one spot to another, in metres. */
    Timed stepped(final Spot from, final Spot to, final double seconds) {
        final List<Laps> next = new ArrayList<>();
        Optional<Integer> begun = on;
        for (int k = 0; k < all.size(); k++) {
            final Laps after = all.get(k).stepped(from, to, seconds);
            if (after.going().isPresent() && after.going().get() < all.get(k).going().orElse(Double.MAX_VALUE)) {
                begun = Optional.of(k);
            }
            next.add(after);
        }
        return new Timed(next, begun);
    }

    /** The laps it is on let go: it has been set down somewhere else. */
    Timed broken() {
        return new Timed(all.stream().map(Laps::broken).toList(), on);
    }

    /** Its laps round the course it is on, if there is anything to tell of them. */
    Optional<Laps> shown() {
        return on.map(all::get).filter(Laps::any);
    }

    /** How it goes round each, in lines. */
    List<String> said() {
        final List<String> lines = new ArrayList<>();
        for (final Laps laps : all) {
            lines.add("Round " + laps.course().name() + ": " + laps.now());
            lines.addAll(laps.gone());
        }
        return lines;
    }
}
