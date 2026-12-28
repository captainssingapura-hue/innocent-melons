package melons.innocent.earth.studies.russia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places West Siberia and the Altai is checked by. */
record WestSiberianPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Seyakha", Place.Kind.TOWN, new Spot(70.17, 72.4)),
                new Place("Tambey", Place.Kind.TOWN, new Spot(71.5, 71.8)),
                new Place("Yamburg", Place.Kind.TOWN, new Spot(67.92, 74.8)),
                new Place("Nadym", Place.Kind.TOWN, new Spot(65.53, 72.52)),
                new Place("Salekhard", Place.Kind.TOWN, new Spot(66.53, 66.6)),
                new Place("Urengoy", Place.Kind.TOWN, new Spot(65.96, 78.37)),
                new Place("Noyabrsk", Place.Kind.TOWN, new Spot(63.2, 75.45)),
                new Place("Beryozovo", Place.Kind.TOWN, new Spot(63.93, 65.05)),
                new Place("Surgut", Place.Kind.TOWN, new Spot(61.25, 73.4)),
                new Place("Nizhnevartovsk", Place.Kind.TOWN, new Spot(60.94, 76.55)),
                new Place("Khanty-Mansiysk", Place.Kind.TOWN, new Spot(61, 69)),
                new Place("Tobolsk", Place.Kind.TOWN, new Spot(58.2, 68.25)),
                new Place("Tomsk", Place.Kind.TOWN, new Spot(56.7, 84.9)),
                new Place("Kolpashevo", Place.Kind.TOWN, new Spot(58.3, 82.9)),
                new Place("Tyumen", Place.Kind.TOWN, new Spot(57.15, 65.53)),
                new Place("Omsk", Place.Kind.TOWN, new Spot(54.98, 73.37)),
                new Place("Kurgan", Place.Kind.TOWN, new Spot(55.45, 65.3)),
                new Place("Novosibirsk", Place.Kind.TOWN, new Spot(54.95, 82.7)),
                new Place("Barnaul", Place.Kind.TOWN, new Spot(53.35, 83.6)),
                new Place("Slavgorod", Place.Kind.TOWN, new Spot(53, 78.65)),
                new Place("Gorno-Altaysk", Place.Kind.TOWN, new Spot(51.8, 85.96)),
                new Place("Kosh-Agach", Place.Kind.TOWN, new Spot(50, 88.67)),
                new Place("Kemerovo", Place.Kind.TOWN, new Spot(55.35, 86.09)),
                new Place("Novokuznetsk", Place.Kind.TOWN, new Spot(53.76, 87.11)),
                new Place("Abakan", Place.Kind.TOWN, new Spot(53.72, 91.43)),
                new Place("Uzhur", Place.Kind.TOWN, new Spot(55.3, 89.83)),
                new Place("Yergaki", Place.Kind.TOWN, new Spot(52.8, 93.25)),
                new Place("Kyzyl", Place.Kind.TOWN, new Spot(51.72, 94.45)),
                new Place("Chadan", Place.Kind.TOWN, new Spot(51.28, 91.58)),
                new Place("Orlik", Place.Kind.TOWN, new Spot(52.5, 99.8)),
                new Place("Mana", Place.Kind.TOWN, new Spot(55, 93.5)));
    }
}
