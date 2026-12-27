package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/** The places Korea is checked by. */
record KoreaPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Musan", Place.Kind.TOWN, new Spot(42.23, 129.2)),
                new Place("Pungsan", Place.Kind.TOWN, new Spot(40.82, 128.15)),
                new Place("Changjin", Place.Kind.TOWN, new Spot(40.39, 127.25)),
                new Place("Chasong", Place.Kind.TOWN, new Spot(41.46, 126.64)),
                new Place("Kapsan", Place.Kind.TOWN, new Spot(41.09, 128.29)),
                new Place("Samjiyon", Place.Kind.TOWN, new Spot(41.8, 128.32)),
                new Place("Paegam", Place.Kind.TOWN, new Spot(41.58, 128.8)),
                new Place("Kwanmo peak", Place.Kind.TOWN, new Spot(41.7, 129.2)),
                new Place("Hoeryong", Place.Kind.TOWN, new Spot(42.44, 129.75)),
                new Place("Chongjin", Place.Kind.TOWN, new Spot(41.8, 129.78)),
                new Place("Kilju", Place.Kind.TOWN, new Spot(40.97, 129.33)),
                new Place("Rason", Place.Kind.TOWN, new Spot(42.25, 130.3)),
                new Place("Kimchaek", Place.Kind.TOWN, new Spot(40.67, 129.2)),
                new Place("Hamhung", Place.Kind.TOWN, new Spot(39.92, 127.54)),
                new Place("Pukchong", Place.Kind.TOWN, new Spot(40.24, 128.3)),
                new Place("Tanchon", Place.Kind.TOWN, new Spot(40.46, 128.91)),
                new Place("Wonsan", Place.Kind.TOWN, new Spot(39.17, 127.43)),
                new Place("Kumya", Place.Kind.TOWN, new Spot(39.55, 127.24)),
                new Place("Kanggye", Place.Kind.TOWN, new Spot(40.97, 126.59)),
                new Place("Chosan", Place.Kind.TOWN, new Spot(40.83, 125.8)),
                new Place("Pukchin", Place.Kind.TOWN, new Spot(40.2, 125.75)),
                new Place("Tokchon", Place.Kind.TOWN, new Spot(39.75, 126.3)),
                new Place("Yangdok", Place.Kind.TOWN, new Spot(39.22, 126.65)),
                new Place("Koksan", Place.Kind.TOWN, new Spot(38.78, 126.67)),
                new Place("Singye", Place.Kind.TOWN, new Spot(38.5, 126.53)),
                new Place("Pyongyang", Place.Kind.TOWN, new Spot(39.02, 125.75)),
                new Place("Sinuiju", Place.Kind.TOWN, new Spot(40.1, 124.4)),
                new Place("Anju", Place.Kind.TOWN, new Spot(39.62, 125.66)),
                new Place("Haeju", Place.Kind.TOWN, new Spot(38.04, 125.71)),
                new Place("Sariwon", Place.Kind.TOWN, new Spot(38.51, 125.76)),
                new Place("Kaesong", Place.Kind.TOWN, new Spot(37.97, 126.55)),
                new Place("Cheorwon", Place.Kind.TOWN, new Spot(38.2, 127.22)),
                new Place("Pyonggang", Place.Kind.TOWN, new Spot(38.41, 127.28)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Yeoncheon", Place.Kind.TOWN, new Spot(38.1, 127.07)),
                new Place("Chuncheon", Place.Kind.TOWN, new Spot(37.88, 127.73)),
                new Place("Gangneung", Place.Kind.TOWN, new Spot(37.75, 128.9)),
                new Place("Pyeongchang", Place.Kind.TOWN, new Spot(37.37, 128.39)),
                new Place("Taebaek", Place.Kind.TOWN, new Spot(37.16, 128.99)),
                new Place("Wonju", Place.Kind.TOWN, new Spot(37.34, 127.95)),
                new Place("Uljin", Place.Kind.TOWN, new Spot(36.99, 129.4)),
                new Place("Sokcho", Place.Kind.TOWN, new Spot(38.2, 128.59)),
                new Place("Seoul", Place.Kind.TOWN, new Spot(37.55, 126.99)),
                new Place("Incheon", Place.Kind.TOWN, new Spot(37.46, 126.71)),
                new Place("Suwon", Place.Kind.TOWN, new Spot(37.26, 127.03)),
                new Place("Icheon", Place.Kind.TOWN, new Spot(37.27, 127.44)),
                new Place("Pyeongtaek", Place.Kind.TOWN, new Spot(36.99, 127.11)),
                new Place("Cheongju", Place.Kind.TOWN, new Spot(36.64, 127.49)),
                new Place("Daejeon", Place.Kind.TOWN, new Spot(36.35, 127.38)),
                new Place("Hongseong", Place.Kind.TOWN, new Spot(36.6, 126.66)),
                new Place("Buyeo", Place.Kind.TOWN, new Spot(36.28, 126.91)),
                new Place("Chungju", Place.Kind.TOWN, new Spot(36.97, 127.93)),
                new Place("Jeonju", Place.Kind.TOWN, new Spot(35.82, 127.15)),
                new Place("Gimje", Place.Kind.TOWN, new Spot(35.8, 126.88)),
                new Place("Gwangju", Place.Kind.TOWN, new Spot(35.16, 126.85)),
                new Place("Naju", Place.Kind.TOWN, new Spot(35.02, 126.72)),
                new Place("Jinan", Place.Kind.TOWN, new Spot(35.79, 127.42)),
                new Place("Muju", Place.Kind.TOWN, new Spot(36.01, 127.66)),
                new Place("Namwon", Place.Kind.TOWN, new Spot(35.41, 127.39)),
                new Place("Unbong", Place.Kind.TOWN, new Spot(35.44, 127.53)),
                new Place("Danyang", Place.Kind.TOWN, new Spot(36.98, 128.37)),
                new Place("Daegu", Place.Kind.TOWN, new Spot(35.87, 128.6)),
                new Place("Andong", Place.Kind.TOWN, new Spot(36.57, 128.73)),
                new Place("Sangju", Place.Kind.TOWN, new Spot(36.41, 128.16)),
                new Place("Pohang", Place.Kind.TOWN, new Spot(36.03, 129.36)),
                new Place("Jinju", Place.Kind.TOWN, new Spot(35.18, 128.1)),
                new Place("Miryang", Place.Kind.TOWN, new Spot(35.5, 128.75)));
    }

    private List<Place> third() {
        return List.of(
                new Place("Ulsan", Place.Kind.TOWN, new Spot(35.55, 129.31)),
                new Place("Yeosu", Place.Kind.TOWN, new Spot(34.76, 127.66)),
                new Place("Mokpo", Place.Kind.TOWN, new Spot(34.81, 126.39)),
                new Place("Tongyeong", Place.Kind.TOWN, new Spot(34.85, 128.43)),
                new Place("Busan", Place.Kind.TOWN, new Spot(35.1, 129.03)),
                new Place("Haenam", Place.Kind.TOWN, new Spot(34.57, 126.6)),
                new Place("Jeju city", Place.Kind.TOWN, new Spot(33.5, 126.53)),
                new Place("Seogwipo", Place.Kind.TOWN, new Spot(33.26, 126.55)),
                new Place("Hantan canyon, basalt columns", Place.Kind.OTHER_PILLARS, new Spot(38.1, 127.13)),
                new Place("Maisan, two pillars of conglomerate", Place.Kind.OTHER_PILLARS, new Spot(35.76, 127.41)),
                new Place("Danyang, limestone", Place.Kind.OTHER_LIMESTONE, new Spot(36.99, 128.35)));
    }
}
