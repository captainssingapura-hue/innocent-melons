package melons.innocent.earth.studies.polar;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the islands of the South Atlantic is checked by. */
record SouthAtlanticPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Green Mountain", Place.Kind.TOWN, new Spot(-7.95, -14.355)),
                new Place("Saint Helena heights", Place.Kind.TOWN, new Spot(-15.965, -5.705)),
                new Place("Tristan heights", Place.Kind.TOWN, new Spot(-37.1, -12.28)),
                new Place("Allardyce Range", Place.Kind.TOWN, new Spot(-54.4, -36.6)),
                new Place("Montagu", Place.Kind.TOWN, new Spot(-58.42, -26.35)));
    }
}
