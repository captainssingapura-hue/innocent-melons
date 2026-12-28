package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the interior plains of Canada is checked by. */
record CanadianPlainsPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Norman Wells", Place.Kind.TOWN, new Spot(65.28, -126.8)),
                new Place("Inuvik", Place.Kind.TOWN, new Spot(68.36, -133.72)),
                new Place("Fort Simpson", Place.Kind.TOWN, new Spot(61.86, -121.3)),
                new Place("Fort McMurray", Place.Kind.TOWN, new Spot(56.73, -111.38)),
                new Place("Peace River", Place.Kind.TOWN, new Spot(56.23, -117.29)),
                new Place("Fort Nelson", Place.Kind.TOWN, new Spot(58.81, -122.7)),
                new Place("Calgary", Place.Kind.TOWN, new Spot(51.05, -114.05)),
                new Place("Edmonton", Place.Kind.TOWN, new Spot(53.55, -113.5)),
                new Place("Medicine Hat", Place.Kind.TOWN, new Spot(50.04, -110.68)),
                new Place("Regina", Place.Kind.TOWN, new Spot(50.45, -104.62)),
                new Place("Prince Albert", Place.Kind.TOWN, new Spot(53.2, -105.75)),
                new Place("Brandon", Place.Kind.TOWN, new Spot(49.85, -99.95)),
                new Place("Winnipeg", Place.Kind.TOWN, new Spot(49.9, -97.14)),
                new Place("Dauphin rim", Place.Kind.TOWN, new Spot(51.3, -99.3)),
                new Place("Badlands of Drumheller", Place.Kind.OTHER_PILLARS, new Spot(51.4, -112.5)));
    }
}
