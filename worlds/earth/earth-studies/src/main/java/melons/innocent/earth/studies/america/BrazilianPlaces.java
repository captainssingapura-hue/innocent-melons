package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the Brazilian Highlands and the lands round them is checked by. */
record BrazilianPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Porto Velho rim", Place.Kind.TOWN, new Spot(-9.6, -62.3)),
                new Place("Alta Floresta", Place.Kind.TOWN, new Spot(-9.87, -56.09)),
                new Place("Maraba rim", Place.Kind.TOWN, new Spot(-6.1, -50.4)),
                new Place("Tangara rim", Place.Kind.TOWN, new Spot(-13.9, -57.6)),
                new Place("Sorriso", Place.Kind.TOWN, new Spot(-12.9, -55.75)),
                new Place("Corumba rim", Place.Kind.TOWN, new Spot(-18.9, -57)),
                new Place("Pocone", Place.Kind.TOWN, new Spot(-16.26, -56.62)),
                new Place("Campo Grande", Place.Kind.TOWN, new Spot(-20.47, -54.62)),
                new Place("Londrina", Place.Kind.TOWN, new Spot(-23.3, -51.16)),
                new Place("Passo Fundo", Place.Kind.TOWN, new Spot(-28.26, -52.41)),
                new Place("Foz do Iguacu", Place.Kind.TOWN, new Spot(-25.5, -54.55)),
                new Place("Campinas rim", Place.Kind.TOWN, new Spot(-22.6, -47.7)),
                new Place("Ponta Grossa rim", Place.Kind.TOWN, new Spot(-25, -49.95)),
                new Place("Palmas rim", Place.Kind.TOWN, new Spot(-10.2, -48.7)),
                new Place("Gurupi", Place.Kind.TOWN, new Spot(-11.73, -49.07)),
                new Place("Goiania", Place.Kind.TOWN, new Spot(-16.68, -49.25)),
                new Place("Brasilia", Place.Kind.TOWN, new Spot(-15.8, -47.9)),
                new Place("Balsas", Place.Kind.TOWN, new Spot(-7.53, -46.04)),
                new Place("Floriano", Place.Kind.TOWN, new Spot(-6.77, -43.02)),
                new Place("Barreirinhas", Place.Kind.TOWN, new Spot(-2.75, -42.83)),
                new Place("Sao Luis rim", Place.Kind.TOWN, new Spot(-2.75, -44.3)),
                new Place("Barreiras", Place.Kind.TOWN, new Spot(-12.15, -45)),
                new Place("Montes Claros rim", Place.Kind.TOWN, new Spot(-16.7, -44.6)),
                new Place("Januaria", Place.Kind.TOWN, new Spot(-15.49, -44.36)),
                new Place("Diamantina", Place.Kind.TOWN, new Spot(-18.24, -43.6)),
                new Place("Lencois", Place.Kind.TOWN, new Spot(-12.56, -41.5)),
                new Place("Quixada", Place.Kind.TOWN, new Spot(-4.97, -39.02)),
                new Place("Patos", Place.Kind.TOWN, new Spot(-7.02, -37.28)),
                new Place("Campina Grande", Place.Kind.TOWN, new Spot(-7.23, -35.88)),
                new Place("Recife", Place.Kind.TOWN, new Spot(-8.05, -34.95)),
                new Place("Salvador rim", Place.Kind.TOWN, new Spot(-12.75, -38.4)),
                new Place("Linhares", Place.Kind.TOWN, new Spot(-19.39, -40.07)),
                new Place("Natal", Place.Kind.TOWN, new Spot(-5.8, -35.25)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Belo Horizonte rim", Place.Kind.TOWN, new Spot(-20.6, -43.9)),
                new Place("Juiz de Fora", Place.Kind.TOWN, new Spot(-21.76, -43.35)),
                new Place("Vitoria da Conquista rim", Place.Kind.TOWN, new Spot(-15.2, -40.7)),
                new Place("Sao Paulo", Place.Kind.TOWN, new Spot(-23.55, -46.63)),
                new Place("Montevideo", Place.Kind.TOWN, new Spot(-34.8, -56.2)),
                new Place("Bage", Place.Kind.TOWN, new Spot(-31.33, -54.1)),
                new Place("Paysandu", Place.Kind.TOWN, new Spot(-32.32, -58)),
                new Place("Viamao", Place.Kind.TOWN, new Spot(-30.1, -50.9)),
                new Place("Rio Grande", Place.Kind.TOWN, new Spot(-32.05, -52.15)),
                new Place("Asuncion rim", Place.Kind.TOWN, new Spot(-25.4, -57.2)),
                new Place("Mercedes of Corrientes", Place.Kind.TOWN, new Spot(-29.18, -58)),
                new Place("Guimaraes tableland", Place.Kind.OTHER_PILLARS, new Spot(-15.4, -55.85)),
                new Place("Vila Velha", Place.Kind.OTHER_PILLARS, new Spot(-25.25, -50)),
                new Place("Seven Cities", Place.Kind.OTHER_PILLARS, new Spot(-4.1, -41.7)),
                new Place("Caves of Peruacu", Place.Kind.OTHER_LIMESTONE, new Spot(-15.1, -44.25)),
                new Place("Rocks of Quixada", Place.Kind.OTHER_PILLARS, new Spot(-4.99, -39)));
    }
}
