package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places Mexico is checked by. */
record MexicanPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("La Paz", Place.Kind.TOWN, new Spot(24.14, -110.31)),
                new Place("Tijuana rim", Place.Kind.TOWN, new Spot(32.3, -116.8)),
                new Place("Santa Rosalia", Place.Kind.TOWN, new Spot(27.33, -112.28)),
                new Place("Hermosillo", Place.Kind.TOWN, new Spot(29.07, -110.97)),
                new Place("Caborca", Place.Kind.TOWN, new Spot(30.72, -112.16)),
                new Place("Culiacan", Place.Kind.TOWN, new Spot(24.8, -107.45)),
                new Place("Ciudad Obregon", Place.Kind.TOWN, new Spot(27.4, -109.93)),
                new Place("Creel", Place.Kind.TOWN, new Spot(27.75, -107.64)),
                new Place("El Salto", Place.Kind.TOWN, new Spot(23.78, -105.36)),
                new Place("Chihuahua", Place.Kind.TOWN, new Spot(28.64, -106.08)),
                new Place("Villa Ahumada", Place.Kind.TOWN, new Spot(30.62, -106.51)),
                new Place("Torreon", Place.Kind.TOWN, new Spot(25.54, -103.42)),
                new Place("Saltillo", Place.Kind.TOWN, new Spot(25.42, -101)),
                new Place("Xilitla", Place.Kind.TOWN, new Spot(21.39, -99)),
                new Place("Monclova rim", Place.Kind.TOWN, new Spot(27, -101.6)),
                new Place("Reynosa", Place.Kind.TOWN, new Spot(26.05, -98.35)),
                new Place("Ciudad Victoria rim", Place.Kind.TOWN, new Spot(23.75, -98.9)),
                new Place("Tampico", Place.Kind.TOWN, new Spot(22.3, -97.95)),
                new Place("Zacatecas", Place.Kind.TOWN, new Spot(22.77, -102.58)),
                new Place("San Luis Potosi", Place.Kind.TOWN, new Spot(22.15, -100.98)),
                new Place("Aguascalientes", Place.Kind.TOWN, new Spot(21.88, -102.29)),
                new Place("Mexico City", Place.Kind.TOWN, new Spot(19.4, -99.13)),
                new Place("Guadalajara", Place.Kind.TOWN, new Spot(20.67, -103.35)),
                new Place("Puebla", Place.Kind.TOWN, new Spot(19.04, -98.2)),
                new Place("Morelia", Place.Kind.TOWN, new Spot(19.7, -101.19)),
                new Place("Chilpancingo", Place.Kind.TOWN, new Spot(17.55, -99.5)),
                new Place("Oaxaca", Place.Kind.TOWN, new Spot(17.07, -96.72)),
                new Place("Acapulco", Place.Kind.TOWN, new Spot(16.88, -99.85)),
                new Place("Villahermosa", Place.Kind.TOWN, new Spot(17.99, -92.93)),
                new Place("Coatzacoalcos", Place.Kind.TOWN, new Spot(18.1, -94.43)),
                new Place("Tuxtepec", Place.Kind.TOWN, new Spot(18.09, -96.05)),
                new Place("Merida", Place.Kind.TOWN, new Spot(20.97, -89.62)),
                new Place("Cancun", Place.Kind.TOWN, new Spot(21.1, -86.9)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Flores", Place.Kind.TOWN, new Spot(16.9, -89.88)),
                new Place("Belize City", Place.Kind.TOWN, new Spot(17.53, -88.35)),
                new Place("Creel, valley of the monks", Place.Kind.OTHER_PILLARS, new Spot(27.72, -107.55)),
                new Place("Huasteca", Place.Kind.OTHER_LIMESTONE, new Spot(21.4, -98.99)),
                new Place("Tikal hills", Place.Kind.OTHER_LIMESTONE, new Spot(17.2, -89.6)));
    }
}
