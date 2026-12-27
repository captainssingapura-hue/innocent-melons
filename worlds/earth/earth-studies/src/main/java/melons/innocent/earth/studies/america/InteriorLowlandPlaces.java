package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the inner lowlands and the Ozarks is checked by. */
record InteriorLowlandPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Duluth", Place.Kind.TOWN, new Spot(46.79, -92.1)),
                new Place("Rhinelander", Place.Kind.TOWN, new Spot(45.64, -89.41)),
                new Place("Marquette rim", Place.Kind.TOWN, new Spot(46.5, -87.6)),
                new Place("Minneapolis", Place.Kind.TOWN, new Spot(44.98, -93.27)),
                new Place("Fargo", Place.Kind.TOWN, new Spot(46.88, -96.8)),
                new Place("Ames", Place.Kind.TOWN, new Spot(42.03, -93.62)),
                new Place("Sioux Falls rim", Place.Kind.TOWN, new Spot(43.7, -96.9)),
                new Place("La Crosse", Place.Kind.TOWN, new Spot(43.8, -91.2)),
                new Place("Viroqua", Place.Kind.TOWN, new Spot(43.56, -90.89)),
                new Place("Chicago", Place.Kind.TOWN, new Spot(41.85, -87.75)),
                new Place("Detroit", Place.Kind.TOWN, new Spot(42.35, -83.2)),
                new Place("Milwaukee", Place.Kind.TOWN, new Spot(43.04, -87.97)),
                new Place("Indianapolis", Place.Kind.TOWN, new Spot(39.9, -86.15)),
                new Place("Omaha", Place.Kind.TOWN, new Spot(41.2, -96.05)),
                new Place("Springfield of Illinois", Place.Kind.TOWN, new Spot(39.4, -89.8)),
                new Place("Kansas City", Place.Kind.TOWN, new Spot(39.2, -94.6)),
                new Place("Oklahoma City", Place.Kind.TOWN, new Spot(35.47, -97.52)),
                new Place("Wichita", Place.Kind.TOWN, new Spot(37.69, -97.34)),
                new Place("Tulsa", Place.Kind.TOWN, new Spot(36.15, -95.99)),
                new Place("Fort Worth rim", Place.Kind.TOWN, new Spot(32.8, -97.9)),
                new Place("Springfield", Place.Kind.TOWN, new Spot(37.21, -93.29)),
                new Place("Rolla", Place.Kind.TOWN, new Spot(37.95, -91.77)),
                new Place("Mena", Place.Kind.TOWN, new Spot(34.59, -94.24)),
                new Place("Fort Smith rim", Place.Kind.TOWN, new Spot(35.3, -94.3)),
                new Place("Nashville", Place.Kind.TOWN, new Spot(36.16, -86.78)),
                new Place("Lexington", Place.Kind.TOWN, new Spot(38.04, -84.5)),
                new Place("Bowling Green", Place.Kind.TOWN, new Spot(36.97, -86.45)));
    }
}
