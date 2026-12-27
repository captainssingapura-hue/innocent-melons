package melons.innocent.earth.studies.asia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places Afghanistan is checked by. */
record AfghanPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Mazar-i-Sharif", Place.Kind.TOWN, new Spot(36.71, 67.11)),
                new Place("Kunduz", Place.Kind.TOWN, new Spot(36.73, 68.87)),
                new Place("Sheberghan", Place.Kind.TOWN, new Spot(36.67, 65.75)),
                new Place("Maymana", Place.Kind.TOWN, new Spot(35.92, 64.78)),
                new Place("Faizabad", Place.Kind.TOWN, new Spot(37.12, 70.58)),
                new Place("Bamyan", Place.Kind.TOWN, new Spot(34.82, 67.83)),
                new Place("Panjshir", Place.Kind.TOWN, new Spot(35.31, 69.52)),
                new Place("Chaghcharan", Place.Kind.TOWN, new Spot(34.52, 65.25)),
                new Place("Herat", Place.Kind.TOWN, new Spot(34.35, 62.2)),
                new Place("Tarinkot", Place.Kind.TOWN, new Spot(32.63, 65.87)),
                new Place("Kabul", Place.Kind.TOWN, new Spot(34.53, 69.17)),
                new Place("Jalalabad", Place.Kind.TOWN, new Spot(34.43, 70.45)),
                new Place("Gardez", Place.Kind.TOWN, new Spot(33.6, 69.23)),
                new Place("Ghazni", Place.Kind.TOWN, new Spot(33.55, 68.42)),
                new Place("Lashkargah", Place.Kind.TOWN, new Spot(31.59, 64.37)),
                new Place("Kandahar", Place.Kind.TOWN, new Spot(31.62, 65.71)),
                new Place("Farah", Place.Kind.TOWN, new Spot(32.37, 62.11)),
                new Place("Zabol", Place.Kind.TOWN, new Spot(31.03, 61.49)));
    }
}
