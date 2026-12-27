package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the plateaus from Angola to the Zambezi is checked by. */
record NorthernPlateauPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Luanda", Place.Kind.TOWN, new Spot(-8.88, 13.26)),
                new Place("Lobito", Place.Kind.TOWN, new Spot(-12.35, 13.6)),
                new Place("Mocamedes", Place.Kind.TOWN, new Spot(-15.2, 12.2)),
                new Place("Huambo", Place.Kind.TOWN, new Spot(-12.78, 15.74)),
                new Place("Kuito", Place.Kind.TOWN, new Spot(-12.38, 16.93)),
                new Place("Malanje", Place.Kind.TOWN, new Spot(-9.54, 16.34)),
                new Place("Mongu", Place.Kind.TOWN, new Spot(-15.25, 23.13)),
                new Place("Saurimo", Place.Kind.TOWN, new Spot(-9.66, 20.39)),
                new Place("Luena", Place.Kind.TOWN, new Spot(-11.78, 19.92)),
                new Place("Lubumbashi", Place.Kind.TOWN, new Spot(-11.66, 27.48)),
                new Place("Ndola", Place.Kind.TOWN, new Spot(-12.97, 28.64)),
                new Place("Lusaka", Place.Kind.TOWN, new Spot(-15.42, 28.28)),
                new Place("Kasama", Place.Kind.TOWN, new Spot(-10.21, 31.18)),
                new Place("Kariba town rim", Place.Kind.TOWN, new Spot(-16.75, 28.6)),
                new Place("Mfuwe", Place.Kind.TOWN, new Spot(-13.2, 31.9)),
                new Place("Tete", Place.Kind.TOWN, new Spot(-16.4, 33.55)),
                new Place("Harare", Place.Kind.TOWN, new Spot(-17.83, 31.05)),
                new Place("Bulawayo", Place.Kind.TOWN, new Spot(-20.15, 28.58)),
                new Place("Mutare rim", Place.Kind.TOWN, new Spot(-19, 32.4)),
                new Place("Masvingo", Place.Kind.TOWN, new Spot(-20.07, 30.83)),
                new Place("Beira", Place.Kind.TOWN, new Spot(-19.8, 34.85)),
                new Place("Inhambane", Place.Kind.TOWN, new Spot(-23.87, 35.4)),
                new Place("Maputo", Place.Kind.TOWN, new Spot(-25.93, 32.5)),
                new Place("Black Rocks of Pungo Andongo", Place.Kind.OTHER_PILLARS, new Spot(-9.67, 15.58)));
    }
}
