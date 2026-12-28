package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the Arctic islands of Canada is checked by. */
record ArcticIslandPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Sachs Harbour", Place.Kind.TOWN, new Spot(71.99, -125)),
                new Place("Cambridge Bay", Place.Kind.TOWN, new Spot(69.15, -105)),
                new Place("Nanisivik", Place.Kind.TOWN, new Spot(72.95, -84.5)),
                new Place("Resolute", Place.Kind.TOWN, new Spot(74.7, -94.9)),
                new Place("Melville Island", Place.Kind.TOWN, new Spot(75.2, -112)),
                new Place("Ellef Ringnes", Place.Kind.TOWN, new Spot(78.5, -102.5)),
                new Place("Hazen", Place.Kind.TOWN, new Spot(81.8, -71.3)),
                new Place("Grise Fiord", Place.Kind.TOWN, new Spot(76.45, -82.9)),
                new Place("Pangnirtung", Place.Kind.TOWN, new Spot(66.15, -65.65)),
                new Place("Clyde River", Place.Kind.TOWN, new Spot(70.45, -68.65)),
                new Place("Iqaluit", Place.Kind.TOWN, new Spot(63.77, -68.55)),
                new Place("Coral Harbour", Place.Kind.TOWN, new Spot(64.15, -83.3)));
    }
}
