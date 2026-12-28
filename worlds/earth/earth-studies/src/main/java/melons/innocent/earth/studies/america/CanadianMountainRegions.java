package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the mountains of western Canada. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record CanadianMountainRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Coast Mountains and Saint Elias", "after Bostock",
                        new Line(55.5, -130, 60.7, -139.5, 53.525, -130.358, 54.008, -130.442, 53.675, -128.942,
                                56.392, -132.742, 52.658, -129.125, 51.625, -128.025, 55.158, -131.475,
                                49.658, -124.392, 53.192, -129.242, 54.925, -131.308, 53.025, -129.375,
                                54.558, -130.892, 53.025, -129.608).spots(),
                        "granite and changed rock",
                        new Climate(-8, -3, 11, 2600),
                        "wholly under ice; great glaciers still",
                        List.of("sharp ridges and deep valleys", "fjords"),
                        List.of("glaciers", "ice-carved peaks"), 0x63ab69),
                new Region("Islands of the Pacific coast", "after Bostock",
                        new Line(49.6, -125.6, 53.3, -132.3, 55.6, -132.8, 57, -135.1, 57.8, -135.8, 57.7, -134.3,
                                48.625, -122.925, 55.425, -133.525, 52.058, -131.042, 48.558, -123.108).spots(),
                        "old lavas, granite and limestone",
                        new Climate(2, 4, 14.5, 2500),
                        "ice sheet",
                        List.of("sharp ridges and deep valleys", "fjords"),
                        List.of("caves and sinkholes", "ice-carved peaks"), 0x6fb182),
                new Region("Interior plateau of British Columbia", "after Bostock",
                        new Line(52.5, -122.8, 54.3, -125).spots(),
                        "flat young lavas and older rock under stones left by ice",
                        new Climate(-8, -3, 17, 480),
                        "ice sheet",
                        List.of("high plateau", "low rounded hills"),
                        List.of("long hills shaped by ice", "long lakes in deep valleys", "volcanic cone"), 0xccc183),
                new Region("Columbia Mountains", "after Bostock",
                        new Line(50.5, -117.5).spots(),
                        "changed rock and granite",
                        new Climate(-7, -2, 17, 1100),
                        "ice sheet; glaciers still",
                        List.of("sharp ridges and deep valleys", "wide valleys cut by ice"),
                        List.of("long lakes in deep valleys", "glaciers"), 0x7db473),
                new Region("Stikine, Skeena and Cassiar mountains", "after Bostock",
                        new Line(57.5, -128.5).spots(),
                        "granite, sandstone and young lavas",
                        new Climate(-15, -9, 12, 650),
                        "ice sheet; glaciers still",
                        List.of("sharp ridges and deep valleys", "high plateau"),
                        List.of("volcanic cone", "wide valleys cut by ice"), 0xadb576),
                new Region("Rocky Mountains of Canada", "after Bostock",
                        new Line(52, -117.3).spots(),
                        "folded limestone and quartzite",
                        new Climate(-17, -7, 14, 750),
                        "ice sheet; glaciers still",
                        List.of("long parallel ridges", "sharp ridges and deep valleys"),
                        List.of("ice-carved peaks", "glaciers", "caves and sinkholes"), 0xa1b779));
    }

    private List<Region> second() {
        return List.of(
                new Region("Yukon plateau", "after Bostock",
                        new Line(62.3, -135.5).spots(),
                        "changed rock, granite and old lavas under blown silt",
                        new Climate(-22, -16, 14, 320),
                        "ice sheet in the east, none in the west",
                        List.of("high plateau", "wide valleys"),
                        List.of("frozen ground in patterns", "river terraces"), 0xd6d9a2),
                new Region("Ogilvie, Mackenzie and Selwyn mountains", "after Bostock",
                        new Line(63.8, -129.5).spots(),
                        "folded limestone and slate",
                        new Climate(-25, -21, 12.5, 400),
                        "ice in the south and east",
                        List.of("sharp ridges and deep valleys", "long parallel ridges"),
                        List.of("caves and sinkholes", "ice-carved peaks", "frozen ground in patterns", "deep "
                                + "gorges"), 0xb7a779),
                new Region("British, Richardson and Porcupine lands", "after Bostock",
                        new Line(67.4, -138.5).spots(),
                        "folded slate and sandstone; lake silt in the basins",
                        new Climate(-28, -26, 12.5, 260),
                        "none, but at the eastern rim",
                        List.of("broad rounded ridges", "basins between mountains"),
                        List.of("frozen ground in patterns", "hollows and lakes of thawed ice"), 0xc3bd8f));
    }
}
