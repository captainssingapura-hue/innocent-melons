package melons.innocent.road.tiles;

import melons.innocent.road.spec.BarrierType;
import melons.innocent.road.spec.CarrierType;
import melons.innocent.road.spec.Lining;
import melons.innocent.road.spec.Padding;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.defaults.Answer;
import melons.innocent.road.standard.defaults.Lookup;
import melons.innocent.road.standard.defaults.Place;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * The things along a network's roads, as they come out of what is said of them: nothing is chosen here.
 *
 * @param lookup what finds it
 * @param said   what is said
 */
public record Furnished(Lookup lookup, Furnishing said) {

    public Furnished {
        final List<String> wrong = Stream.of(said.barriers(), said.linings(), said.paddings())
                .flatMap(one -> lookup.problems(one).stream()).toList();
        if (!wrong.isEmpty()) {
            throw new IllegalArgumentException("not to be built as it is said: " + String.join("; ", wrong));
        }
    }

    /** What stands along the edges of {@code road} between two of its rows, carried so. */
    BarrierType barrier(final String road, final Row one, final Row other, final CarrierType on) {
        return lookup.at(said.barriers(), new Place(road, (one.s() + other.s()) / 2, on)).value();
    }

    /** What is on the wall behind {@code barrier}, along {@code road}: nothing, out of a tunnel. */
    Optional<Lining> lining(final String road, final Barrier barrier) {
        return barrier.on() == CarrierType.TUNNEL ? lookup.at(said.linings(), new Place(road,
                (barrier.one().s() + barrier.other().s()) / 2, barrier.on())).value() : Optional.empty();
    }

    /** What the ground beside {@code road} is laid with, {@code room} wide there, on earth; and who says so. */
    Answer<Padding> padding(final String road, final double s, final double room) {
        return lookup.at(said.paddings(), new Place(road, s, CarrierType.EARTH), padding -> padding.least() <= room);
    }

    /** How fast {@code road} is, in kilometres an hour. */
    double speed(final String road) {
        final Road of = lookup.network().road(road).orElseThrow();
        return lookup.standards().rules(of.asked(), lookup.network().over(of)).orElseThrow().motion().speed();
    }

    /** On which side of {@code road} the other way is: its right, where traffic keeps left. */
    boolean inner(final String road) {
        final Road of = lookup.network().road(road).orElseThrow();
        return lookup.network().over(of).by().keeps() == Side.LEFT;
    }

    /** Every kind of tree there is in any padding, by name, each once. */
    public List<String> trees() {
        return said.paddings().every().stream().flatMap(padding -> padding.layers().stream())
                .flatMap(layer -> layer.trees().stream()).map(Padding.Trees::name).distinct().toList();
    }

    /** Every course of panels there is in any lining, each once: what there is to be a look of. */
    public List<Lining.Course> courses() {
        return said.linings().every().stream().flatMap(Optional::stream).flatMap(lining -> lining.courses().stream())
                .distinct().toList();
    }
}
