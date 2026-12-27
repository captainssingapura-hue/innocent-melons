package melons.innocent.earth.studies.europe;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places Finland, Kola and Karelia is checked by. */
record FinnishPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Karasjok", Place.Kind.TOWN, new Spot(69.47, 25.51)),
                new Place("Inari", Place.Kind.TOWN, new Spot(68.91, 27.03)),
                new Place("Kautokeino", Place.Kind.TOWN, new Spot(69.01, 23.04)),
                new Place("Muonio", Place.Kind.TOWN, new Spot(67.96, 23.68)),
                new Place("Murmansk", Place.Kind.TOWN, new Spot(68.97, 33.08)),
                new Place("Kirovsk", Place.Kind.TOWN, new Spot(67.61, 33.67)),
                new Place("Apatity", Place.Kind.TOWN, new Spot(67.57, 33.4)),
                new Place("Rovaniemi", Place.Kind.TOWN, new Spot(66.5, 25.73)),
                new Place("Kuusamo", Place.Kind.TOWN, new Spot(65.97, 29.18)),
                new Place("Salla", Place.Kind.TOWN, new Spot(66.83, 28.67)),
                new Place("Oulu", Place.Kind.TOWN, new Spot(65.01, 25.47)),
                new Place("Vaasa", Place.Kind.TOWN, new Spot(63.1, 21.62)),
                new Place("Kokkola", Place.Kind.TOWN, new Spot(63.84, 23.13)),
                new Place("Pori", Place.Kind.TOWN, new Spot(61.49, 21.8)),
                new Place("Jyvaskyla", Place.Kind.TOWN, new Spot(62.24, 25.75)),
                new Place("Kuopio", Place.Kind.TOWN, new Spot(62.89, 27.68)),
                new Place("Tampere", Place.Kind.TOWN, new Spot(61.5, 23.76)),
                new Place("Joensuu", Place.Kind.TOWN, new Spot(62.6, 29.76)),
                new Place("Helsinki", Place.Kind.TOWN, new Spot(60.17, 24.94)),
                new Place("Turku", Place.Kind.TOWN, new Spot(60.45, 22.27)),
                new Place("Kotka", Place.Kind.TOWN, new Spot(60.54, 26.9)),
                new Place("Mariehamn", Place.Kind.TOWN, new Spot(60.1, 19.94)),
                new Place("Petrozavodsk", Place.Kind.TOWN, new Spot(61.79, 34.36)),
                new Place("Kem", Place.Kind.TOWN, new Spot(64.95, 34.58)),
                new Place("Segezha", Place.Kind.TOWN, new Spot(63.74, 34.31)),
                new Place("Sortavala", Place.Kind.TOWN, new Spot(61.7, 30.69)));
    }
}
