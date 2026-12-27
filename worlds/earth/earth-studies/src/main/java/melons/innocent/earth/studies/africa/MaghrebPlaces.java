package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the Maghreb is checked by. */
record MaghrebPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Algiers", Place.Kind.TOWN, new Spot(36.7, 3.05)),
                new Place("Oran", Place.Kind.TOWN, new Spot(35.65, -0.6)),
                new Place("Chefchaouen", Place.Kind.TOWN, new Spot(35.17, -5.27)),
                new Place("Constantine", Place.Kind.TOWN, new Spot(36.45, 6.6)),
                new Place("Casablanca", Place.Kind.TOWN, new Spot(33.55, -7.55)),
                new Place("Marrakesh", Place.Kind.TOWN, new Spot(31.63, -8)),
                new Place("Fes", Place.Kind.TOWN, new Spot(34.05, -5.05)),
                new Place("Ifrane", Place.Kind.TOWN, new Spot(33.53, -5.11)),
                new Place("Imilchil", Place.Kind.TOWN, new Spot(32.16, -5.63)),
                new Place("Tafraout", Place.Kind.TOWN, new Spot(29.72, -8.98)),
                new Place("Ouarzazate", Place.Kind.TOWN, new Spot(30.85, -6.9)),
                new Place("Taroudant", Place.Kind.TOWN, new Spot(30.45, -8.87)),
                new Place("Mecheria", Place.Kind.TOWN, new Spot(33.55, -0.28)),
                new Place("Djelfa plains", Place.Kind.TOWN, new Spot(35.2, 2.9)),
                new Place("Aflou", Place.Kind.TOWN, new Spot(34.11, 2.1)),
                new Place("Ain Sefra", Place.Kind.TOWN, new Spot(32.75, -0.58)),
                new Place("Laghouat ridge", Place.Kind.TOWN, new Spot(33.9, 2.6)),
                new Place("Batna", Place.Kind.TOWN, new Spot(35.55, 6.17)),
                new Place("Tebessa", Place.Kind.TOWN, new Spot(35.4, 8.1)),
                new Place("Kasserine", Place.Kind.TOWN, new Spot(35.18, 8.8)),
                new Place("Sfax", Place.Kind.TOWN, new Spot(34.75, 10.7)),
                new Place("Sousse", Place.Kind.TOWN, new Spot(35.8, 10.55)),
                new Place("Kairouan", Place.Kind.TOWN, new Spot(35.68, 10.1)));
    }
}
