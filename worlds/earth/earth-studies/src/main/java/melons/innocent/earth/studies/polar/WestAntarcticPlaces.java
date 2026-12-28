package melons.innocent.earth.studies.polar;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places West Antarctica and the Transantarctic Mountains is checked by. */
record WestAntarcticPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Dry valleys", Place.Kind.TOWN, new Spot(-77.5, 161.8)),
                new Place("Cape Hallett inland", Place.Kind.TOWN, new Spot(-72.4, 169.5)),
                new Place("Beardmore", Place.Kind.TOWN, new Spot(-84, 166)),
                new Place("Pole station side", Place.Kind.TOWN, new Spot(-89.5, 221)),
                new Place("Shelf camp", Place.Kind.TOWN, new Spot(-80, 185)),
                new Place("Executive Committee Range", Place.Kind.TOWN, new Spot(-77.2, 233.5)),
                new Place("Byrd", Place.Kind.TOWN, new Spot(-80, 240.5)),
                new Place("Vinson", Place.Kind.TOWN, new Spot(-78.53, 274.38)),
                new Place("Berkner", Place.Kind.TOWN, new Spot(-79.5, 312.5)),
                new Place("Halley inland", Place.Kind.TOWN, new Spot(-77, 337)),
                new Place("Eternity Range", Place.Kind.TOWN, new Spot(-69.8, 295.5)));
    }
}
