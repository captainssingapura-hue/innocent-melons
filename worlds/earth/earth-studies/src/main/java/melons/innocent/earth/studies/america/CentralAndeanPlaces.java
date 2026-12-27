package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the central Andes and the desert coast is checked by. */
record CentralAndeanPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Trujillo of Peru", Place.Kind.TOWN, new Spot(-8.1, -79)),
                new Place("Ica", Place.Kind.TOWN, new Spot(-14.07, -75.73)),
                new Place("Lima rim", Place.Kind.TOWN, new Spot(-12, -76.95)),
                new Place("Piura", Place.Kind.TOWN, new Spot(-5.2, -80.63)),
                new Place("Huaraz", Place.Kind.TOWN, new Spot(-9.53, -77.53)),
                new Place("Ayacucho", Place.Kind.TOWN, new Spot(-13.16, -74.22)),
                new Place("Cajamarca", Place.Kind.TOWN, new Spot(-7.16, -78.5)),
                new Place("Cusco", Place.Kind.TOWN, new Spot(-13.52, -71.97)),
                new Place("Huancayo rim", Place.Kind.TOWN, new Spot(-11.9, -75)),
                new Place("Moyobamba", Place.Kind.TOWN, new Spot(-6.05, -76.97)),
                new Place("Putre", Place.Kind.TOWN, new Spot(-18.2, -69.56)),
                new Place("Chivay", Place.Kind.TOWN, new Spot(-15.64, -71.6)),
                new Place("La Paz rim", Place.Kind.TOWN, new Spot(-16.5, -68.2)),
                new Place("Oruro", Place.Kind.TOWN, new Spot(-17.97, -67.11)),
                new Place("Uyuni", Place.Kind.TOWN, new Spot(-20.46, -66.83)),
                new Place("Potosi rim", Place.Kind.TOWN, new Spot(-19.55, -65.7)),
                new Place("Sucre", Place.Kind.TOWN, new Spot(-19.03, -65.26)),
                new Place("Camargo", Place.Kind.TOWN, new Spot(-20.64, -65.21)),
                new Place("Humahuaca", Place.Kind.TOWN, new Spot(-23.2, -65.35)),
                new Place("Camiri rim", Place.Kind.TOWN, new Spot(-20, -63.75)),
                new Place("San Pedro of Jujuy", Place.Kind.TOWN, new Spot(-24.23, -64.87)),
                new Place("Antofagasta de la Sierra", Place.Kind.TOWN, new Spot(-26.06, -67.41)),
                new Place("Susques", Place.Kind.TOWN, new Spot(-23.4, -66.45)),
                new Place("Calama rim", Place.Kind.TOWN, new Spot(-22.45, -69)),
                new Place("Copiapo rim", Place.Kind.TOWN, new Spot(-26.9, -70.2)),
                new Place("Iquique rim", Place.Kind.TOWN, new Spot(-20.3, -69.9)),
                new Place("Cumbemayo", Place.Kind.OTHER_PILLARS, new Spot(-7.19, -78.58)));
    }
}
