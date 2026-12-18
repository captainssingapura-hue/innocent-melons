package melons.innocent.road.standard.defaults;

import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Requirement;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.SectionValues;
import melons.innocent.road.standard.RoadType;
import melons.innocent.road.standard.Standards;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * What is so at a place on a road, of any kind of thing: what is said of the section, or else of the road, or else of
 * its type, or else by the common standard, which always answers. The first that says anything is taken whole, and
 * nothing is put together from two.
 *
 * @param network   the roads
 * @param standards every standard there is
 */
public record Lookup(Network network, Standards standards) {

    public Lookup {
        Objects.requireNonNull(network, "network");
        Objects.requireNonNull(standards, "standards");
    }

    /** What {@code defaults} come to at {@code place}. */
    public <T> Answer<T> at(final Defaults<T> defaults, final Place place) {
        return at(defaults, place, value -> true);
    }

    /**
     * The same of what needs room, which it may not have: what a type has where it does not fit is passed over, and the
     * common standard's is to fit anywhere. What is said of the road itself or its section is never passed over.
     */
    public <T> Answer<T> at(final Defaults<T> defaults, final Place place, final Predicate<T> fits) {
        final Road road = network.road(place.road()).orElseThrow(() ->
                new IllegalArgumentException("no road is called " + place.road()));
        return ofSection(defaults, place)
                .or(() -> ofRoad(defaults, place))
                .or(() -> ofType(defaults, place, road).filter(answer -> fits.test(answer.value())))
                .orElseGet(() -> new Answer<>(defaults.common().on(place.on()), new Origin.OfCommon()));
    }

    /**
     * What is wrong with what is said: of a road that is not there, past its end, or twice by the same; or by a
     * standard nothing here is built to, which would never be asked.
     */
    public List<String> problems(final Defaults<?> defaults) {
        final List<String> problems = new ArrayList<>(defaults.sections().problems(network));
        defaults.roads().keySet().stream().sorted().filter(road -> network.road(road).isEmpty())
                .forEach(road -> problems.add("something is said of " + road + ", which is no road"));
        final List<? extends TypeDefaults<?, ?>> types = defaults.types();
        for (int k = 0; k < types.size(); k++) {
            final TypeDefaults<?, ?> one = types.get(k);
            if (!standards.all().contains(one.standard())) {
                problems.add("something is said by " + one.standard().name() + ", which is no standard here");
            }
            if (types.subList(0, k).stream().anyMatch(before -> before.standard().equals(one.standard()))) {
                problems.add("the same is said twice by " + one.standard().name());
            }
        }
        return List.copyOf(problems);
    }

    private <T> Optional<Answer<T>> ofSection(final Defaults<T> defaults, final Place place) {
        return defaults.sections().said().stream().filter(one -> one.section().holds(place.road(), place.at()))
                .findFirst().map((SectionValues.Said<T> one) ->
                        new Answer<>(one.value(), new Origin.OfSection(one.section())));
    }

    private <T> Optional<Answer<T>> ofRoad(final Defaults<T> defaults, final Place place) {
        return Optional.ofNullable(defaults.roads().get(place.road())).flatMap(said -> said.on(place.on()))
                .map(value -> new Answer<>(value, new Origin.OfRoad(place.road())));
    }

    private <T> Optional<Answer<T>> ofType(final Defaults<T> defaults, final Place place, final Road road) {
        return standards.type(road.asked(), network.over(road)).flatMap(type -> defaults.types().stream()
                .filter(one -> one.standard().equals(type.standard())).findFirst()
                .flatMap(one -> said(one, type.asked()).on(place.on()))
                .map(value -> new Answer<>(value, new Origin.OfType(type))));
    }

    private <A extends Requirement, T> ByCarrier<T> said(final TypeDefaults<A, T> of, final Requirement asked) {
        return of.of(of.standard().knows().cast(asked));
    }
}
