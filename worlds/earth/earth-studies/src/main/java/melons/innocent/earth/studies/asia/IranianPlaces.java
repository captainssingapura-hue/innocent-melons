package melons.innocent.earth.studies.asia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places Iran is checked by. */
record IranianPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Rasht", Place.Kind.TOWN, new Spot(37.28, 49.58)),
                new Place("Babolsar", Place.Kind.TOWN, new Spot(36.7, 52.65)),
                new Place("Gorgan", Place.Kind.TOWN, new Spot(36.84, 54.44)),
                new Place("Khalkhal", Place.Kind.TOWN, new Spot(37.62, 48.53)),
                new Place("Dizin", Place.Kind.TOWN, new Spot(36.05, 51.42)),
                new Place("Ardabil", Place.Kind.TOWN, new Spot(38.25, 48.3)),
                new Place("Tabriz", Place.Kind.TOWN, new Spot(38.08, 46.29)),
                new Place("Urmia", Place.Kind.TOWN, new Spot(37.55, 45.07)),
                new Place("Maragheh", Place.Kind.TOWN, new Spot(37.39, 46.24)),
                new Place("Zanjan", Place.Kind.TOWN, new Spot(36.67, 48.48)),
                new Place("Bojnurd", Place.Kind.TOWN, new Spot(37.47, 57.33)),
                new Place("Mashhad", Place.Kind.TOWN, new Spot(36.3, 59.6)),
                new Place("Quchan", Place.Kind.TOWN, new Spot(37.11, 58.51)),
                new Place("Hamadan", Place.Kind.TOWN, new Spot(34.8, 48.52)),
                new Place("Isfahan", Place.Kind.TOWN, new Spot(32.65, 51.67)),
                new Place("Sanandaj", Place.Kind.TOWN, new Spot(35.31, 47)),
                new Place("Arak", Place.Kind.TOWN, new Spot(34.09, 49.69)),
                new Place("Sirjan", Place.Kind.TOWN, new Spot(29.45, 55.68)),
                new Place("Shiraz", Place.Kind.TOWN, new Spot(29.61, 52.54)),
                new Place("Khorramabad", Place.Kind.TOWN, new Spot(33.49, 48.36)),
                new Place("Lar", Place.Kind.TOWN, new Spot(27.68, 54.34)),
                new Place("Ilam", Place.Kind.TOWN, new Spot(33.64, 46.42)),
                new Place("Yasuj", Place.Kind.TOWN, new Spot(30.67, 51.59)),
                new Place("Semnan", Place.Kind.TOWN, new Spot(35.58, 53.39)),
                new Place("Tehran", Place.Kind.TOWN, new Spot(35.69, 51.39)),
                new Place("Kashan", Place.Kind.TOWN, new Spot(33.98, 51.44)),
                new Place("Garmsar", Place.Kind.TOWN, new Spot(35.22, 52.34)),
                new Place("Yazd", Place.Kind.TOWN, new Spot(31.9, 54.37)),
                new Place("Kerman", Place.Kind.TOWN, new Spot(30.29, 57.06)),
                new Place("Nain", Place.Kind.TOWN, new Spot(32.86, 53.09)),
                new Place("Tabas", Place.Kind.TOWN, new Spot(33.6, 56.93)),
                new Place("Shahdad", Place.Kind.TOWN, new Spot(30.42, 57.71)),
                new Place("Birjand", Place.Kind.TOWN, new Spot(32.87, 59.22)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Zahedan", Place.Kind.TOWN, new Spot(29.5, 60.86)),
                new Place("Torbat-e Heydarieh", Place.Kind.TOWN, new Spot(35.27, 59.22)),
                new Place("Iranshahr", Place.Kind.TOWN, new Spot(27.2, 60.68)),
                new Place("Kahnuj", Place.Kind.TOWN, new Spot(27.95, 57.7)),
                new Place("Chabahar", Place.Kind.TOWN, new Spot(25.3, 60.64)),
                new Place("Nikshahr", Place.Kind.TOWN, new Spot(26.22, 60.21)));
    }
}
