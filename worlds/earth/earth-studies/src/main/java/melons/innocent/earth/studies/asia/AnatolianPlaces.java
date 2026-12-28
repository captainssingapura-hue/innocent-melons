package melons.innocent.earth.studies.asia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places Anatolia is checked by. */
record AnatolianPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Trabzon", Place.Kind.TOWN, new Spot(40.95, 39.72)),
                new Place("Kastamonu", Place.Kind.TOWN, new Spot(41.38, 33.78)),
                new Place("Tokat", Place.Kind.TOWN, new Spot(40.31, 36.55)),
                new Place("Zonguldak", Place.Kind.TOWN, new Spot(41.4, 31.85)),
                new Place("Gumushane", Place.Kind.TOWN, new Spot(40.46, 39.48)),
                new Place("Istanbul", Place.Kind.TOWN, new Spot(41.1, 28.8)),
                new Place("Edirne", Place.Kind.TOWN, new Spot(41.65, 26.6)),
                new Place("Bursa", Place.Kind.TOWN, new Spot(40.2, 29.05)),
                new Place("Tekirdag", Place.Kind.TOWN, new Spot(41, 27.5)),
                new Place("Izmir", Place.Kind.TOWN, new Spot(38.42, 27.2)),
                new Place("Denizli", Place.Kind.TOWN, new Spot(37.78, 29.09)),
                new Place("Manisa", Place.Kind.TOWN, new Spot(38.61, 27.43)),
                new Place("Balikesir", Place.Kind.TOWN, new Spot(39.65, 27.89)),
                new Place("Mugla", Place.Kind.TOWN, new Spot(37.22, 28.36)),
                new Place("Ankara", Place.Kind.TOWN, new Spot(39.93, 32.86)),
                new Place("Konya", Place.Kind.TOWN, new Spot(37.95, 32.49)),
                new Place("Kayseri", Place.Kind.TOWN, new Spot(38.73, 35.48)),
                new Place("Sivas", Place.Kind.TOWN, new Spot(39.75, 37.02)),
                new Place("Eskisehir", Place.Kind.TOWN, new Spot(39.78, 30.52)),
                new Place("Isparta", Place.Kind.TOWN, new Spot(37.76, 30.56)),
                new Place("Kahramanmaras", Place.Kind.TOWN, new Spot(37.65, 36.95)),
                new Place("Ermenek", Place.Kind.TOWN, new Spot(36.64, 32.89)),
                new Place("Karaman", Place.Kind.TOWN, new Spot(37.05, 33)),
                new Place("Adana", Place.Kind.TOWN, new Spot(37, 35.32)),
                new Place("Mersin", Place.Kind.TOWN, new Spot(36.85, 34.6)),
                new Place("Erzurum", Place.Kind.TOWN, new Spot(39.9, 41.27)),
                new Place("Van", Place.Kind.TOWN, new Spot(38.5, 43.38)),
                new Place("Kars", Place.Kind.TOWN, new Spot(40.6, 43.1)),
                new Place("Mus", Place.Kind.TOWN, new Spot(38.73, 41.49)),
                new Place("Hakkari", Place.Kind.TOWN, new Spot(37.58, 43.74)),
                new Place("Bitlis", Place.Kind.TOWN, new Spot(38.4, 42.11)),
                new Place("Elazig", Place.Kind.TOWN, new Spot(38.67, 39.22)),
                new Place("Malatya", Place.Kind.TOWN, new Spot(38.35, 38.31)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Nicosia", Place.Kind.TOWN, new Spot(35.17, 33.36)),
                new Place("Limassol", Place.Kind.TOWN, new Spot(34.7, 33.02)),
                new Place("Goreme, towers of soft ash", Place.Kind.OTHER_PILLARS, new Spot(38.65, 34.84)));
    }
}
