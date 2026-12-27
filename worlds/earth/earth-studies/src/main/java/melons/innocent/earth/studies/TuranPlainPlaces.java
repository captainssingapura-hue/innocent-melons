package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/** The places the plains of Central Asia is checked by. */
record TuranPlainPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Petropavl", Place.Kind.TOWN, new Spot(54.87, 69.15)),
                new Place("Kostanay", Place.Kind.TOWN, new Spot(53.21, 63.62)),
                new Place("Pavlodar", Place.Kind.TOWN, new Spot(52.29, 76.95)),
                new Place("Semey", Place.Kind.TOWN, new Spot(50.43, 80.25)),
                new Place("Rudny", Place.Kind.TOWN, new Spot(52.96, 63.12)),
                new Place("Arkalyk", Place.Kind.TOWN, new Spot(50.25, 66.9)),
                new Place("Torgay", Place.Kind.TOWN, new Spot(49.63, 63.5)),
                new Place("Amankaragay", Place.Kind.TOWN, new Spot(52.4, 64.1)),
                new Place("Astana", Place.Kind.TOWN, new Spot(51.17, 71.45)),
                new Place("Karaganda", Place.Kind.TOWN, new Spot(49.8, 73.1)),
                new Place("Kokshetau", Place.Kind.TOWN, new Spot(53.28, 69.4)),
                new Place("Zhezkazgan", Place.Kind.TOWN, new Spot(47.78, 67.71)),
                new Place("Karkaraly", Place.Kind.TOWN, new Spot(49.41, 75.47)),
                new Place("Ayagoz", Place.Kind.TOWN, new Spot(47.96, 80.43)),
                new Place("Aktobe", Place.Kind.TOWN, new Spot(50.28, 57.17)),
                new Place("Khromtau", Place.Kind.TOWN, new Spot(50.25, 58.44)),
                new Place("Emba", Place.Kind.TOWN, new Spot(48.83, 58.15)),
                new Place("Atyrau", Place.Kind.TOWN, new Spot(47.1, 51.92)),
                new Place("Oral", Place.Kind.TOWN, new Spot(51.22, 51.37)),
                new Place("Kulsary", Place.Kind.TOWN, new Spot(46.95, 54.02)),
                new Place("Aktau", Place.Kind.TOWN, new Spot(43.66, 51.18)),
                new Place("Zhanaozen", Place.Kind.TOWN, new Spot(43.34, 52.86)),
                new Place("Fort Shevchenko", Place.Kind.TOWN, new Spot(44.51, 50.27)),
                new Place("Beyneu", Place.Kind.TOWN, new Spot(45.32, 55.2)),
                new Place("Jaslyk", Place.Kind.TOWN, new Spot(43.95, 57.5)),
                new Place("Aralsk", Place.Kind.TOWN, new Spot(46.8, 61.67)),
                new Place("Shalkar", Place.Kind.TOWN, new Spot(47.83, 59.6)),
                new Place("Kyzylorda", Place.Kind.TOWN, new Spot(44.85, 65.5)),
                new Place("Kazaly", Place.Kind.TOWN, new Spot(45.77, 62.12)),
                new Place("Baikonur", Place.Kind.TOWN, new Spot(45.62, 63.31)),
                new Place("Turkistan", Place.Kind.TOWN, new Spot(43.3, 68.25)),
                new Place("Kyzemshek", Place.Kind.TOWN, new Spot(44.6, 68)),
                new Place("Moyynkum village", Place.Kind.TOWN, new Spot(44.28, 72.93)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Taraz", Place.Kind.TOWN, new Spot(42.9, 71.37)),
                new Place("Bishkek", Place.Kind.TOWN, new Spot(42.87, 74.59)),
                new Place("Shu", Place.Kind.TOWN, new Spot(43.6, 73.76)),
                new Place("Almaty", Place.Kind.TOWN, new Spot(43.24, 76.9)),
                new Place("Usharal", Place.Kind.TOWN, new Spot(46.17, 80.94)),
                new Place("Kapchagay", Place.Kind.TOWN, new Spot(43.87, 77.07)),
                new Place("Zharkent", Place.Kind.TOWN, new Spot(44.17, 80)),
                new Place("Uchkuduk", Place.Kind.TOWN, new Spot(42.16, 63.55)),
                new Place("Zarafshan", Place.Kind.TOWN, new Spot(41.57, 64.2)),
                new Place("Nukus", Place.Kind.TOWN, new Spot(42.46, 59.6)),
                new Place("Urgench", Place.Kind.TOWN, new Spot(41.55, 60.63)),
                new Place("Moynaq", Place.Kind.TOWN, new Spot(43.77, 59.03)),
                new Place("Turkmenbashi", Place.Kind.TOWN, new Spot(40.02, 52.97)),
                new Place("Balkanabat", Place.Kind.TOWN, new Spot(39.51, 54.37)),
                new Place("Darvaza", Place.Kind.TOWN, new Spot(40.18, 58.41)),
                new Place("Ashgabat", Place.Kind.TOWN, new Spot(37.95, 58.38)),
                new Place("Mary", Place.Kind.TOWN, new Spot(37.6, 61.83)),
                new Place("Tejen", Place.Kind.TOWN, new Spot(37.38, 60.5)),
                new Place("Serhetabat", Place.Kind.TOWN, new Spot(35.28, 62.35)),
                new Place("Tashkent", Place.Kind.TOWN, new Spot(41.31, 69.25)),
                new Place("Samarkand", Place.Kind.TOWN, new Spot(39.65, 66.97)),
                new Place("Bukhara", Place.Kind.TOWN, new Spot(39.77, 64.42)),
                new Place("Karshi", Place.Kind.TOWN, new Spot(38.86, 65.79)),
                new Place("Jizzakh", Place.Kind.TOWN, new Spot(40.12, 67.84)),
                new Place("Shymkent", Place.Kind.TOWN, new Spot(42.32, 69.6)),
                new Place("Boszhira, cliffs and towers of chalk", Place.Kind.OTHER_LIMESTONE, new Spot(43.42, 54.07)));
    }
}
