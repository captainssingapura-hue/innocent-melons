package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places Central America is checked by. */
record CentralAmericanPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("San Cristobal", Place.Kind.TOWN, new Spot(16.73, -92.64)),
                new Place("Coban", Place.Kind.TOWN, new Spot(15.47, -90.38)),
                new Place("Tegucigalpa", Place.Kind.TOWN, new Spot(14.08, -87.2)),
                new Place("Matagalpa", Place.Kind.TOWN, new Spot(12.93, -85.92)),
                new Place("Guatemala rim", Place.Kind.TOWN, new Spot(14.45, -90.6)),
                new Place("San Salvador", Place.Kind.TOWN, new Spot(13.65, -89.2)),
                new Place("Managua", Place.Kind.TOWN, new Spot(12.13, -86.27)),
                new Place("Choluteca", Place.Kind.TOWN, new Spot(13.25, -87.2)),
                new Place("Puerto Cabezas", Place.Kind.TOWN, new Spot(14.03, -83.4)),
                new Place("Bluefields", Place.Kind.TOWN, new Spot(12.02, -83.8)),
                new Place("San Jose", Place.Kind.TOWN, new Spot(9.95, -84.08)),
                new Place("Boquete", Place.Kind.TOWN, new Spot(8.78, -82.43)),
                new Place("Puerto Viejo", Place.Kind.TOWN, new Spot(10.46, -84)),
                new Place("Limon rim", Place.Kind.TOWN, new Spot(10, -83.15)),
                new Place("Nicoya", Place.Kind.TOWN, new Spot(10.15, -85.45)),
                new Place("Santiago of Veraguas", Place.Kind.TOWN, new Spot(8.1, -80.98)),
                new Place("Quepos", Place.Kind.TOWN, new Spot(9.44, -84.13)),
                new Place("Panama City", Place.Kind.TOWN, new Spot(9.05, -79.5)),
                new Place("Yaviza", Place.Kind.TOWN, new Spot(8.16, -77.9)),
                new Place("Coban hills", Place.Kind.OTHER_LIMESTONE, new Spot(15.55, -90.2)));
    }
}
