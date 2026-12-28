package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the western Sahara and the Canary Islands is checked by. */
record WesternSaharanPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Ghardaia", Place.Kind.TOWN, new Spot(32.49, 3.67)),
                new Place("Beni Abbes", Place.Kind.TOWN, new Spot(30.3, -1.9)),
                new Place("El Golea", Place.Kind.TOWN, new Spot(30.6, 2.88)),
                new Place("Ouargla", Place.Kind.TOWN, new Spot(31.95, 5.33)),
                new Place("Touggourt", Place.Kind.TOWN, new Spot(33.1, 6.07)),
                new Place("Tozeur", Place.Kind.TOWN, new Spot(33.92, 8.13)),
                new Place("In Salah", Place.Kind.TOWN, new Spot(27.2, 2.48)),
                new Place("Tindouf", Place.Kind.TOWN, new Spot(27.67, -8.15)),
                new Place("Tabelbala", Place.Kind.TOWN, new Spot(29.4, -3.25)),
                new Place("Bir Moghrein", Place.Kind.TOWN, new Spot(25.23, -11.58)),
                new Place("Smara rim", Place.Kind.TOWN, new Spot(26.4, -11.2)),
                new Place("Aousserd", Place.Kind.TOWN, new Spot(22.55, -14.33)),
                new Place("Atar", Place.Kind.TOWN, new Spot(20.52, -13.05)),
                new Place("Tidjikja", Place.Kind.TOWN, new Spot(18.55, -11.43)),
                new Place("Nouakchott", Place.Kind.TOWN, new Spot(18.09, -15.95)),
                new Place("Taoudenni", Place.Kind.TOWN, new Spot(22.68, -3.98)),
                new Place("Araouane", Place.Kind.TOWN, new Spot(18.9, -3.53)),
                new Place("Bidon Cinq", Place.Kind.TOWN, new Spot(22.3, 1.1)),
                new Place("Reggane", Place.Kind.TOWN, new Spot(26.72, 0.17)),
                new Place("Illizi", Place.Kind.TOWN, new Spot(26.5, 8.48)),
                new Place("Djanet", Place.Kind.TOWN, new Spot(24.7, 9.5)),
                new Place("Tamanrasset", Place.Kind.TOWN, new Spot(22.79, 5.53)),
                new Place("Kidal", Place.Kind.TOWN, new Spot(18.44, 1.41)),
                new Place("Tahoua rim", Place.Kind.TOWN, new Spot(17.3, 5.5)),
                new Place("Iferouane", Place.Kind.TOWN, new Spot(19.07, 8.42)),
                new Place("Bilma", Place.Kind.TOWN, new Spot(18.68, 12.92)),
                new Place("Djado", Place.Kind.TOWN, new Spot(21.01, 12.31)),
                new Place("La Laguna", Place.Kind.TOWN, new Spot(28.48, -16.32)),
                new Place("Arucas", Place.Kind.TOWN, new Spot(28.1, -15.5)),
                new Place("Tassili n'Ajjer", Place.Kind.OTHER_PILLARS, new Spot(25.7, 8.2)),
                new Place("Assekrem", Place.Kind.OTHER_PILLARS, new Spot(23.27, 5.63)));
    }
}
