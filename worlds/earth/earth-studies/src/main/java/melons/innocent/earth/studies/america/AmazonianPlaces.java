package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the basin of the Amazon is checked by. */
record AmazonianPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Coca", Place.Kind.TOWN, new Spot(-0.46, -76.98)),
                new Place("Mocoa rim", Place.Kind.TOWN, new Spot(0.9, -76.1)),
                new Place("Mitu", Place.Kind.TOWN, new Spot(1.25, -70.23)),
                new Place("Tefe rim", Place.Kind.TOWN, new Spot(-2.2, -66)),
                new Place("Manaus north", Place.Kind.TOWN, new Spot(-2.3, -60)),
                new Place("La Chorrera", Place.Kind.TOWN, new Spot(-0.75, -73)),
                new Place("Coari", Place.Kind.TOWN, new Spot(-3.9, -63.3)),
                new Place("Santarem", Place.Kind.TOWN, new Spot(-2.5, -54.75)),
                new Place("Labrea", Place.Kind.TOWN, new Spot(-7.1, -64.8)),
                new Place("Humaita", Place.Kind.TOWN, new Spot(-7.4, -63.1)),
                new Place("Tarauaca rim", Place.Kind.TOWN, new Spot(-6, -69)),
                new Place("Rio Branco", Place.Kind.TOWN, new Spot(-9.97, -67.8)),
                new Place("Pucallpa", Place.Kind.TOWN, new Spot(-8.38, -74.53)),
                new Place("Iquitos rim", Place.Kind.TOWN, new Spot(-5.2, -74.6)),
                new Place("Trinidad of Beni", Place.Kind.TOWN, new Spot(-14.83, -64.9)),
                new Place("Puerto Maldonado", Place.Kind.TOWN, new Spot(-12.6, -69.19)),
                new Place("Riberalta", Place.Kind.TOWN, new Spot(-11, -66.07)),
                new Place("Altamira rim", Place.Kind.TOWN, new Spot(-3, -52.6)),
                new Place("Itaituba", Place.Kind.TOWN, new Spot(-4.28, -55.98)),
                new Place("Belem", Place.Kind.TOWN, new Spot(-1.4, -48.4)),
                new Place("Soure rim", Place.Kind.TOWN, new Spot(-0.8, -48.65)));
    }
}
