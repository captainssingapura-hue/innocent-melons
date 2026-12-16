package melons.innocent.road.core;

import hue.captains.singapura.tao.ontology.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.ToDoubleBiFunction;
import java.util.function.ToDoubleFunction;

/**
 * One attribute all along a road: its value from the road's start, and each place it changes. Uniform between two
 * changes, it is eased through each. Where it is stated over again unchanged there is no change, so it does not matter
 * how a road is parted into sections.
 *
 * @param first its value at the road's start
 * @param seams where it changes, in order
 * @param <A>   the attribute
 */
public record Eased<A extends RoadProfileAttribute<A>>(A first, List<Seam<A>> seams) implements Vector<A> {

    /** How near one place along a road is to another to be the same, in centimetres. */
    private static final double NEAR = 1;

    public Eased {
        Objects.requireNonNull(first, "first");
        seams = List.copyOf(seams);
    }

    /**
     * An attribute through a road's sections: {@code values}, one to a section, each section beginning where
     * {@code starts} says; the change between two that differ made by {@code transition}, as long as {@code length}
     * says, told whether it rises along the road.
     */
    public <T extends RoadTransition<A>> Eased(final List<Double> starts, final List<A> values,
            final BiFunction<A, A, T> transition, final ToDoubleBiFunction<T, Boolean> length) {
        this(values.getFirst(), new Changes<>(transition, length).through(starts, values));
    }

    /** Its value {@code s} along the road. */
    public A at(final double s) {
        A value = first;
        for (final Seam<A> seam : seams) {
            if (s < seam.begins()) {
                return value;
            }
            value = seam.value(s);
        }
        return value;
    }

    /**
     * What it adds up to from the road's start to {@code s} along, {@code amount} of it for each centimetre: how high a
     * slope has risen, how far a bend has turned. Of an attribute that changes evenly through its changes.
     */
    public double sum(final double s, final ToDoubleFunction<A> amount) {
        double sum = amount.applyAsDouble(first) * s;
        for (final Seam<A> seam : seams) {
            final double change = (seam.rising() ? 1 : -1) * (amount.applyAsDouble(seam.transition().higher())
                    - amount.applyAsDouble(seam.transition().lower()));
            if (s >= seam.ends()) {
                sum += change * (s - seam.at());
            } else if (s > seam.begins()) {
                sum += change * (s - seam.begins()) * (s - seam.begins()) / (2 * seam.length());
            }
        }
        return sum;
    }

    /** The change at {@code s} along, if there is one just there. */
    public Optional<Seam<A>> seam(final double s) {
        return seams.stream().filter(seam -> Math.abs(seam.at() - s) < 1e-6).findFirst();
    }

    /** The same, each change at least as long as {@code least} says one just there is to be. */
    public Eased<A> noShorter(final List<? extends Seam<?>> least) {
        return new Eased<>(first, seams.stream().map(seam -> new Seam<>(seam.at(), seam.transition(), seam.rising(),
                least.stream().filter(other -> Math.abs(other.at() - seam.at()) < 1e-6).mapToDouble(Seam::length)
                        .reduce(seam.length(), Math::max))).toList());
    }

    /** The same, each change within {@code NEAR} of one of {@code places} made there at once. */
    public Eased<A> broken(final List<Double> places) {
        return new Eased<>(first, seams.stream().map(seam -> places.stream().anyMatch(at -> Math.abs(at - seam.at())
                < NEAR) ? new Seam<>(seam.at(), seam.transition(), seam.rising(), 0) : seam).toList());
    }

    /** How its changes are made. */
    private record Changes<A extends RoadProfileAttribute<A>, T extends RoadTransition<A>>(
            BiFunction<A, A, T> transition, ToDoubleBiFunction<T, Boolean> length) {

        List<Seam<A>> through(final List<Double> starts, final List<A> values) {
            final List<Seam<A>> seams = new ArrayList<>();
            for (int k = 1; k < values.size(); k++) {
                final double at = starts.get(k);
                final boolean rising = values.get(k - 1).compareTo(values.get(k)) < 0;
                Transitions.INSTANCE.between(values.get(k - 1), values.get(k), transition)
                        .ifPresent(t -> seams.add(new Seam<>(at, t, rising, length.applyAsDouble(t, rising))));
            }
            return seams;
        }
    }
}
