package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/** The places the Sunda islands and the Moluccas is checked by. */
record SundaIslandsPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second(), third(), fourth()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Takengon", Place.Kind.TOWN, new Spot(4.63, 96.85)),
                new Place("Padang", Place.Kind.TOWN, new Spot(-0.95, 100.4)),
                new Place("Bukittinggi", Place.Kind.TOWN, new Spot(-0.31, 100.37)),
                new Place("Bengkulu", Place.Kind.TOWN, new Spot(-3.8, 102.27)),
                new Place("Kerinci", Place.Kind.TOWN, new Spot(-1.7, 101.26)),
                new Place("Liwa", Place.Kind.TOWN, new Spot(-5.03, 104.07)),
                new Place("Balige", Place.Kind.TOWN, new Spot(2.33, 99.06)),
                new Place("Sidikalang", Place.Kind.TOWN, new Spot(2.74, 98.31)),
                new Place("Medan", Place.Kind.TOWN, new Spot(3.59, 98.67)),
                new Place("Pekanbaru", Place.Kind.TOWN, new Spot(0.51, 101.45)),
                new Place("Muara Bungo", Place.Kind.TOWN, new Spot(-1.48, 102.12)),
                new Place("Prabumulih", Place.Kind.TOWN, new Spot(-3.43, 104.24)),
                new Place("Jambi", Place.Kind.TOWN, new Spot(-1.61, 103.61)),
                new Place("Kotabumi", Place.Kind.TOWN, new Spot(-4.83, 104.88)),
                new Place("Tembilahan", Place.Kind.TOWN, new Spot(-0.32, 103.16)),
                new Place("Dumai", Place.Kind.TOWN, new Spot(1.67, 101.45)),
                new Place("Menggala", Place.Kind.TOWN, new Spot(-4.5, 105.75)),
                new Place("Gunungsitoli", Place.Kind.TOWN, new Spot(1.28, 97.61)),
                new Place("Muara Siberut", Place.Kind.TOWN, new Spot(-1.6, 99.2)),
                new Place("Pangkal Pinang", Place.Kind.TOWN, new Spot(-2.13, 106.11)),
                new Place("Tanjung Pandan", Place.Kind.TOWN, new Spot(-2.74, 107.66)),
                new Place("Tanjung Pinang", Place.Kind.TOWN, new Spot(0.92, 104.45)),
                new Place("Jakarta", Place.Kind.TOWN, new Spot(-6.2, 106.83)),
                new Place("Karawang", Place.Kind.TOWN, new Spot(-6.3, 107.3)),
                new Place("Indramayu", Place.Kind.TOWN, new Spot(-6.33, 108.32)),
                new Place("Semarang", Place.Kind.TOWN, new Spot(-6.99, 110.42)),
                new Place("Tegal", Place.Kind.TOWN, new Spot(-6.87, 109.13)),
                new Place("Bandung", Place.Kind.TOWN, new Spot(-6.92, 107.61)),
                new Place("Bogor", Place.Kind.TOWN, new Spot(-6.6, 106.8)),
                new Place("Garut", Place.Kind.TOWN, new Spot(-7.22, 107.9)),
                new Place("Yogyakarta", Place.Kind.TOWN, new Spot(-7.8, 110.37)),
                new Place("Surakarta", Place.Kind.TOWN, new Spot(-7.57, 110.82)),
                new Place("Malang", Place.Kind.TOWN, new Spot(-7.98, 112.63)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Purwokerto", Place.Kind.TOWN, new Spot(-7.43, 109.24)),
                new Place("Kediri", Place.Kind.TOWN, new Spot(-7.82, 112.02)),
                new Place("Banyuwangi", Place.Kind.TOWN, new Spot(-8.21, 114.36)),
                new Place("Wonosari", Place.Kind.TOWN, new Spot(-7.97, 110.6)),
                new Place("Pacitan", Place.Kind.TOWN, new Spot(-8.2, 111.1)),
                new Place("Pelabuhan Jampang", Place.Kind.TOWN, new Spot(-7.3, 106.6)),
                new Place("Blora", Place.Kind.TOWN, new Spot(-6.97, 111.42)),
                new Place("Bojonegoro", Place.Kind.TOWN, new Spot(-7.15, 111.88)),
                new Place("Sumenep", Place.Kind.TOWN, new Spot(-7.01, 113.86)),
                new Place("Kuching", Place.Kind.TOWN, new Spot(1.55, 110.34)),
                new Place("Sibu", Place.Kind.TOWN, new Spot(2.29, 111.83)),
                new Place("Miri", Place.Kind.TOWN, new Spot(4.4, 114)),
                new Place("Bandar Seri Begawan", Place.Kind.TOWN, new Spot(4.9, 114.94)),
                new Place("Bario", Place.Kind.TOWN, new Spot(3.74, 115.45)),
                new Place("Long Nawang", Place.Kind.TOWN, new Spot(1.9, 114.9)),
                new Place("Keningau", Place.Kind.TOWN, new Spot(5.34, 116.16)),
                new Place("Kinabalu", Place.Kind.TOWN, new Spot(6.07, 116.56)),
                new Place("Sandakan", Place.Kind.TOWN, new Spot(5.84, 118.11)),
                new Place("Tawau", Place.Kind.TOWN, new Spot(4.258, 117.892)),
                new Place("Lahad Datu", Place.Kind.TOWN, new Spot(5.03, 118.33)),
                new Place("Pontianak", Place.Kind.TOWN, new Spot(-0.03, 109.34)),
                new Place("Sintang", Place.Kind.TOWN, new Spot(0.07, 111.49)),
                new Place("Ketapang", Place.Kind.TOWN, new Spot(-1.83, 109.98)),
                new Place("Putussibau", Place.Kind.TOWN, new Spot(0.86, 112.93)),
                new Place("Palangkaraya", Place.Kind.TOWN, new Spot(-2.21, 113.92)),
                new Place("Banjarmasin", Place.Kind.TOWN, new Spot(-3.32, 114.59)),
                new Place("Pangkalan Bun", Place.Kind.TOWN, new Spot(-2.68, 111.62)),
                new Place("Muara Teweh", Place.Kind.TOWN, new Spot(-0.96, 114.89)),
                new Place("Samarinda", Place.Kind.TOWN, new Spot(-0.5, 117.15)),
                new Place("Balikpapan", Place.Kind.TOWN, new Spot(-1.27, 116.83)),
                new Place("Kota Bangun", Place.Kind.TOWN, new Spot(-0.27, 116.58)),
                new Place("Tanjung Redeb", Place.Kind.TOWN, new Spot(2.15, 117.5)),
                new Place("Tarakan", Place.Kind.TOWN, new Spot(3.3, 117.63)));
    }

    private List<Place> third() {
        return List.of(
                new Place("Malinau", Place.Kind.TOWN, new Spot(3.58, 116.64)),
                new Place("Batulicin", Place.Kind.TOWN, new Spot(-3.45, 116)),
                new Place("Tanah Grogot", Place.Kind.TOWN, new Spot(-1.91, 116.19)),
                new Place("Manado", Place.Kind.TOWN, new Spot(1.47, 124.85)),
                new Place("Gorontalo", Place.Kind.TOWN, new Spot(0.55, 123.06)),
                new Place("Tolitoli", Place.Kind.TOWN, new Spot(1.05, 120.82)),
                new Place("Palu", Place.Kind.TOWN, new Spot(-0.9, 119.87)),
                new Place("Tentena", Place.Kind.TOWN, new Spot(-1.77, 120.64)),
                new Place("Mamuju", Place.Kind.TOWN, new Spot(-2.68, 118.89)),
                new Place("Rantepao", Place.Kind.TOWN, new Spot(-2.97, 119.9)),
                new Place("Luwuk", Place.Kind.TOWN, new Spot(-0.942, 122.792)),
                new Place("Kendari", Place.Kind.TOWN, new Spot(-3.97, 122.52)),
                new Place("Kolaka", Place.Kind.TOWN, new Spot(-4.058, 121.608)),
                new Place("Baubau", Place.Kind.TOWN, new Spot(-5.47, 122.61)),
                new Place("Makassar", Place.Kind.TOWN, new Spot(-5.14, 119.43)),
                new Place("Watampone", Place.Kind.TOWN, new Spot(-4.54, 120.33)),
                new Place("Parepare", Place.Kind.TOWN, new Spot(-4.01, 119.63)),
                new Place("Denpasar", Place.Kind.TOWN, new Spot(-8.65, 115.22)),
                new Place("Mataram", Place.Kind.TOWN, new Spot(-8.58, 116.12)),
                new Place("Ende", Place.Kind.TOWN, new Spot(-8.84, 121.65)),
                new Place("Ruteng", Place.Kind.TOWN, new Spot(-8.61, 120.46)),
                new Place("Waingapu", Place.Kind.TOWN, new Spot(-9.66, 120.26)),
                new Place("Kupang", Place.Kind.TOWN, new Spot(-10.17, 123.61)),
                new Place("Dili", Place.Kind.TOWN, new Spot(-8.56, 125.57)),
                new Place("Tobelo", Place.Kind.TOWN, new Spot(1.73, 128)),
                new Place("Labuha", Place.Kind.TOWN, new Spot(-0.63, 127.48)),
                new Place("Ambon", Place.Kind.TOWN, new Spot(-3.65, 128.2)),
                new Place("Masohi", Place.Kind.TOWN, new Spot(-3.31, 128.96)),
                new Place("Namlea", Place.Kind.TOWN, new Spot(-3.25, 127.1)),
                new Place("Saumlaki", Place.Kind.TOWN, new Spot(-7.97, 131.3)),
                new Place("Tual", Place.Kind.TOWN, new Spot(-5.642, 132.742)),
                new Place("Maros", Place.Kind.LIMESTONE_TOWERS, new Spot(-4.95, 119.65)),
                new Place("Mulu", Place.Kind.LIMESTONE_TOWERS, new Spot(4.05, 114.9)));
    }

    private List<Place> fourth() {
        return List.of(
                new Place("Sangkulirang", Place.Kind.LIMESTONE_TOWERS, new Spot(1.25, 117.5)),
                new Place("Gunung Sewu, cone karst", Place.Kind.OTHER_LIMESTONE, new Spot(-8.05, 110.75)),
                new Place("Harau, cliffs of conglomerate", Place.Kind.OTHER_PILLARS, new Spot(-0.1, 100.67)));
    }
}
