package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the Appalachian lands and the coastal plains is checked by. */
record AppalachianAndCoastPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Rochester", Place.Kind.TOWN, new Spot(43.12, -77.61)),
                new Place("Syracuse", Place.Kind.TOWN, new Spot(43.08, -76.15)),
                new Place("Charleston", Place.Kind.TOWN, new Spot(38.35, -81.63)),
                new Place("Pittsburgh", Place.Kind.TOWN, new Spot(40.44, -79.99)),
                new Place("Binghamton", Place.Kind.TOWN, new Spot(42.1, -75.9)),
                new Place("Asheville rim plateau", Place.Kind.TOWN, new Spot(36.5, -84.5)),
                new Place("Knoxville", Place.Kind.TOWN, new Spot(35.96, -84.1)),
                new Place("Harrisburg rim", Place.Kind.TOWN, new Spot(40.45, -77.2)),
                new Place("Roanoke rim", Place.Kind.TOWN, new Spot(37.5, -80.1)),
                new Place("Albany", Place.Kind.TOWN, new Spot(42.65, -73.85)),
                new Place("Asheville", Place.Kind.TOWN, new Spot(35.59, -82.55)),
                new Place("Shenandoah", Place.Kind.TOWN, new Spot(38.5, -78.35)),
                new Place("Charlotte", Place.Kind.TOWN, new Spot(35.23, -80.84)),
                new Place("Atlanta", Place.Kind.TOWN, new Spot(33.75, -84.39)),
                new Place("Richmond rim", Place.Kind.TOWN, new Spot(37.6, -78)),
                new Place("Philadelphia", Place.Kind.TOWN, new Spot(40, -75.3)),
                new Place("Boston", Place.Kind.TOWN, new Spot(42.36, -71.1)),
                new Place("Burlington rim", Place.Kind.TOWN, new Spot(44.4, -72.6)),
                new Place("Bangor", Place.Kind.TOWN, new Spot(44.8, -68.78)),
                new Place("Hartford", Place.Kind.TOWN, new Spot(41.76, -72.68)),
                new Place("Saranac Lake", Place.Kind.TOWN, new Spot(44.3, -74.13)),
                new Place("Malone", Place.Kind.TOWN, new Spot(44.88, -74.4)),
                new Place("Plattsburgh", Place.Kind.TOWN, new Spot(44.75, -73.5)),
                new Place("Norfolk", Place.Kind.TOWN, new Spot(36.8, -76.2)),
                new Place("Savannah", Place.Kind.TOWN, new Spot(32.08, -81.15)),
                new Place("Charleston of Carolina", Place.Kind.TOWN, new Spot(32.85, -80)),
                new Place("Dover", Place.Kind.TOWN, new Spot(39.16, -75.52)),
                new Place("Orlando", Place.Kind.TOWN, new Spot(28.54, -81.38)),
                new Place("Miami", Place.Kind.TOWN, new Spot(25.8, -80.3)),
                new Place("Tampa", Place.Kind.TOWN, new Spot(27.98, -82.4)),
                new Place("Montgomery", Place.Kind.TOWN, new Spot(32.3, -86.3)),
                new Place("Jackson", Place.Kind.TOWN, new Spot(32.3, -90.18)),
                new Place("Mobile", Place.Kind.TOWN, new Spot(30.7, -88.1)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Memphis", Place.Kind.TOWN, new Spot(35.12, -89.95)),
                new Place("Greenville", Place.Kind.TOWN, new Spot(33.41, -91.06)),
                new Place("Thibodaux", Place.Kind.TOWN, new Spot(29.8, -90.82)),
                new Place("Baton Rouge rim", Place.Kind.TOWN, new Spot(30.4, -91.4)),
                new Place("Houston", Place.Kind.TOWN, new Spot(29.76, -95.37)),
                new Place("Shreveport", Place.Kind.TOWN, new Spot(32.5, -93.75)),
                new Place("Corpus Christi", Place.Kind.TOWN, new Spot(27.78, -97.5)),
                new Place("San Antonio rim", Place.Kind.TOWN, new Spot(29.3, -98.3)));
    }
}
