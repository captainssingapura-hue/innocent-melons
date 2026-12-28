package melons.innocent.earth.studies.europe;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the north of the plain and the Ural is checked by. */
record NorthernPlainPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Vilnius", Place.Kind.TOWN, new Spot(54.9, 25.3)),
                new Place("Riga", Place.Kind.TOWN, new Spot(56.9, 24.3)),
                new Place("Kaliningrad", Place.Kind.TOWN, new Spot(54.7, 20.6)),
                new Place("Daugavpils", Place.Kind.TOWN, new Spot(55.88, 26.53)),
                new Place("Tallinn", Place.Kind.TOWN, new Spot(59.4, 24.75)),
                new Place("Saint Petersburg", Place.Kind.TOWN, new Spot(59.9, 30.4)),
                new Place("Tartu", Place.Kind.TOWN, new Spot(58.38, 26.72)),
                new Place("Novgorod", Place.Kind.TOWN, new Spot(58.52, 31.27)),
                new Place("Arkhangelsk", Place.Kind.TOWN, new Spot(64.54, 40.55)),
                new Place("Kargopol", Place.Kind.TOWN, new Spot(61.5, 38.95)),
                new Place("Vologda of the lakes", Place.Kind.TOWN, new Spot(60, 36.5)),
                new Place("Minsk", Place.Kind.TOWN, new Spot(53.9, 27.57)),
                new Place("Smolensk", Place.Kind.TOWN, new Spot(54.78, 32.05)),
                new Place("Moscow", Place.Kind.TOWN, new Spot(55.75, 37.4)),
                new Place("Yaroslavl", Place.Kind.TOWN, new Spot(57.63, 39.87)),
                new Place("Rybinsk", Place.Kind.TOWN, new Spot(58.05, 38.84)),
                new Place("Vladimir", Place.Kind.TOWN, new Spot(56.13, 40.41)),
                new Place("Tver", Place.Kind.TOWN, new Spot(57.1, 35.9)),
                new Place("Kotlas", Place.Kind.TOWN, new Spot(61.26, 46.65)),
                new Place("Syktyvkar", Place.Kind.TOWN, new Spot(61.67, 50.84)),
                new Place("Vologda", Place.Kind.TOWN, new Spot(60, 40.3)),
                new Place("Kirov", Place.Kind.TOWN, new Spot(58.6, 49.66)),
                new Place("Perm", Place.Kind.TOWN, new Spot(58.01, 56.25)),
                new Place("Izhevsk", Place.Kind.TOWN, new Spot(56.85, 53.2)),
                new Place("Kostroma forest", Place.Kind.TOWN, new Spot(58.5, 45)),
                new Place("Ukhta", Place.Kind.TOWN, new Spot(63.57, 53.7)),
                new Place("Usinsk", Place.Kind.TOWN, new Spot(65.99, 57.53)),
                new Place("Naryan-Mar", Place.Kind.TOWN, new Spot(67.7, 53.3)),
                new Place("Pechora", Place.Kind.TOWN, new Spot(65.15, 57.22)),
                new Place("Amderma", Place.Kind.TOWN, new Spot(69.72, 61.68)),
                new Place("Sob", Place.Kind.TOWN, new Spot(67.05, 65.4)),
                new Place("Yekaterinburg", Place.Kind.TOWN, new Spot(56.84, 60.6)),
                new Place("Nizhny Tagil", Place.Kind.TOWN, new Spot(57.92, 59.97)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Beloretsk", Place.Kind.TOWN, new Spot(53.97, 58.4)),
                new Place("Zlatoust", Place.Kind.TOWN, new Spot(55.17, 59.65)),
                new Place("Magnitogorsk", Place.Kind.TOWN, new Spot(53.41, 58.98)),
                new Place("Orsk", Place.Kind.TOWN, new Spot(51.2, 58.6)),
                new Place("Seven pillars of the northern Ural", Place.Kind.OTHER_PILLARS, new Spot(62.22, 59.3)));
    }
}
