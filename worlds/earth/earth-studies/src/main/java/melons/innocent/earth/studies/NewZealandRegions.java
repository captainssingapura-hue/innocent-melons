package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of New Zealand. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record NewZealandRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third(), fourth()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Northland and Auckland", "own",
                        new Line(-35.7, 174, -36.8, 175.1).spots(),
                        "clay weathered from sandstone and shale; young lavas",
                        new Climate(19.5, 20, 11, 1300),
                        "none",
                        List.of("low rounded hills", "drowned valleys"),
                        List.of("small volcanoes", "lava tubes", "dunes"), 0xa0c088),
                new Region("Waikato lowlands", "own",
                        new Line(-37.7, 175.3).spots(),
                        "river silt, ash and peat",
                        new Climate(19, 18.5, 9, 1150),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("peat bogs", "shallow lakes"), 0xc8d898),
                new Region("Coromandel and Kaimai ranges", "own",
                        new Line(-36.95, 175.65, -36.208, 175.408).spots(),
                        "old lavas and ash",
                        new Climate(19.5, 19, 10, 1800),
                        "none",
                        List.of("sharp ridges and deep valleys"),
                        List.of("drowned coast"), 0x84a878),
                new Region("Volcanic plateau and Bay of Plenty", "own",
                        new Line(-38.4, 176.2).spots(),
                        "ash, ash rock and lavas",
                        new Climate(19.5, 16.5, 8, 1400),
                        "glaciers on Ruapehu",
                        List.of("ash plateau", "volcanic cone"),
                        List.of("caldera", "crater lakes", "hot springs"), 0xc08470),
                new Region("Hill country of the western North Island", "own",
                        new Line(-39.1, 175).spots(),
                        "soft sandstone and mudstone; limestone in the north",
                        new Climate(18.5, 17.5, 8, 1600),
                        "none",
                        List.of("sharp ridges and deep valleys"),
                        List.of("caves and sinkholes"), 0x98b47c),
                new Region("Taranaki", "own",
                        new Line(-39.35, 174.1).spots(),
                        "lavas, ash and mud flows round one volcano",
                        new Climate(17.5, 17.5, 9.5, 1500),
                        "small glaciers on the cone",
                        List.of("volcanic cone", "ring plain"),
                        List.of(), 0xb89070));
    }

    private List<Region> second() {
        return List.of(
                new Region("Plains of Manawatu", "own",
                        new Line(-40.3, 175.4).spots(),
                        "gravel, silt and sand",
                        new Climate(18, 17.5, 8.7, 950),
                        "none",
                        List.of("flat plain", "terraces"),
                        List.of("dunes"), 0xd4dca0),
                new Region("Axial ranges of the North Island", "own",
                        new Line(-39, 176.6, -40.7, 175.5).spots(),
                        "hard grey sandstone",
                        new Climate(16.5, 15, 6, 2200),
                        "small glaciers on the highest",
                        List.of("sharp ridges and deep valleys"),
                        List.of(), 0x708c78),
                new Region("East coast hills of the North Island", "own",
                        new Line(-38.7, 177.8, -40.9, 175.8).spots(),
                        "soft mudstone and sandstone, some limestone",
                        new Climate(19.5, 18.5, 9, 1100),
                        "none",
                        List.of("sharp ridges and deep valleys", "small coastal plains"),
                        List.of("gullies in soft clay", "caves and sinkholes"), 0xc0bc84),
                new Region("Nelson and Marlborough", "own",
                        new Line(-41.6, 173, -40.85, 173.9).spots(),
                        "changed rock, granite, marble and hard sandstone",
                        new Climate(17.5, 16, 6.5, 1200),
                        "glaciers in the high valleys",
                        List.of("sharp ridges and deep valleys"),
                        List.of("drowned valleys", "caves and sinkholes"), 0x88a47c),
                new Region("West Coast lowlands", "own",
                        new Line(-42.7, 171.1).spots(),
                        "gravel and ice-laid stones; granite and limestone in the north",
                        new Climate(16, 15, 7.5, 2700),
                        "glaciers down to the sea",
                        List.of("terraces", "low rounded hills"),
                        List.of("caves and sinkholes", "lakes behind old ice"), 0x78a890),
                new Region("Southern Alps", "own",
                        new Line(-43.6, 170.6).spots(),
                        "hard sandstone and schist",
                        new Climate(13.5, 12.5, 1.5, 3800),
                        "ice cap; glaciers still",
                        List.of("ice-carved peaks", "deep gorges"),
                        List.of("lakes behind old ice"), 0x98a4b4));
    }

    private List<Region> third() {
        return List.of(
                new Region("Fiordland", "own",
                        new Line(-45.4, 167.1).spots(),
                        "granite and very hard changed rock",
                        new Climate(14.5, 13.5, 5, 5500),
                        "ice cap",
                        List.of("ice-carved peaks", "valleys drowned by the sea"),
                        List.of("lakes behind old ice"), 0x6c8898),
                new Region("Canterbury plains", "own",
                        new Line(-43.7, 171.9).spots(),
                        "gravel laid by rivers from the ice",
                        new Climate(17, 16.5, 5.7, 650),
                        "none",
                        List.of("gravel plain", "river terraces"),
                        List.of("loess ridges and mounds"), 0xdcd4a0),
                new Region("Banks Peninsula", "own",
                        new Line(-43.75, 172.95).spots(),
                        "two old volcanoes, covered with loess",
                        new Climate(17, 16.5, 7, 800),
                        "none",
                        List.of("ridges and valleys", "drowned valleys"),
                        List.of("sea cliffs"), 0xb08c68),
                new Region("Basins of Mackenzie and Otago", "own",
                        new Line(-44.35, 170.15, -45.2, 169.4).spots(),
                        "schist and gravel",
                        new Climate(15.5, 16.5, 2.5, 480),
                        "glaciers in the west",
                        List.of("lake basins", "terraces"),
                        List.of("bare rock on flat tops", "lakes behind old ice"), 0xd0b484),
                new Region("Hills and coast of eastern Otago", "own",
                        new Line(-45.7, 170.2).spots(),
                        "schist and sandstone, lavas at Dunedin",
                        new Climate(15.5, 15, 6, 750),
                        "none",
                        List.of("low rounded hills", "broad rounded ridges"),
                        List.of("small volcanoes", "sea cliffs"), 0xb8ac80),
                new Region("Southland plains", "own",
                        new Line(-46.1, 168.4).spots(),
                        "gravel, silt and peat",
                        new Climate(14, 14, 5.3, 1050),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("peat bogs"), 0xc4d49c));
    }

    private List<Region> fourth() {
        return List.of(
                new Region("Stewart Island", "own",
                        new Line(-47, 167.95).spots(),
                        "granite",
                        new Climate(13.5, 13.5, 5.5, 1600),
                        "small glaciers",
                        List.of("low rounded hills", "rocky coast"),
                        List.of("peat bogs", "bare granite domes"), 0x80a48c),
                new Region("Chatham Islands", "own",
                        new Line(-43.908, 183.458).spots(),
                        "changed rock, lavas and limestone under peat",
                        new Climate(15.5, 15.5, 8.7, 840),
                        "none",
                        List.of("peat bogs", "low rounded hills"),
                        List.of("lagoons and sand bars", "sea cliffs"), 0xa8b89c));
    }
}
