package melons.innocent.earth.studies.polar;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the islands of the North Atlantic is checked by. */
record NorthAtlanticPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Pico", Place.Kind.TOWN, new Spot(38.45, -28.35)),
                new Place("Madeira heights", Place.Kind.TOWN, new Spot(32.75, -16.95)),
                new Place("Santiago of Cape Verde", Place.Kind.TOWN, new Spot(15.1, -23.65)));
    }
}
