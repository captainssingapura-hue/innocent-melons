package melons.innocent.earth.studies.russia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places Baikal, the Amur and the islands is checked by. */
record FarEasternPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Ulan-Ude rim", Place.Kind.TOWN, new Spot(52.3, 107)),
                new Place("Severobaykalsk", Place.Kind.TOWN, new Spot(55.65, 109.4)),
                new Place("Barguzin", Place.Kind.TOWN, new Spot(53.7, 109.8)),
                new Place("Bodaybo", Place.Kind.TOWN, new Spot(57.85, 114.19)),
                new Place("Chara", Place.Kind.TOWN, new Spot(56.9, 118.27)),
                new Place("Kyakhta", Place.Kind.TOWN, new Spot(50.38, 106.5)),
                new Place("Petrovsk-Zabaykalsky", Place.Kind.TOWN, new Spot(51.28, 108.84)),
                new Place("Romanovka", Place.Kind.TOWN, new Spot(53.2, 112.77)),
                new Place("Bagdarin", Place.Kind.TOWN, new Spot(54.44, 113.59)),
                new Place("Chita", Place.Kind.TOWN, new Spot(52.03, 113.5)),
                new Place("Nerchinsk", Place.Kind.TOWN, new Spot(51.98, 116.58)),
                new Place("Mogocha", Place.Kind.TOWN, new Spot(53.73, 119.77)),
                new Place("Aldan", Place.Kind.TOWN, new Spot(58.6, 125.4)),
                new Place("Neryungri", Place.Kind.TOWN, new Spot(56.66, 124.72)),
                new Place("Ayan", Place.Kind.TOWN, new Spot(56.46, 138.17)),
                new Place("Chulman ridge", Place.Kind.TOWN, new Spot(55.6, 125)),
                new Place("Blagoveshchensk", Place.Kind.TOWN, new Spot(50.29, 127.6)),
                new Place("Svobodny", Place.Kind.TOWN, new Spot(51.4, 128.15)),
                new Place("Chegdomyn", Place.Kind.TOWN, new Spot(51.12, 133.03)),
                new Place("Birobidzhan hills", Place.Kind.TOWN, new Spot(49.2, 131.4)),
                new Place("Khabarovsk", Place.Kind.TOWN, new Spot(48.5, 135.15)),
                new Place("Komsomolsk", Place.Kind.TOWN, new Spot(50.55, 136.95)),
                new Place("Dalnegorsk", Place.Kind.TOWN, new Spot(44.56, 135.57)),
                new Place("Arsenyev", Place.Kind.TOWN, new Spot(44.17, 133.3)),
                new Place("Vladivostok", Place.Kind.TOWN, new Spot(43.15, 131.95)),
                new Place("Ussuriysk", Place.Kind.TOWN, new Spot(43.8, 131.95)),
                new Place("Spassk", Place.Kind.TOWN, new Spot(44.6, 132.8)),
                new Place("Okha", Place.Kind.TOWN, new Spot(53.58, 142.95)),
                new Place("Nogliki", Place.Kind.TOWN, new Spot(51.83, 143.15)),
                new Place("Yuzhno-Sakhalinsk", Place.Kind.TOWN, new Spot(46.96, 142.74)),
                new Place("Poronaysk", Place.Kind.TOWN, new Spot(49.22, 143.1)),
                new Place("Kurilsk", Place.Kind.TOWN, new Spot(45.23, 147.88)));
    }
}
