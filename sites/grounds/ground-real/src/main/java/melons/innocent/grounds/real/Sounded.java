package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.StandingWater;

import java.util.Comparator;
import java.util.Optional;

/**
 * A lake of a real place that the map of the world's waters has, and of which it is known how deep it goes: nothing
 * else need be said of it, its shore being the map's and how high it stands the land's.
 *
 * @param name    its name as the map writes it
 * @param deepest how deep it is at its deepest, in metres
 */
public record Sounded(String name, double deepest) {

    /** It with the shore that the map of {@code place} has; nothing, where that has not been fetched. */
    Optional<StandingWater> in(final Place place) {
        return new MappedWaters(place).all().stream().filter(water -> water.lies() == MappedWaters.Lies.STANDING
                && water.name().equals(name)).max(Comparator.comparingDouble(water -> water.area(place))).map(
                        water -> new StandingWater(name, water.points().stream().map(MappedWaters.At::location)
                                .toList(), deepest));
    }
}
