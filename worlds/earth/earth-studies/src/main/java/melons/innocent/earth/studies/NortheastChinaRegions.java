package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/** The regions of Northeast China. Ground, warmth, rain and ice are from general knowledge, and rough. */
record NortheastChinaRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Hulunbuir and east Mongolian plateau", "Zheng",
                        new Line(48.6, 118.6).spots(),
                        "old lavas and sediments under grassland, some sand",
                        new Climate(-26, -17, 20, 310),
                        "none; frozen ground in the north",
                        List.of("high plain", "low rounded hills", "dunes"),
                        List.of(), 0xdecd96),
                new Region("Northern Greater Khingan", "Zheng",
                        new Line(51.6, 122.5).spots(),
                        "volcanic rock and granite, old and worn",
                        new Climate(-30, -24, 18, 460),
                        "none to speak of; frozen ground throughout",
                        List.of("broad rounded ridges", "wide wet valleys"),
                        List.of(), 0x80a07a),
                new Region("Middle Greater Khingan", "Zheng",
                        new Line(48.3, 121.7).spots(),
                        "volcanic rock and granite, old and worn",
                        new Climate(-24, -20, 19, 430),
                        "none to speak of; frozen ground in patches",
                        List.of("broad rounded ridges", "wide wet valleys", "lava flows"),
                        List.of(), 0x98b486),
                new Region("Southern Greater Khingan", "Zheng",
                        new Line(45, 119.5).spots(),
                        "volcanic rock and granite, old and worn",
                        new Climate(-19, -14, 21, 380),
                        "none to speak of",
                        List.of("ridges and valleys", "grassy rounded hills"),
                        List.of(), 0xb6c692),
                new Region("Lesser Khingan", "Li",
                        new Line(48.3, 128.4).spots(),
                        "granite, lavas in the north",
                        new Climate(-25, -21, 20, 600),
                        "none; patches of frozen ground",
                        List.of("low rounded hills", "wide wet valleys", "young volcanoes"),
                        List.of(), 0xb0ce8c),
                new Region("Sanjiang plain", "Li, Zheng",
                        new Line(47.2, 132.5).spots(),
                        "river silt and clay, deep",
                        new Climate(-20, -18, 22, 560),
                        "none",
                        List.of("wet plain", "single low hills"),
                        List.of(), 0xacd4dc));
    }

    private List<Region> second() {
        return List.of(
                new Region("Wanda hills and Xingkai plain", "Li",
                        new Line(46, 132.3).spots(),
                        "old sediments and granite; silt round the lake",
                        new Climate(-19, -17, 21, 560),
                        "none",
                        List.of("low rounded hills", "wet plain"),
                        List.of(), 0x8cbec4),
                new Region("Middle Songliao plain", "Li, Zheng",
                        new Line(46.3, 125.3).spots(),
                        "river and lake silt and clay, deep",
                        new Climate(-23, -16, 23, 500),
                        "none",
                        List.of("flat plain", "shallow lakes"),
                        List.of(), 0xeee2aa),
                new Region("Dry southwest of the Songliao plain", "Li, Zheng",
                        new Line(43.9, 122.3).spots(),
                        "blown sand over river silt",
                        new Climate(-17, -12, 24, 380),
                        "none",
                        List.of("dunes", "flat plain", "shallow lakes"),
                        List.of(), 0xf6d68c),
                new Region("Lower Liao plain", "own",
                        new Line(41.9, 122.8).spots(),
                        "river silt, sea silt at the coast",
                        new Climate(-14, -9, 24.5, 650),
                        "none",
                        List.of("flat plain", "river mouth marsh"),
                        List.of(), 0xf0c498),
                new Region("Yanshan mountains and western Liaoning hills", "Li",
                        new Line(41.6, 120.2).spots(),
                        "mixed: granite, volcanic, sandstone, limestone in places",
                        new Climate(-14, -7, 23.5, 520),
                        "none",
                        List.of("ridges and valleys", "low rounded hills"),
                        List.of(), 0xd6b08c),
                new Region("Eastern mountains", "Li, Zheng",
                        new Line(44.4, 128.8).spots(),
                        "granite, with lavas",
                        new Climate(-19, -13, 21, 700),
                        "none",
                        List.of("ridges and valleys", "low rounded hills", "lava plateaus"),
                        List.of(), 0x80a48c));
    }

    private List<Region> third() {
        return List.of(
                new Region("Changbai lavas", "own",
                        new Line(42.3, 127.9).spots(),
                        "basalt sheets, with a volcano of paler rock on top",
                        new Climate(-17, -17, 20, 800),
                        "glaciers round the summit, down to some 1,850 m",
                        List.of("volcanic cone", "lava plateau", "canyons"),
                        List.of(), 0xc4786e),
                new Region("Liaodong hills", "Zheng",
                        new Line(40.3, 123.2).spots(),
                        "granite and very old rock; limestone along the Taizi river",
                        new Climate(-12, -5, 24, 750),
                        "none",
                        List.of("ridges and valleys", "rocky coast"),
                        List.of(), 0xbeaac4));
    }
}
