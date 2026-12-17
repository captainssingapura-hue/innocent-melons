package melons.innocent.road.standard.defaults;

import melons.innocent.road.spec.CarrierType;

import java.util.Objects;

/**
 * A place on a road something is asked of.
 *
 * @param road which road, by name
 * @param at   how far along it, in centimetres
 * @param on   what carries it there
 */
public record Place(String road, double at, CarrierType on) {

    public Place {
        Objects.requireNonNull(road, "road");
        Objects.requireNonNull(on, "on");
    }
}
