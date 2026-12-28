package melons.innocent.earth.studies.asia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the north of Arabia and the Levant is checked by. */
record NorthArabianPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Erbil", Place.Kind.TOWN, new Spot(36.19, 44.01)),
                new Place("Kirkuk", Place.Kind.TOWN, new Spot(35.47, 44.39)),
                new Place("Mosul", Place.Kind.TOWN, new Spot(36.34, 43.13)),
                new Place("Hasakah", Place.Kind.TOWN, new Spot(36.5, 40.75)),
                new Place("Deir ez-Zor", Place.Kind.TOWN, new Spot(35.34, 40.14)),
                new Place("Raqqa", Place.Kind.TOWN, new Spot(35.95, 39.01)),
                new Place("Baghdad", Place.Kind.TOWN, new Spot(33.31, 44.37)),
                new Place("Basra", Place.Kind.TOWN, new Spot(30.51, 47.78)),
                new Place("Ahvaz", Place.Kind.TOWN, new Spot(31.32, 48.67)),
                new Place("Najaf", Place.Kind.TOWN, new Spot(32, 44.34)),
                new Place("Tel Aviv", Place.Kind.TOWN, new Spot(32.08, 34.78)),
                new Place("Tartus", Place.Kind.TOWN, new Spot(34.89, 35.9)),
                new Place("Haifa", Place.Kind.TOWN, new Spot(32.8, 35)),
                new Place("Jerusalem", Place.Kind.TOWN, new Spot(31.78, 35.22)),
                new Place("Amman", Place.Kind.TOWN, new Spot(31.95, 35.93)),
                new Place("Zahle", Place.Kind.TOWN, new Spot(33.85, 35.9)),
                new Place("Hama", Place.Kind.TOWN, new Spot(35.13, 36.75)),
                new Place("Suwayda", Place.Kind.TOWN, new Spot(32.71, 36.57)),
                new Place("Azraq", Place.Kind.TOWN, new Spot(31.83, 36.82)),
                new Place("Palmyra", Place.Kind.TOWN, new Spot(34.55, 38.27)),
                new Place("Rutbah", Place.Kind.TOWN, new Spot(33.04, 40.29)),
                new Place("Arar", Place.Kind.TOWN, new Spot(30.98, 41.02)),
                new Place("Rafha", Place.Kind.TOWN, new Spot(29.63, 43.49)),
                new Place("Tabuk", Place.Kind.TOWN, new Spot(28.38, 36.57)),
                new Place("Tayma", Place.Kind.TOWN, new Spot(27.63, 38.54)),
                new Place("Jubbah", Place.Kind.TOWN, new Spot(28.03, 40.93)),
                new Place("Bekaa and the towers of rock at Faraya", Place.Kind.OTHER_LIMESTONE, new Spot(34, 35.83)),
                new Place("Wadi Rum", Place.Kind.OTHER_PILLARS, new Spot(29.57, 35.42)));
    }
}
