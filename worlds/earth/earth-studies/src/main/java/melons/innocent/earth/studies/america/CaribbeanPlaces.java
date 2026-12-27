package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the Caribbean islands is checked by. */
record CaribbeanPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Havana", Place.Kind.TOWN, new Spot(23.1, -82.35)),
                new Place("Camaguey", Place.Kind.TOWN, new Spot(21.38, -77.92)),
                new Place("Santa Clara", Place.Kind.TOWN, new Spot(22.4, -79.97)),
                new Place("Vinales", Place.Kind.TOWN, new Spot(22.62, -83.71)),
                new Place("Santiago de Cuba", Place.Kind.TOWN, new Spot(20.05, -75.82)),
                new Place("Baracoa", Place.Kind.TOWN, new Spot(20.3, -74.52)),
                new Place("Andros", Place.Kind.TOWN, new Spot(24.75, -78)),
                new Place("Mandeville", Place.Kind.TOWN, new Spot(18.04, -77.5)),
                new Place("Constanza", Place.Kind.TOWN, new Spot(18.91, -70.75)),
                new Place("Port-au-Prince rim", Place.Kind.TOWN, new Spot(18.4, -72.3)),
                new Place("Santiago", Place.Kind.TOWN, new Spot(19.45, -70.75)),
                new Place("Santo Domingo", Place.Kind.TOWN, new Spot(18.5, -69.9)),
                new Place("Arecibo rim", Place.Kind.TOWN, new Spot(18.4, -66.7)),
                new Place("Ponce", Place.Kind.TOWN, new Spot(18.05, -66.6)),
                new Place("Bridgetown rim", Place.Kind.TOWN, new Spot(13.15, -59.57)),
                new Place("Saint-Claude", Place.Kind.TOWN, new Spot(16.03, -61.7)),
                new Place("Roseau rim", Place.Kind.TOWN, new Spot(15.35, -61.35)),
                new Place("Hills of Vinales", Place.Kind.LIMESTONE_TOWERS, new Spot(22.63, -83.74)),
                new Place("Cockpit country", Place.Kind.OTHER_LIMESTONE, new Spot(18.3, -77.7)),
                new Place("Haitises", Place.Kind.OTHER_LIMESTONE, new Spot(19.02, -69.6)),
                new Place("Karst of Arecibo", Place.Kind.OTHER_LIMESTONE, new Spot(18.38, -66.65)),
                new Place("Pitons", Place.Kind.OTHER_PILLARS, new Spot(13.8, -61.07)));
    }
}
