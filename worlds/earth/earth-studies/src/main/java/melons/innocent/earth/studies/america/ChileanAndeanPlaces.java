package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the southern Andes and Chile is checked by. */
record ChileanAndeanPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Uspallata", Place.Kind.TOWN, new Spot(-32.59, -69.35)),
                new Place("Barreal", Place.Kind.TOWN, new Spot(-31.64, -69.47)),
                new Place("Ovalle", Place.Kind.TOWN, new Spot(-30.6, -71.2)),
                new Place("Vallenar", Place.Kind.TOWN, new Spot(-28.57, -70.76)),
                new Place("Santiago of Chile", Place.Kind.TOWN, new Spot(-33.45, -70.65)),
                new Place("Chillan", Place.Kind.TOWN, new Spot(-36.6, -72.1)),
                new Place("Osorno", Place.Kind.TOWN, new Spot(-40.57, -73.1)),
                new Place("Cauquenes", Place.Kind.TOWN, new Spot(-35.97, -72.32)),
                new Place("Ancud rim", Place.Kind.TOWN, new Spot(-42, -73.8)),
                new Place("Canete", Place.Kind.TOWN, new Spot(-37.8, -73.4)),
                new Place("San Martin de los Andes", Place.Kind.TOWN, new Spot(-40.16, -71.35)),
                new Place("Lonquimay", Place.Kind.TOWN, new Spot(-38.45, -71.37)),
                new Place("Coyhaique", Place.Kind.TOWN, new Spot(-45.57, -72.07)),
                new Place("Ushuaia rim", Place.Kind.TOWN, new Spot(-54.75, -68.2)),
                new Place("El Chalten", Place.Kind.TOWN, new Spot(-49.33, -72.95)));
    }
}
