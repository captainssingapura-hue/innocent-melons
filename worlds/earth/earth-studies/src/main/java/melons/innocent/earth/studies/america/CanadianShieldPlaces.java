package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the Canadian Shield and the lands round it is checked by. */
record CanadianShieldPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Yellowknife", Place.Kind.TOWN, new Spot(62.45, -114.3)),
                new Place("Coppermine", Place.Kind.TOWN, new Spot(67.8, -115.3)),
                new Place("Baker Lake", Place.Kind.TOWN, new Spot(64.3, -96)),
                new Place("Arviat", Place.Kind.TOWN, new Spot(61.11, -94.2)),
                new Place("Kugaaruk", Place.Kind.TOWN, new Spot(68.5, -89.7)),
                new Place("Naujaat rim", Place.Kind.TOWN, new Spot(66.6, -86.4)),
                new Place("Thompson", Place.Kind.TOWN, new Spot(55.74, -97.86)),
                new Place("Stanley Mission", Place.Kind.TOWN, new Spot(55.45, -104.5)),
                new Place("Flin Flon", Place.Kind.TOWN, new Spot(54.9, -101.7)),
                new Place("Moosonee", Place.Kind.TOWN, new Spot(51.27, -80.65)),
                new Place("Churchill", Place.Kind.TOWN, new Spot(58.74, -94.1)),
                new Place("Peawanuck", Place.Kind.TOWN, new Spot(55, -85.4)),
                new Place("Sioux Lookout", Place.Kind.TOWN, new Spot(50.1, -91.92)),
                new Place("Timmins", Place.Kind.TOWN, new Spot(48.48, -81.33)),
                new Place("Thunder Bay", Place.Kind.TOWN, new Spot(48.4, -89.3)),
                new Place("Kenora", Place.Kind.TOWN, new Spot(49.78, -94.4)),
                new Place("Chibougamau rim", Place.Kind.TOWN, new Spot(49.3, -74.2)),
                new Place("Mont-Tremblant", Place.Kind.TOWN, new Spot(46.21, -74.58)),
                new Place("Sept-Iles", Place.Kind.TOWN, new Spot(50.25, -66.3)),
                new Place("Huntsville", Place.Kind.TOWN, new Spot(45.33, -79.2)),
                new Place("Schefferville", Place.Kind.TOWN, new Spot(54.8, -66.82)),
                new Place("Goose Bay", Place.Kind.TOWN, new Spot(53.31, -60.4)),
                new Place("Chisasibi", Place.Kind.TOWN, new Spot(53.78, -78.8)),
                new Place("Puvirnituq", Place.Kind.TOWN, new Spot(60.04, -77.2)),
                new Place("Salluit", Place.Kind.TOWN, new Spot(62.18, -75.6)),
                new Place("Nain", Place.Kind.TOWN, new Spot(56.54, -61.7)),
                new Place("Hopedale", Place.Kind.TOWN, new Spot(55.46, -60.3)),
                new Place("Montreal", Place.Kind.TOWN, new Spot(45.5, -73.65)),
                new Place("Toronto", Place.Kind.TOWN, new Spot(43.7, -79.45)),
                new Place("London of Ontario", Place.Kind.TOWN, new Spot(42.98, -81.25)),
                new Place("Ottawa", Place.Kind.TOWN, new Spot(45.4, -75.7)),
                new Place("Fredericton", Place.Kind.TOWN, new Spot(45.96, -66.64)),
                new Place("Sherbrooke", Place.Kind.TOWN, new Spot(45.4, -71.89)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Gaspe", Place.Kind.TOWN, new Spot(48.83, -64.5)),
                new Place("Halifax", Place.Kind.TOWN, new Spot(44.67, -63.6)),
                new Place("Charlottetown", Place.Kind.TOWN, new Spot(46.26, -63.15)),
                new Place("Ingonish", Place.Kind.TOWN, new Spot(46.68, -60.45)),
                new Place("Gander", Place.Kind.TOWN, new Spot(48.95, -54.6)),
                new Place("Corner Brook", Place.Kind.TOWN, new Spot(48.94, -57.9)),
                new Place("Perce rock", Place.Kind.OTHER_LIMESTONE, new Spot(48.52, -64.2)));
    }
}
