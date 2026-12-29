package melons.innocent.grounds.real;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.lakes.Basin;
import melons.innocent.grounds.core.lakes.Shore;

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

    /** It in the land of {@code place}, as high as {@code land} says; nothing, where the map has not been fetched. */
    public Optional<Basin> in(final Place place, final Heights land) {
        return new MappedWaters(place).all().stream().filter(water -> water.lies() == MappedWaters.Lies.STANDING
                && water.name().equals(name)).max(Comparator.comparingDouble(water -> water.area(place))).map(
                        water -> new Basin(new Shore(water.points().stream().map(at -> new Spot((at.east() - place
                                .east()) * place.eastward() * 100, 0, (at.north() - place.north()) * place.northward()
                                        * 100)).toList()), deepest * 100, land::high));
    }
}
