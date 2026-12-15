package melons.innocent.road.spec;

import com.example.fxsuite.math.graph.Directed;
import com.example.fxsuite.math.graph.Graph;
import com.example.fxsuite.math.graph.Unlabelled;
import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Roads and how they meet: its junctions and its landmarks fixed, its roads running between their gates, some passing
 * over others. Each piece is called by its name, and no two alike.
 *
 * @param keeps       which side traffic keeps to
 * @param roads       its roads
 * @param junctions   where they meet
 * @param separations where one passes over another
 * @param landmarks   what is designed as a whole and put among them
 */
public record Network(Side keeps, List<Road> roads, List<Junction> junctions, List<Separation> separations,
                      List<Landmark> landmarks) implements Scalar {

    /** A piece, by name: what its order is an order of. */
    private record Piece(String name) implements Scalar {
    }

    public Network {
        Objects.requireNonNull(keeps, "keeps");
        roads = List.copyOf(roads);
        junctions = List.copyOf(junctions);
        separations = List.copyOf(separations);
        landmarks = List.copyOf(landmarks);
    }

    /** The road called {@code name}. */
    public Optional<Road> road(final String name) {
        return roads.stream().filter(r -> r.name().equals(name)).findFirst();
    }

    /** The junction called {@code name}. */
    public Optional<Junction> junction(final String name) {
        return junctions.stream().filter(j -> j.name().equals(name)).findFirst();
    }

    /** Every piece's name. */
    List<String> names() {
        return Stream.of(roads.stream().map(Road::name), junctions.stream().map(Junction::name),
                separations.stream().map(Separation::name), landmarks.stream().map(Landmark::name))
                .flatMap(names -> names).toList();
    }

    /**
     * Its landmarks, its junctions and its roads in an order each can be laid out in, after every piece that says where
     * it is: a road after what its ends are at, a junction after the road through it. Nothing if they go round; it has
     * no problem but that one when it is asked.
     */
    public Optional<List<String>> order() {
        final List<Piece> pieces = Stream.of(landmarks.stream().map(Landmark::name),
                junctions.stream().map(Junction::name), roads.stream().map(Road::name))
                .flatMap(names -> names).map(Piece::new).toList();
        final List<Directed<Piece, Unlabelled>> after = new ArrayList<>();
        for (final Road road : roads) {
            Stream.of(road.start(), road.finish()).filter(End.Gate.class::isInstance).map(End.Gate.class::cast)
                    .map(End.Gate::piece).distinct().forEach(piece -> after.add(after(piece, road.name())));
        }
        for (final Junction junction : junctions) {
            if (junction.heights() instanceof Heights.Through through) {
                after.add(after(through.road(), junction.name()));
            }
        }
        return new Graph<>(pieces, after).order().map(order -> order.stream().map(Piece::name).toList());
    }

    /** What is wrong with it, each said, its roads' own problems among them; nothing if it is sound. */
    public List<String> problems() {
        return new References(this).problems();
    }

    private Directed<Piece, Unlabelled> after(final String first, final String then) {
        return new Directed<>(new Piece(first), new Piece(then), new Unlabelled());
    }
}
