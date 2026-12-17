package melons.innocent.road.standard;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Requirement;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Every standard there is to build to, and which of them a road is built to: of the standards knowing its class, its
 * authority's, or the nearest's it is within that has one; and of that authority's editions, the one in force in the
 * year said.
 *
 * @param all them
 */
public record Standards(List<Standard<?>> all) implements StatelessFunctionalObject {

    public Standards {
        all = List.copyOf(all);
        for (final Standard<?> one : all) {
            if (all.stream().filter(other -> other.authority().equals(one.authority())
                    && other.knows().equals(one.knows()) && other.from().equals(one.from())).count() > 1) {
                throw new IllegalArgumentException("two editions in force at once: " + one.name());
            }
        }
    }

    /** The rules a road asked to be {@code asked}, governed so, keeps; nothing if no standard knows its class. */
    public Optional<Rules> rules(final Requirement asked, final Governed governed) {
        return type(asked, governed).map(RoadType::rules);
    }

    /** The type of a road asked to be {@code asked}, governed so; nothing if no standard knows its class. */
    public Optional<RoadType<?>> type(final Requirement asked, final Governed governed) {
        Optional<Authority> authority = Optional.of(governed.by());
        while (authority.isPresent()) {
            final Authority by = authority.get();
            final Optional<Standard<?>> standard = all.stream()
                    .filter(s -> s.authority().equals(by) && s.knows().isInstance(asked)
                            && !s.from().isAfter(governed.in()))
                    .max(Comparator.comparing(Standard::from));
            if (standard.isPresent()) {
                return Optional.of(type(standard.get(), asked));
            }
            authority = by.within();
        }
        return Optional.empty();
    }

    /** What is wrong with {@code network} by them: each road no standard knows the class of. */
    public List<String> problems(final Network network) {
        return network.roads().stream().filter(road -> rules(road.asked(), network.over(road)).isEmpty())
                .map(road -> road.name() + " is of no class " + network.over(road).by().name()
                        + " had a standard for in " + network.over(road).in()).toList();
    }

    private <A extends Requirement> RoadType<A> type(final Standard<A> standard, final Requirement asked) {
        return new RoadType<>(standard, standard.knows().cast(asked));
    }
}
