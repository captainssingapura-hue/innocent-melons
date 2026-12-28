package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places Madagascar and the islands round it is checked by. */
record MadagascanPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Antananarivo", Place.Kind.TOWN, new Spot(-18.91, 47.53)),
                new Place("Antsirabe", Place.Kind.TOWN, new Spot(-19.87, 47.03)),
                new Place("Fianarantsoa", Place.Kind.TOWN, new Spot(-21.45, 47.09)),
                new Place("Toamasina", Place.Kind.TOWN, new Spot(-18.14, 49.38)),
                new Place("Mananjary", Place.Kind.TOWN, new Spot(-21.22, 48.33)),
                new Place("Taolagnaro", Place.Kind.TOWN, new Spot(-25.02, 46.98)),
                new Place("Antsiranana", Place.Kind.TOWN, new Spot(-12.3, 49.29)),
                new Place("Ambanja rim", Place.Kind.TOWN, new Spot(-13.75, 48.55)),
                new Place("Mahajanga", Place.Kind.TOWN, new Spot(-15.72, 46.35)),
                new Place("Morondava", Place.Kind.TOWN, new Spot(-20.28, 44.32)),
                new Place("Toliara", Place.Kind.TOWN, new Spot(-23.35, 43.72)),
                new Place("Ambovombe", Place.Kind.TOWN, new Spot(-25.17, 46.09)),
                new Place("Ampanihy", Place.Kind.TOWN, new Spot(-24.69, 44.75)),
                new Place("Hahaya", Place.Kind.TOWN, new Spot(-11.55, 43.3)),
                new Place("Cilaos", Place.Kind.TOWN, new Spot(-21.13, 55.47)),
                new Place("Curepipe", Place.Kind.TOWN, new Spot(-20.32, 57.52)),
                new Place("Victoria", Place.Kind.TOWN, new Spot(-4.65, 55.45)),
                new Place("Ankarana", Place.Kind.LIMESTONE_TOWERS, new Spot(-12.95, 49.1)),
                new Place("Tsingy of Bemaraha", Place.Kind.LIMESTONE_TOWERS, new Spot(-18.75, 44.75)),
                new Place("Isalo", Place.Kind.OTHER_PILLARS, new Spot(-22.55, 45.35)));
    }
}
