package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * One kind of thing said of sections of roads: of some, and of no others. Where nothing is said it is left to be
 * derived, as ever; what is said is kept as it is, whatever else is so. Each kind is kept by itself beside the network
 * it is of, which knows of none, so that there may be ever more of them.
 *
 * @param said each section something is said of, and what
 * @param <T>  what is said
 */
public record SectionValues<T>(List<Said<T>> said) implements Scalar {

    /**
     * What is said of a section.
     *
     * @param section the section
     * @param value   what is said of it
     * @param <T>     what that is
     */
    public record Said<T>(RoadSection section, T value) implements Scalar {

        public Said {
            Objects.requireNonNull(section, "section");
            Objects.requireNonNull(value, "value");
        }
    }

    public SectionValues {
        said = List.copyOf(said);
    }

    /** Nothing said of any. */
    public SectionValues() {
        this(List.of());
    }

    /** What is said of {@code road} {@code s} along it; nothing, where it is left to be derived. */
    public Optional<T> at(final String road, final double s) {
        return said.stream().filter(one -> one.section().holds(road, s)).map(Said::value).findFirst();
    }

    /**
     * What is wrong with it, said of {@code network}: a road that is not there, or is not so long; or a place twice.
     */
    public List<String> problems(final Network network) {
        final List<String> problems = new ArrayList<>();
        for (int k = 0; k < said.size(); k++) {
            final RoadSection section = said.get(k).section();
            final Optional<Road> road = network.road(section.road());
            if (road.isEmpty()) {
                problems.add("something is said of " + section.road() + ", which is no road");
            } else if (section.to() > road.get().length().orElse(Double.POSITIVE_INFINITY)) {
                problems.add("something is said of " + section.road() + " to " + section.to() + ", past its end");
            }
            said.subList(0, k).stream().filter(before -> before.section().over(section)).forEach(before ->
                    problems.add("the same is said twice of " + section.road() + ", from " + Math.max(section.from(),
                            before.section().from())));
        }
        return List.copyOf(problems);
    }
}
