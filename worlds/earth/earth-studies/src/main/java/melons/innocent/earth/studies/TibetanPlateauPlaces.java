package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/** The places the Tibetan plateau is checked by. */
record TibetanPlateauPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Qilian town", Place.Kind.TOWN, new Spot(38.18, 100.25)),
                new Place("Menyuan", Place.Kind.TOWN, new Spot(37.38, 101.62)),
                new Place("Tianjun", Place.Kind.TOWN, new Spot(37.3, 99.02)),
                new Place("Xining", Place.Kind.TOWN, new Spot(36.62, 101.78)),
                new Place("Gonghe", Place.Kind.TOWN, new Spot(36.28, 100.62)),
                new Place("Guide", Place.Kind.TOWN, new Spot(36.04, 101.43)),
                new Place("Gangca", Place.Kind.TOWN, new Spot(37.33, 100.14)),
                new Place("Tongren", Place.Kind.TOWN, new Spot(35.52, 102.02)),
                new Place("Golmud", Place.Kind.TOWN, new Spot(36.4, 94.9)),
                new Place("Delingha", Place.Kind.TOWN, new Spot(37.37, 97.36)),
                new Place("Dulan", Place.Kind.TOWN, new Spot(36.3, 98.1)),
                new Place("Lenghu", Place.Kind.TOWN, new Spot(38.73, 93.34)),
                new Place("Da Qaidam", Place.Kind.TOWN, new Spot(37.85, 95.36)),
                new Place("Huatugou", Place.Kind.TOWN, new Spot(38.25, 90.85)),
                new Place("Dahongliutan", Place.Kind.TOWN, new Spot(35.9, 79.2)),
                new Place("Kunlun pass", Place.Kind.TOWN, new Spot(35.66, 94.06)),
                new Place("Tashkurgan", Place.Kind.TOWN, new Spot(37.77, 75.23)),
                new Place("Gertse", Place.Kind.TOWN, new Spot(32.3, 84.06)),
                new Place("Nyima", Place.Kind.TOWN, new Spot(31.78, 87.23)),
                new Place("Shuanghu", Place.Kind.TOWN, new Spot(33.19, 88.83)),
                new Place("Bangoin", Place.Kind.TOWN, new Spot(31.39, 90.01)),
                new Place("Madoi", Place.Kind.TOWN, new Spot(34.92, 98.21)),
                new Place("Tuotuohe", Place.Kind.TOWN, new Spot(34.22, 92.44)),
                new Place("Qumarleb", Place.Kind.TOWN, new Spot(34.13, 95.8)),
                new Place("Nagqu", Place.Kind.TOWN, new Spot(31.48, 92.06)),
                new Place("Amdo", Place.Kind.TOWN, new Spot(32.26, 91.68)),
                new Place("Darlag", Place.Kind.TOWN, new Spot(33.75, 99.65)),
                new Place("Zoige", Place.Kind.TOWN, new Spot(33.58, 102.96)),
                new Place("Sog", Place.Kind.TOWN, new Spot(31.89, 93.78)),
                new Place("Gar, Shiquanhe", Place.Kind.TOWN, new Spot(32.5, 80.1)),
                new Place("Rutog", Place.Kind.TOWN, new Spot(33.38, 79.73)),
                new Place("Burang", Place.Kind.TOWN, new Spot(30.29, 81.18)),
                new Place("Lhasa", Place.Kind.TOWN, new Spot(29.65, 91.1)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Shigatse", Place.Kind.TOWN, new Spot(29.27, 88.88)),
                new Place("Gyantse", Place.Kind.TOWN, new Spot(28.92, 89.6)),
                new Place("Tsetang", Place.Kind.TOWN, new Spot(29.24, 91.77)),
                new Place("Damxung", Place.Kind.TOWN, new Spot(30.48, 91.1)),
                new Place("Saga", Place.Kind.TOWN, new Spot(29.33, 85.23)),
                new Place("Nyalam", Place.Kind.TOWN, new Spot(28.16, 85.98)),
                new Place("Yadong", Place.Kind.TOWN, new Spot(27.49, 88.91)),
                new Place("Everest base", Place.Kind.TOWN, new Spot(28.14, 86.85)),
                new Place("Medog", Place.Kind.TOWN, new Spot(29.33, 95.33)),
                new Place("Chamdo", Place.Kind.TOWN, new Spot(31.14, 97.17)),
                new Place("Nyingchi, Bayi", Place.Kind.TOWN, new Spot(29.65, 94.36)),
                new Place("Bomi", Place.Kind.TOWN, new Spot(29.86, 95.77)),
                new Place("Zayul", Place.Kind.TOWN, new Spot(28.66, 97.47)),
                new Place("Litang", Place.Kind.TOWN, new Spot(30, 100.27)),
                new Place("Zanda, clay cliffs", Place.Kind.OTHER_PILLARS, new Spot(31.48, 79.8)));
    }
}
