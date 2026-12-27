package melons.innocent.earth.studies.polar;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the islands of the southern Indian Ocean is checked by. */
record SouthernIndianPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Kerguelen middle", Place.Kind.TOWN, new Spot(-49.35, 69.6)));
    }
}
