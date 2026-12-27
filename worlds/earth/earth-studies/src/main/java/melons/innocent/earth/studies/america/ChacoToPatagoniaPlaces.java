package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the plains east of the Andes is checked by. */
record ChacoToPatagoniaPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Santiago del Estero", Place.Kind.TOWN, new Spot(-27.79, -64.26)),
                new Place("Mariscal Estigarribia", Place.Kind.TOWN, new Spot(-22.03, -60.61)),
                new Place("Roque Saenz Pena rim", Place.Kind.TOWN, new Spot(-26.5, -61)),
                new Place("Formosa rim", Place.Kind.TOWN, new Spot(-26, -58.6)),
                new Place("Reconquista rim", Place.Kind.TOWN, new Spot(-29.1, -60)),
                new Place("La Rioja", Place.Kind.TOWN, new Spot(-29.41, -66.86)),
                new Place("San Luis", Place.Kind.TOWN, new Spot(-33.2, -66.2)),
                new Place("Catamarca", Place.Kind.TOWN, new Spot(-28.47, -65.78)),
                new Place("Buenos Aires", Place.Kind.TOWN, new Spot(-34.65, -58.6)),
                new Place("Rosario rim", Place.Kind.TOWN, new Spot(-33.2, -61)),
                new Place("Santa Rosa rim", Place.Kind.TOWN, new Spot(-36.5, -64)),
                new Place("Cordoba rim", Place.Kind.TOWN, new Spot(-31.5, -63.5)),
                new Place("Tandil", Place.Kind.TOWN, new Spot(-37.32, -59.13)),
                new Place("Sierra de la Ventana", Place.Kind.TOWN, new Spot(-38.14, -61.8)),
                new Place("San Rafael", Place.Kind.TOWN, new Spot(-34.6, -68.33)),
                new Place("Victorica", Place.Kind.TOWN, new Spot(-36.22, -65.43)),
                new Place("Neuquen", Place.Kind.TOWN, new Spot(-38.95, -68.06)),
                new Place("Choele Choel", Place.Kind.TOWN, new Spot(-39.29, -65.66)),
                new Place("Maquinchao", Place.Kind.TOWN, new Spot(-41.25, -68.7)),
                new Place("Los Menucos", Place.Kind.TOWN, new Spot(-40.84, -68.09)),
                new Place("Trelew", Place.Kind.TOWN, new Spot(-43.25, -65.31)),
                new Place("Sarmiento", Place.Kind.TOWN, new Spot(-45.59, -69.07)),
                new Place("Puerto Piramides", Place.Kind.TOWN, new Spot(-42.55, -64.2)),
                new Place("Gobernador Gregores rim", Place.Kind.TOWN, new Spot(-48.4, -69.4)),
                new Place("Tres Cerros", Place.Kind.TOWN, new Spot(-48.1, -67.65)),
                new Place("Rio Gallegos rim", Place.Kind.TOWN, new Spot(-51.65, -69.5)),
                new Place("Rio Grande of Tierra del Fuego", Place.Kind.TOWN, new Spot(-53.79, -67.8)),
                new Place("El Calafate rim", Place.Kind.TOWN, new Spot(-50.3, -72)),
                new Place("Darwin", Place.Kind.TOWN, new Spot(-51.8, -59)),
                new Place("Talampaya", Place.Kind.OTHER_PILLARS, new Spot(-29.85, -67.8)));
    }
}
