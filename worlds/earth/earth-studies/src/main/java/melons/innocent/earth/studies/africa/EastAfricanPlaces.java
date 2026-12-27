package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places East Africa is checked by. */
record EastAfricanPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Goma", Place.Kind.TOWN, new Spot(-1.67, 29.22)),
                new Place("Bukavu", Place.Kind.TOWN, new Spot(-2.51, 28.84)),
                new Place("Kigoma rim", Place.Kind.TOWN, new Spot(-4.95, 29.9)),
                new Place("Fort Portal", Place.Kind.TOWN, new Spot(0.66, 30.27)),
                new Place("Kampala", Place.Kind.TOWN, new Spot(0.32, 32.58)),
                new Place("Gulu", Place.Kind.TOWN, new Spot(2.77, 32.3)),
                new Place("Mwanza", Place.Kind.TOWN, new Spot(-2.52, 32.93)),
                new Place("Musoma", Place.Kind.TOWN, new Spot(-1.5, 33.85)),
                new Place("Nairobi", Place.Kind.TOWN, new Spot(-1.29, 36.78)),
                new Place("Nakuru", Place.Kind.TOWN, new Spot(-0.3, 36.07)),
                new Place("Arusha", Place.Kind.TOWN, new Spot(-3.37, 36.68)),
                new Place("Lodwar", Place.Kind.TOWN, new Spot(3.12, 35.6)),
                new Place("Marsabit", Place.Kind.TOWN, new Spot(2.33, 37.98)),
                new Place("Isiolo", Place.Kind.TOWN, new Spot(0.5, 37.7)),
                new Place("Garissa", Place.Kind.TOWN, new Spot(-0.45, 39.65)),
                new Place("Mombasa", Place.Kind.TOWN, new Spot(-4.05, 39.62)),
                new Place("Dar es Salaam", Place.Kind.TOWN, new Spot(-6.82, 39.2)),
                new Place("Lamu", Place.Kind.TOWN, new Spot(-2.2, 40.85)),
                new Place("Dodoma rim", Place.Kind.TOWN, new Spot(-6.35, 36.9)),
                new Place("Same", Place.Kind.TOWN, new Spot(-4.07, 37.73)),
                new Place("Morogoro", Place.Kind.TOWN, new Spot(-6.85, 37.6)),
                new Place("Voi rim", Place.Kind.TOWN, new Spot(-3.35, 38.5)),
                new Place("Tabora", Place.Kind.TOWN, new Spot(-5.03, 32.8)),
                new Place("Singida", Place.Kind.TOWN, new Spot(-4.82, 34.74)),
                new Place("Shinyanga", Place.Kind.TOWN, new Spot(-3.66, 33.42)),
                new Place("Mbeya", Place.Kind.TOWN, new Spot(-8.9, 33.45)),
                new Place("Iringa", Place.Kind.TOWN, new Spot(-7.77, 35.7)),
                new Place("Sumbawanga", Place.Kind.TOWN, new Spot(-7.97, 31.62)),
                new Place("Njombe", Place.Kind.TOWN, new Spot(-9.33, 34.77)),
                new Place("Lilongwe", Place.Kind.TOWN, new Spot(-13.98, 33.77)),
                new Place("Blantyre", Place.Kind.TOWN, new Spot(-15.79, 35)),
                new Place("Mzuzu", Place.Kind.TOWN, new Spot(-11.46, 34.02)),
                new Place("Nampula", Place.Kind.TOWN, new Spot(-15.12, 39.26)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Lichinga", Place.Kind.TOWN, new Spot(-13.3, 35.5)),
                new Place("Songea", Place.Kind.TOWN, new Spot(-10.68, 35.95)),
                new Place("Pemba", Place.Kind.TOWN, new Spot(-12.97, 40.5)),
                new Place("Quelimane", Place.Kind.TOWN, new Spot(-17.85, 36.9)),
                new Place("Mocimboa", Place.Kind.TOWN, new Spot(-11.35, 40.33)));
    }
}
