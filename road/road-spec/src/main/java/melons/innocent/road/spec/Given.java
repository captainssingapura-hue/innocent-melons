package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * A part of a specification that may be stated or left out: {@link Stated}, it is kept as it is, whatever else is so;
 * {@link Derived}, it is worked out from the rest. Every piece of a road that can be derived can be stated instead.
 *
 * @param <T> what it is
 */
public sealed interface Given<T> extends Scalar {

    /** What is stated; nothing where it is left to be derived. */
    Optional<T> stated();

    /** What is stated, or {@code derived} where nothing is. */
    default T or(final T derived) {
        return stated().orElse(derived);
    }

    /** The same made into another: what is stated as {@code made} makes it, and nothing where nothing is. */
    <R> Given<R> as(Function<? super T, ? extends R> made);

    /** Stated: {@code value}, and nothing changes it. */
    record Stated<T>(T value) implements Given<T> {

        public Stated {
            Objects.requireNonNull(value, "value");
        }

        @Override
        public Optional<T> stated() {
            return Optional.of(value);
        }

        @Override
        public <R> Given<R> as(final Function<? super T, ? extends R> made) {
            return new Stated<>(made.apply(value));
        }
    }

    /** Left to be derived from the rest. */
    record Derived<T>() implements Given<T> {

        @Override
        public Optional<T> stated() {
            return Optional.empty();
        }

        @Override
        public <R> Given<R> as(final Function<? super T, ? extends R> made) {
            return new Derived<>();
        }
    }
}
