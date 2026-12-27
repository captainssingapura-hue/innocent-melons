package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the plateaus, the Rocky Mountains and the Great Plains is checked by. */
record RockyAndPlainsPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Missoula", Place.Kind.TOWN, new Spot(46.87, -114)),
                new Place("Coeur d'Alene", Place.Kind.TOWN, new Spot(47.68, -116.7)),
                new Place("Salmon", Place.Kind.TOWN, new Spot(45.18, -113.9)),
                new Place("Yellowstone", Place.Kind.TOWN, new Spot(44.6, -110.5)),
                new Place("Worland", Place.Kind.TOWN, new Spot(44.02, -107.95)),
                new Place("Jackson", Place.Kind.TOWN, new Spot(43.48, -110.76)),
                new Place("Rock Springs", Place.Kind.TOWN, new Spot(41.6, -109.2)),
                new Place("Rawlins", Place.Kind.TOWN, new Spot(41.79, -107.24)),
                new Place("Leadville", Place.Kind.TOWN, new Spot(39.25, -106.29)),
                new Place("Santa Fe rim", Place.Kind.TOWN, new Spot(35.8, -105.8)),
                new Place("Gunnison", Place.Kind.TOWN, new Spot(38.55, -106.93)),
                new Place("Moab", Place.Kind.TOWN, new Spot(38.57, -109.55)),
                new Place("Grand Junction", Place.Kind.TOWN, new Spot(39.07, -108.56)),
                new Place("Vernal", Place.Kind.TOWN, new Spot(40.4, -109.53)),
                new Place("Flagstaff", Place.Kind.TOWN, new Spot(35.2, -111.65)),
                new Place("Gallup", Place.Kind.TOWN, new Spot(35.53, -108.74)),
                new Place("Kanab rim", Place.Kind.TOWN, new Spot(36.9, -112.5)),
                new Place("Havre", Place.Kind.TOWN, new Spot(48.55, -109.68)),
                new Place("Williston", Place.Kind.TOWN, new Spot(48.15, -103.62)),
                new Place("Stanley", Place.Kind.TOWN, new Spot(48.32, -102.39)),
                new Place("Billings", Place.Kind.TOWN, new Spot(45.78, -108.5)),
                new Place("Rapid City rim", Place.Kind.TOWN, new Spot(44.05, -102.9)),
                new Place("Miles City", Place.Kind.TOWN, new Spot(46.41, -105.84)),
                new Place("Custer", Place.Kind.TOWN, new Spot(43.77, -103.6)),
                new Place("North Platte", Place.Kind.TOWN, new Spot(41.13, -100.77)),
                new Place("Goodland", Place.Kind.TOWN, new Spot(39.35, -101.71)),
                new Place("Amarillo", Place.Kind.TOWN, new Spot(35.2, -101.83)),
                new Place("Lubbock", Place.Kind.TOWN, new Spot(33.58, -101.86)),
                new Place("Denver", Place.Kind.TOWN, new Spot(39.74, -104.98)),
                new Place("Pueblo", Place.Kind.TOWN, new Spot(38.25, -104.6)),
                new Place("Roswell", Place.Kind.TOWN, new Spot(33.39, -104.52)),
                new Place("Hays", Place.Kind.TOWN, new Spot(38.88, -99.33)),
                new Place("Dodge City rim", Place.Kind.TOWN, new Spot(37.6, -99.6)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Woodward rim", Place.Kind.TOWN, new Spot(36.3, -99.7)),
                new Place("Sonora", Place.Kind.TOWN, new Spot(30.57, -100.64)),
                new Place("Kerrville", Place.Kind.TOWN, new Spot(30.05, -99.14)),
                new Place("Canyonlands", Place.Kind.OTHER_PILLARS, new Spot(38.2, -109.9)),
                new Place("Bryce Canyon", Place.Kind.OTHER_PILLARS, new Spot(37.6, -112.17)),
                new Place("Monument Valley", Place.Kind.OTHER_PILLARS, new Spot(36.98, -110.1)),
                new Place("Needles of the Black Hills", Place.Kind.OTHER_PILLARS, new Spot(43.85, -103.55)));
    }
}
