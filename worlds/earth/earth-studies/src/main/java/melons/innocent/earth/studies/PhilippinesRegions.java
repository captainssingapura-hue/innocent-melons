package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the Philippines. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record PhilippinesRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third(), fourth()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Batanes and Babuyan islands", "own; much as in the usual list",
                        new Line(20.45, 121.98, 19.3, 121.45, 18.92, 121.9).spots(),
                        "young lavas and coral limestone",
                        new Climate(21.5, 22.5, 28.5, 2900),
                        "none",
                        List.of("volcanic cone", "rocky coast"),
                        List.of("coral terraces"), 0xb88c80),
                new Region("Cordillera of Luzon", "own; much as in the usual list",
                        new Line(17.2, 121).spots(),
                        "granite, old lavas and changed rock",
                        new Climate(17, 18, 20, 3400),
                        "none",
                        List.of("sharp ridges and deep valleys", "deep gorges"),
                        List.of("caves and sinkholes", "terraces"), 0x809870),
                new Region("Ilocos coast", "own; much as in the usual list",
                        new Line(17.5, 120.45).spots(),
                        "silt, sandstone and limestone",
                        new Climate(25, 26, 28, 2300),
                        "none",
                        List.of("small coastal plains"),
                        List.of("dunes", "coral terraces"), 0xd8d0a0),
                new Region("Cagayan valley", "own; much as in the usual list",
                        new Line(17.5, 121.7).spots(),
                        "river silt over soft sandstone and clay",
                        new Climate(23, 24, 28, 1900),
                        "none",
                        List.of("wide valleys", "terraces"),
                        List.of("caves and sinkholes"), 0xc8d494),
                new Region("Sierra Madre and Caraballo mountains", "own; much as in the usual list",
                        new Line(16.8, 122.2, 14.85, 121.95).spots(),
                        "old lavas, sea floor pushed up, and limestone",
                        new Climate(21.5, 23, 25, 3300),
                        "none",
                        List.of("sharp ridges and deep valleys"),
                        List.of("caves and sinkholes", "rocky coast"), 0x709878),
                new Region("Central plain of Luzon", "own; much as in the usual list",
                        new Line(15.5, 120.75).spots(),
                        "river silt and ash",
                        new Climate(25.5, 26, 28, 2000),
                        "none",
                        List.of("flat plain"),
                        List.of("volcanic cone", "river mouth marsh"), 0xd8dc98));
    }

    private List<Region> second() {
        return List.of(
                new Region("Zambales mountains and Bataan", "own; much as in the usual list",
                        new Line(15.6, 120.1, 16.35, 119.95).spots(),
                        "old sea floor pushed up; young lavas and ash",
                        new Climate(24.5, 25.5, 26, 3600),
                        "none",
                        List.of("ridges and valleys"),
                        List.of("volcanic cone", "crater lakes"), 0xa88870),
                new Region("Southern Luzon and its volcanoes", "own; much as in the usual list",
                        new Line(14, 121.3, 13.4, 121.95).spots(),
                        "ash and lavas; limestone in the east",
                        new Climate(24.5, 25.5, 27.5, 2200),
                        "none",
                        List.of("ash plateau", "volcanic cone"),
                        List.of("caldera", "crater lakes"), 0xc89478),
                new Region("Bicol and its volcanoes", "own; much as in the usual list",
                        new Line(13.4, 123.3, 13.8, 124.25, 12.3, 123.5, 12.9, 123.2).spots(),
                        "lavas and ash, silt between them",
                        new Climate(25, 25.5, 28, 3000),
                        "none",
                        List.of("volcanic cone", "flat plain"),
                        List.of("caves and sinkholes", "crater lakes"), 0xc4a478),
                new Region("Mindoro and Romblon", "own; much as in the usual list",
                        new Line(13, 121.1, 12.4, 122.05, 12.58, 122.27).spots(),
                        "changed rock, old sea floor, limestone and marble",
                        new Climate(25, 26, 27, 2500),
                        "none",
                        List.of("sharp ridges and deep valleys", "small coastal plains"),
                        List.of("caves and sinkholes"), 0x88a888),
                new Region("Palawan and Calamian islands", "own; much as in the usual list",
                        new Line(9.6, 118.6, 12.1, 120.1, 11.85, 119.95).spots(),
                        "changed rock and old sea floor; limestone in the north",
                        new Climate(26, 26.5, 27, 1900),
                        "none",
                        List.of("ridges and valleys"),
                        List.of("limestone towers", "caves and sinkholes", "mangroves"), 0x78b098),
                new Region("Panay and Negros", "own; much as in the usual list",
                        new Line(11.1, 122.5, 10, 122.95, 10.58, 122.6).spots(),
                        "lavas, old changed rock, silt and limestone",
                        new Climate(25.5, 26, 27.5, 2400),
                        "none",
                        List.of("ridges and valleys", "wide valleys"),
                        List.of("volcanic cone", "caves and sinkholes"), 0xb4b880));
    }

    private List<Region> third() {
        return List.of(
                new Region("Cebu and Bohol", "own; much as in the usual list",
                        new Line(10.4, 123.8, 9.85, 124.2, 9.2, 123.55).spots(),
                        "limestone over older rock",
                        new Climate(26, 26.5, 28, 1600),
                        "none",
                        List.of("low rounded hills"),
                        List.of("limestone cones", "caves and sinkholes", "coral terraces"), 0xe0c898),
                new Region("Samar and Leyte", "own; much as in the usual list",
                        new Line(12, 125.1, 10.9, 124.85, 11.6, 124.45).spots(),
                        "limestone and old lavas; young volcanoes on Leyte",
                        new Climate(25, 25.5, 27.5, 3500),
                        "none",
                        List.of("low rounded hills", "ridges and valleys"),
                        List.of("caves and sinkholes", "volcanic cone"), 0x98bc88),
                new Region("Eastern mountains of Mindanao", "own; much as in the usual list",
                        new Line(8.3, 126.25, 10.1, 125.6, 9.85, 126.05).spots(),
                        "old lavas, sea floor pushed up, and limestone",
                        new Climate(24.5, 25, 26, 3900),
                        "none",
                        List.of("sharp ridges and deep valleys"),
                        List.of("caves and sinkholes", "rocky coast"), 0x78a07c),
                new Region("Trough of the Agusan and Davao", "own; much as in the usual list",
                        new Line(8, 125.9).spots(),
                        "river silt over soft rock",
                        new Climate(26, 26, 27, 2500),
                        "none",
                        List.of("wide wet valleys", "flat plain"),
                        List.of("shallow lakes"), 0xb8d094),
                new Region("Highlands of middle Mindanao", "own; much as in the usual list",
                        new Line(8, 124.8, 9.17, 124.72).spots(),
                        "lavas and ash",
                        new Climate(22.5, 23, 23.5, 2300),
                        "none",
                        List.of("lava plateau", "volcanic cone"),
                        List.of("deep gorges", "crater lakes"), 0xc88874),
                new Region("Cotabato basin", "own; much as in the usual list",
                        new Line(6.9, 124.7).spots(),
                        "river silt",
                        new Climate(27, 27, 27, 1700),
                        "none",
                        List.of("flat plain", "river mouth marsh"),
                        List.of(), 0xd0d8a0));
    }

    private List<Region> fourth() {
        return List.of(
                new Region("Tiruray highlands", "own; much as in the usual list",
                        new Line(6.4, 124.4).spots(),
                        "old lavas and limestone",
                        new Climate(24, 24.5, 24.5, 2400),
                        "none",
                        List.of("ridges and valleys"),
                        List.of("caves and sinkholes", "lake basins"), 0xa4a47c),
                new Region("Zamboanga and Sulu islands", "own; much as in the usual list",
                        new Line(7.8, 122.7, 6.55, 122.05, 5.97, 121.1, 5.2, 120).spots(),
                        "changed rock and old sea floor; lavas on the islands",
                        new Climate(26, 26.5, 26.5, 2000),
                        "none",
                        List.of("ridges and valleys"),
                        List.of("small volcanoes", "coral terraces", "mangroves"), 0x94b0a0));
    }
}
