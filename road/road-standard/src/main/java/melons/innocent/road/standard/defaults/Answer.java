package melons.innocent.road.standard.defaults;

import java.util.Objects;

/**
 * An answer, whole and from one place, and which place.
 *
 * @param value the answer
 * @param from  where it was found
 * @param <T>   what was asked for
 */
public record Answer<T>(T value, Origin from) {

    public Answer {
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(from, "from");
    }
}
