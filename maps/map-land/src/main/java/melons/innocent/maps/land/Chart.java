package melons.innocent.maps.land;

import melons.innocent.grounds.works.Base;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * What a map is to show, before it is opened: a base, the layers over its land, the profile of a course over it if
 * there is one, and whose all that is. A chart is never changed: whoever has a feature to show takes a place's chart
 * and gets it again {@link #with} a layer more, so neither the place nor any other feature need know of it.
 *
 * @param base    the base
 * @param layers  what is over its land, in the order it is drawn
 * @param profile how the land goes along a course over it
 * @param plan    how high something is to go along that course, drawn over its profile
 * @param credits whose what is shown is, each said once
 */
public record Chart(Base base, List<Layer> layers, Optional<Profile> profile, Optional<Plan> plan,
                    List<String> credits) {

    public Chart {
        layers = List.copyOf(layers);
        credits = credits.stream().distinct().toList();
    }

    /** The land of {@code base} and nothing over it, and whose that is. */
    public Chart(final Base base, final String credit) {
        this(base, List.of(), Optional.empty(), Optional.empty(), List.of(credit));
    }

    /** It with one more layer, over the others. */
    public Chart with(final Layer layer) {
        return new Chart(base, and(layers, layer), profile, plan, credits);
    }

    /** It with {@code along} under it, instead of any profile it had. */
    public Chart along(final Profile along) {
        return new Chart(base, layers, Optional.of(along), plan, credits);
    }

    /** It with whose else something it shows is. */
    public Chart credited(final String credit) {
        return new Chart(base, layers, profile, plan, and(credits, credit));
    }

    /** It with what is planned along its profile's course, instead of any plan it had. */
    public Chart planned(final Plan planned) {
        return new Chart(base, layers, profile, Optional.of(planned), credits);
    }

    private <T> List<T> and(final List<T> all, final T more) {
        return Stream.concat(all.stream(), Stream.of(more)).toList();
    }
}
