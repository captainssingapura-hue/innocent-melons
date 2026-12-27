package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines Australia is divided by: drawn from general knowledge, good to some 20 to 40
 * km.
 */
record AustraliaBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second(), third(), fourth(), fifth()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("cape york", Follows.GRADUAL, 60, new Line(-10.4, 142.2, -11.5, 142.6, -12.5, 142.9,
                -13.5, 143, -14.5, 143.1, -15.5, 143.3, -16.3, 143.6, -17, 143.9).spots()),
                new Border("peninsular south", Follows.GRADUAL, 60, new Line(-17, 143.9, -16.9, 144.6, -16.8, 145.3,
                -16.7, 145.9).spots()),
                new Border("burdekin west", Follows.GRADUAL, 60, new Line(-17, 143.9, -18, 143.7, -18.8, 143.7,
                -19.6, 143.9, -20.3, 144.2, -20.9, 144.5).spots()),
                new Border("divide west", Follows.GRADUAL, 80, new Line(-20.9, 144.5, -21.5, 145.2, -22.3, 145.9,
                -23.2, 146.3, -24.2, 146.7, -25, 147.2, -25.6, 147.6).spots()),
                new Border("burdekin south", Follows.GRADUAL, 60, new Line(-22.3, 145.9, -22.2, 146.6, -21.9, 147.6,
                -21.6, 148.6, -21.3, 149.4).spots()),
                new Border("fitzroy south", Follows.GRADUAL, 60, new Line(-25.6, 147.6, -25.9, 148.6, -25.9, 149.6,
                -25.6, 150.4, -25.4, 151.3, -25, 152, -24.75, 152.5).spots()),
                new Border("new england west", Follows.GRADUAL, 80, new Line(-25.9, 149.6, -26.6, 149.9,
                -27.2, 150.6, -28, 151.1, -28.8, 150.9, -29.6, 150.6, -30.4, 150.1, -31.3, 149.4).spots()),
                new Border("hunter", Follows.GRADUAL, 40, new Line(-31.3, 149.4, -31.8, 149.9, -32, 150.8,
                -32.2, 151.6, -32.75, 152.35).spots()),
                new Border("macquarie west", Follows.GRADUAL, 60, new Line(-31.3, 149.4, -31.9, 148.6, -32.6, 148.3,
                -33.2, 148.1).spots()),
                new Border("macquarie south", Follows.GRADUAL, 60, new Line(-33.2, 148.1, -33.7, 148.7,
                -34.2, 149.4, -34.7, 149.8, -35.1, 150.1, -35.5, 150.7).spots()),
                new Border("kosciuszkan west", Follows.GRADUAL, 60, new Line(-33.2, 148.1, -33.9, 147.8,
                -34.6, 147.5, -35.1, 147.1, -35.9, 146.7, -36.4, 146.1, -36.7, 145.3, -36.6, 144.3, -36.7, 143.4,
                -36.7, 142.8, -37, 142.2, -37.4, 141.8, -37.9, 141.5).spots()),
                new Border("glenelg", Follows.GRADUAL, 40, new Line(-37.9, 141.5, -38.3, 141.1).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("volcanic plains", Follows.GRADUAL, 40, new Line(-37.9, 141.5, -37.6, 142.3,
                -37.5, 143.2, -37.5, 144.2, -37.7, 144.8, -38.05, 145).spots()),
                new Border("tasmania", Follows.GRADUAL, 40, new Line(-40.8, 145.9, -41.1, 146.2, -41.6, 146.3,
                -42.2, 146.4, -42.8, 146.6, -43.3, 146.9, -43.75, 146.9).spots()),
                new Border("gulf", Follows.GRADUAL, 40, new Line(-16.7, 138.75, -17.4, 138.6, -18, 138.6,
                -18.6, 138.7).spots()),
                new Border("isa east", Follows.GRADUAL, 40, new Line(-18.6, 138.7, -18.6, 139.2, -19.2, 139.9,
                -20, 140.4, -20.8, 141).spots()),
                new Border("isa southeast", Follows.GRADUAL, 40, new Line(-20.8, 141, -21.6, 141, -22.2, 140.7,
                -22.6, 140).spots()),
                new Border("isa west", Follows.GRADUAL, 40, new Line(-18.6, 138.7, -19.3, 138.5, -20.2, 138.8,
                -21.1, 139, -22, 139.4, -22.6, 140).spots()),
                new Border("gulf divide", Follows.GRADUAL, 60, new Line(-20.8, 141, -21, 141.8, -21.1, 142.8,
                -21, 143.7, -20.9, 144.5).spots()),
                new Border("carpentaria fall", Follows.GRADUAL, 60, new Line(-18.6, 138.7, -18.3, 137.9, -18, 137,
                -17.7, 136, -17, 135.2, -16.2, 134.4, -15.5, 133.7, -14.9, 133.6).spots()),
                new Border("arnhem east", Follows.GRADUAL, 40, new Line(-14.9, 133.6, -14.2, 134.5, -13.6, 135.3,
                -13.2, 136.1).spots()),
                new Border("victoria south", Follows.GRADUAL, 80, new Line(-14.9, 133.6, -15.6, 133.2, -16.6, 132.6,
                -17.5, 132, -18.3, 131, -18.9, 129.8, -19.2, 128.7, -19, 128).spots()),
                new Border("kimberley east", Follows.GRADUAL, 60, new Line(-14.6, 128.5, -15.2, 128.5, -15.9, 128.4,
                -16.7, 128.2, -17.5, 128, -18.2, 127.8, -19, 128).spots()),
                new Border("kimberley south", Follows.GRADUAL, 60, new Line(-19, 128, -18.9, 127, -18.7, 126.2,
                -18.3, 125.4, -17.8, 124.8, -17.3, 124.3, -16.9, 123.4).spots()));
    }

    private List<Border> third() {
        return List.of(
                new Border("tanami", Follows.GRADUAL, 80, new Line(-19, 128, -19.6, 128.6, -20.4, 129.4, -21.3, 130,
                -22.2, 130.6).spots()),
                new Border("macdonnell north", Follows.GRADUAL, 60, new Line(-22.2, 130.6, -21.9, 131.8, -21.7, 133,
                -21.8, 134.3, -22, 135.6, -22.5, 136.5).spots()),
                new Border("barkly south", Follows.GRADUAL, 80, new Line(-22.5, 136.5, -22.7, 137.3, -22.9, 138.2,
                -22.8, 139.2, -22.6, 140).spots()),
                new Border("simpson west", Follows.GRADUAL, 60, new Line(-22.5, 136.5, -23.3, 136, -24.2, 135.4,
                -25, 135, -26, 134.4, -26.8, 133.8, -27.3, 132.8).spots()),
                new Border("musgrave south", Follows.GRADUAL, 60, new Line(-27.3, 132.8, -27.3, 131.5, -27, 130,
                -26.8, 128.5, -26.6, 127, -26.2, 126).spots()),
                new Border("macdonnell west", Follows.GRADUAL, 60, new Line(-26.2, 126, -25.2, 126.4, -24.6, 127.4,
                -23.6, 128.4, -22.8, 129.4, -22.2, 130.6).spots()),
                new Border("gibson south", Follows.GRADUAL, 100, new Line(-26.4, 122.6, -26.4, 124,
                -26.2, 126).spots()),
                new Border("stuart range", Follows.GRADUAL, 60, new Line(-27.3, 132.8, -28.2, 133.7, -29.1, 134.4,
                -29.8, 134.9, -30.3, 135.4).spots()),
                new Border("gulfs north", Follows.GRADUAL, 60, new Line(-30.3, 135.4, -30, 136.2, -29.9, 137.3,
                -29.8, 138.2, -29.6, 139.2, -29.9, 139.8, -30.6, 139.8, -31.2, 140.2, -31.1, 141,
                -30.9, 141.6).spots()),
                new Border("barrier east", Follows.GRADUAL, 60, new Line(-30.9, 141.6, -31.3, 142,
                -32, 142).spots()),
                new Border("gulfs southeast", Follows.GRADUAL, 60, new Line(-32, 142, -32.4, 141.3, -32.7, 140.3,
                -33.1, 139.6, -33.8, 139.3, -34.6, 139.2, -35.2, 139, -35.5, 138.75, -35.75, 138.75).spots()),
                new Border("eyre dunes", Follows.GRADUAL, 100, new Line(-22.6, 140, -23.8, 140.6, -25.2, 141.3,
                -26.6, 141.3, -28, 141.5, -29.2, 141.8, -29.7, 142).spots()));
    }

    private List<Border> fourth() {
        return List.of(
                new Border("eyre and darling", Follows.GRADUAL, 80, new Line(-25, 147.2, -25.6, 146.2, -26.6, 145.2,
                -27.8, 143.9, -28.8, 142.8, -29.7, 142).spots()),
                new Border("grey range", Follows.GRADUAL, 60, new Line(-29.7, 142, -30.9, 141.6).spots()),
                new Border("murray north", Follows.GRADUAL, 80, new Line(-32, 142, -32.1, 143.2, -32.3, 144.5,
                -32.6, 145.6, -33.1, 146.6, -33.2, 148.1).spots()),
                new Border("eyre peninsula east", Follows.GRADUAL, 40, new Line(-30.3, 135.4, -31, 135.8,
                -31.6, 136.6, -32.2, 137.3, -32.7, 137.9).spots()),
                new Border("eyre peninsula north", Follows.GRADUAL, 60, new Line(-30.3, 135.4, -30.6, 134.6,
                -31, 133.4, -31.2, 132.3).spots()),
                new Border("nullarbor east", Follows.GRADUAL, 40, new Line(-31.2, 132.3, -31.9, 132,
                -32.3, 131.9).spots()),
                new Border("nullarbor north", Follows.GRADUAL, 60, new Line(-31.2, 132.3, -30.2, 131.4, -29.6, 130,
                -29.3, 128.6, -29.5, 127, -30.1, 125.7, -30.9, 124.7).spots()),
                new Border("nullarbor west", Follows.GRADUAL, 60, new Line(-30.9, 124.7, -31.8, 124.1, -32.6, 123.9,
                -33.3, 123.9, -33.95, 124.05).spots()),
                new Border("yilgarn east", Follows.GRADUAL, 80, new Line(-30.9, 124.7, -29.8, 124.4, -28.6, 123.9,
                -27.5, 123.3, -26.4, 122.6, -25.9, 122.1, -25.4, 121.6).spots()),
                new Border("yilgarn north", Follows.GRADUAL, 60, new Line(-25.4, 121.6, -25.5, 120.3, -25.6, 119,
                -25.9, 117.8, -26.2, 116.8, -26.3, 115.8).spots()),
                new Border("pilbara east", Follows.GRADUAL, 60, new Line(-25.4, 121.6, -24.4, 121.7, -23.4, 121.6,
                -22.3, 121.3, -21.3, 120.9, -20.6, 120.3, -19.85, 119.75).spots()),
                new Border("pilbara west", Follows.GRADUAL, 40, new Line(-20.85, 116.05, -21.6, 115.9, -22.4, 115.4,
                -23.3, 115.3, -24.2, 115.4, -25.3, 115.6, -26.3, 115.8).spots()));
    }

    private List<Border> fifth() {
        return List.of(
                new Border("darling scarp", Follows.FOOT, 0, new Line(-26.3, 115.8, -27.3, 115.4, -28.3, 115.3,
                -29.3, 115.7, -30.4, 115.9, -31.3, 116, -31.9, 116.05, -32.5, 116, -33.3, 115.95, -34, 115.8,
                -34.5, 115.85, -35, 116).spots()));
    }
}
