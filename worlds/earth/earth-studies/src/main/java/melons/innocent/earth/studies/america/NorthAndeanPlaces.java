package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the northern Andes and the Guianas is checked by. */
record NorthAndeanPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Quibdo", Place.Kind.TOWN, new Spot(5.69, -76.66)),
                new Place("Tumaco rim", Place.Kind.TOWN, new Spot(1.7, -78.6)),
                new Place("Buenaventura", Place.Kind.TOWN, new Spot(3.88, -76.98)),
                new Place("Guayaquil", Place.Kind.TOWN, new Spot(-2.15, -79.9)),
                new Place("Portoviejo", Place.Kind.TOWN, new Spot(-1.05, -80.45)),
                new Place("Bellavista", Place.Kind.TOWN, new Spot(-0.69, -90.32)),
                new Place("Quito", Place.Kind.TOWN, new Spot(-0.2, -78.5)),
                new Place("Medellin", Place.Kind.TOWN, new Spot(6.25, -75.57)),
                new Place("Pasto", Place.Kind.TOWN, new Spot(1.21, -77.28)),
                new Place("Cuenca", Place.Kind.TOWN, new Spot(-2.9, -79)),
                new Place("Cali", Place.Kind.TOWN, new Spot(3.45, -76.5)),
                new Place("Barrancabermeja", Place.Kind.TOWN, new Spot(7.06, -73.86)),
                new Place("Neiva", Place.Kind.TOWN, new Spot(2.95, -75.27)),
                new Place("Bogota", Place.Kind.TOWN, new Spot(4.65, -74.08)),
                new Place("Tunja", Place.Kind.TOWN, new Spot(5.53, -73.36)),
                new Place("Bucaramanga", Place.Kind.TOWN, new Spot(7.13, -73.11)),
                new Place("Barranquilla", Place.Kind.TOWN, new Spot(10.95, -74.8)),
                new Place("Monteria", Place.Kind.TOWN, new Spot(8.75, -75.88)),
                new Place("Riohacha", Place.Kind.TOWN, new Spot(11.45, -72.9)),
                new Place("Maracaibo", Place.Kind.TOWN, new Spot(10.65, -71.65)),
                new Place("El Vigia", Place.Kind.TOWN, new Spot(8.63, -71.65)),
                new Place("Merida of Venezuela", Place.Kind.TOWN, new Spot(8.6, -71.14)),
                new Place("Trujillo", Place.Kind.TOWN, new Spot(9.37, -70.43)),
                new Place("Coro", Place.Kind.TOWN, new Spot(11.35, -69.68)),
                new Place("Carora", Place.Kind.TOWN, new Spot(10.17, -70.08)),
                new Place("Caracas", Place.Kind.TOWN, new Spot(10.48, -66.9)),
                new Place("Cumana rim", Place.Kind.TOWN, new Spot(10.4, -64)),
                new Place("Port of Spain rim", Place.Kind.TOWN, new Spot(10.55, -61.35)),
                new Place("San Fernando", Place.Kind.TOWN, new Spot(7.89, -67.47)),
                new Place("Villavicencio", Place.Kind.TOWN, new Spot(4.13, -73.55)),
                new Place("El Tigre", Place.Kind.TOWN, new Spot(8.89, -64.25)),
                new Place("Yopal", Place.Kind.TOWN, new Spot(5.34, -72.4)),
                new Place("Georgetown", Place.Kind.TOWN, new Spot(6.75, -58.15)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Tucupita", Place.Kind.TOWN, new Spot(9.06, -62.05)),
                new Place("Paramaribo", Place.Kind.TOWN, new Spot(5.8, -55.17)),
                new Place("Kavanayen", Place.Kind.TOWN, new Spot(5.6, -61.75)),
                new Place("Lethem", Place.Kind.TOWN, new Spot(3.38, -59.8)),
                new Place("Saul", Place.Kind.TOWN, new Spot(3.62, -53.2)),
                new Place("Puerto Ayacucho", Place.Kind.TOWN, new Spot(5.66, -67.4)),
                new Place("Roraima", Place.Kind.OTHER_PILLARS, new Spot(5.15, -60.76)),
                new Place("Auyan-tepui", Place.Kind.OTHER_PILLARS, new Spot(5.9, -62.55)));
    }
}
