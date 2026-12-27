package melons.innocent.earth.studies.europe;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places Iberia is checked by. */
record IberianPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Santiago", Place.Kind.TOWN, new Spot(42.88, -8.54)),
                new Place("Ourense", Place.Kind.TOWN, new Spot(42.34, -7.86)),
                new Place("Porto", Place.Kind.TOWN, new Spot(41.15, -8.6)),
                new Place("Braga", Place.Kind.TOWN, new Spot(41.55, -8.42)),
                new Place("Oviedo", Place.Kind.TOWN, new Spot(43.36, -5.85)),
                new Place("Bilbao", Place.Kind.TOWN, new Spot(43.26, -2.93)),
                new Place("Potes", Place.Kind.TOWN, new Spot(43.15, -4.62)),
                new Place("San Sebastian", Place.Kind.TOWN, new Spot(43.3, -1.98)),
                new Place("Andorra la Vella", Place.Kind.TOWN, new Spot(42.51, 1.52)),
                new Place("Jaca", Place.Kind.TOWN, new Spot(42.57, -0.55)),
                new Place("Vielha", Place.Kind.TOWN, new Spot(42.7, 0.8)),
                new Place("Zaragoza", Place.Kind.TOWN, new Spot(41.65, -0.89)),
                new Place("Lleida", Place.Kind.TOWN, new Spot(41.62, 0.63)),
                new Place("Logrono", Place.Kind.TOWN, new Spot(42.47, -2.35)),
                new Place("Barcelona", Place.Kind.TOWN, new Spot(41.4, 2.15)),
                new Place("Tarragona", Place.Kind.TOWN, new Spot(41.12, 1.25)),
                new Place("Girona", Place.Kind.TOWN, new Spot(41.98, 2.82)),
                new Place("Teruel", Place.Kind.TOWN, new Spot(40.34, -1.11)),
                new Place("Soria", Place.Kind.TOWN, new Spot(41.77, -2.47)),
                new Place("Morella", Place.Kind.TOWN, new Spot(40.62, -0.1)),
                new Place("Valladolid", Place.Kind.TOWN, new Spot(41.65, -4.72)),
                new Place("Salamanca", Place.Kind.TOWN, new Spot(40.96, -5.66)),
                new Place("Leon", Place.Kind.TOWN, new Spot(42.6, -5.57)),
                new Place("Burgos", Place.Kind.TOWN, new Spot(42.34, -3.7)),
                new Place("Avila", Place.Kind.TOWN, new Spot(40.66, -4.7)),
                new Place("Covilha", Place.Kind.TOWN, new Spot(40.28, -7.5)),
                new Place("Madrid", Place.Kind.TOWN, new Spot(40.42, -3.7)),
                new Place("Toledo", Place.Kind.TOWN, new Spot(39.86, -4.02)),
                new Place("Badajoz", Place.Kind.TOWN, new Spot(38.88, -6.97)),
                new Place("Ciudad Real", Place.Kind.TOWN, new Spot(38.99, -3.93)),
                new Place("Evora", Place.Kind.TOWN, new Spot(38.57, -7.91)),
                new Place("Albacete", Place.Kind.TOWN, new Spot(39, -1.86)),
                new Place("Lisbon", Place.Kind.TOWN, new Spot(38.74, -9.14)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Santarem", Place.Kind.TOWN, new Spot(39.24, -8.69)),
                new Place("Leiria", Place.Kind.TOWN, new Spot(39.74, -8.81)),
                new Place("Seville", Place.Kind.TOWN, new Spot(37.39, -5.99)),
                new Place("Cordoba", Place.Kind.TOWN, new Spot(37.88, -4.77)),
                new Place("Jerez", Place.Kind.TOWN, new Spot(36.7, -6.12)),
                new Place("Granada", Place.Kind.TOWN, new Spot(37.18, -3.6)),
                new Place("Malaga", Place.Kind.TOWN, new Spot(36.72, -4.42)),
                new Place("Almeria", Place.Kind.TOWN, new Spot(36.85, -2.45)),
                new Place("Murcia", Place.Kind.TOWN, new Spot(37.98, -1.13)),
                new Place("Alicante", Place.Kind.TOWN, new Spot(38.36, -0.5)),
                new Place("Valencia", Place.Kind.TOWN, new Spot(39.47, -0.42)),
                new Place("Gandia", Place.Kind.TOWN, new Spot(38.98, -0.2)),
                new Place("Palma", Place.Kind.TOWN, new Spot(39.6, 2.7)),
                new Place("Mahon", Place.Kind.TOWN, new Spot(39.89, 4.24)),
                new Place("Ibiza", Place.Kind.TOWN, new Spot(38.93, 1.42)),
                new Place("Montserrat", Place.Kind.OTHER_PILLARS, new Spot(41.6, 1.81)),
                new Place("Enchanted city of Cuenca", Place.Kind.OTHER_LIMESTONE, new Spot(40.2, -2)),
                new Place("Torcal de Antequera", Place.Kind.OTHER_LIMESTONE, new Spot(36.95, -4.54)));
    }
}
