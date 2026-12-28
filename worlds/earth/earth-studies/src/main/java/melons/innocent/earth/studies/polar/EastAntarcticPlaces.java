package melons.innocent.earth.studies.polar;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places East Antarctica is checked by. */
record EastAntarcticPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Vostok", Place.Kind.TOWN, new Spot(-78.46, 106.84)),
                new Place("Dome C", Place.Kind.TOWN, new Spot(-75.1, 123.35)),
                new Place("Dome A", Place.Kind.TOWN, new Spot(-80.4, 77.4)),
                new Place("Novolazarevskaya", Place.Kind.TOWN, new Spot(-70.78, 11.8)),
                new Place("Troll", Place.Kind.TOWN, new Spot(-72.01, 2.53)),
                new Place("Molodyozhnaya", Place.Kind.TOWN, new Spot(-67.75, 46.2)),
                new Place("Mawson inland", Place.Kind.TOWN, new Spot(-67.9, 62.9)),
                new Place("Beaver Lake", Place.Kind.TOWN, new Spot(-70.8, 68.3)),
                new Place("Casey inland", Place.Kind.TOWN, new Spot(-66.4, 111)),
                new Place("Dumont inland", Place.Kind.TOWN, new Spot(-67, 139.5)),
                new Place("Fenris", Place.Kind.OTHER_PILLARS, new Spot(-71.75, 8.3)));
    }
}
