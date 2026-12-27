package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the Pacific side and the dry basins is divided by: drawn from general knowledge, good to some 20 to 60
 * km.
 */
record PacificAndBasinBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("north", Follows.EDGE, 0, new Line(49, -113.6, 49, -115.2, 49, -119, 49, -119.9,
                49, -121.3, 49, -122.1, 49, -123.6).spots()),
                new Border("south", Follows.EDGE, 0, new Line(29.7, -104.5, 31.2, -106, 31.75, -106.6, 31.4, -108.3,
                31.37, -110, 31.35, -111, 32.5, -114.8, 32.53, -116.1, 32.55, -117.4).spots()),
                new Border("coast ranges east", Follows.FOOT, 0, new Line(48.3, -123.5, 47.6, -122.95, 46.9, -123.1,
                46, -123.1, 45, -123.5, 44, -123.3, 43.4, -123.4).spots()),
                new Border("cascades west", Follows.FOOT, 0, new Line(49, -122.1, 48.2, -121.9, 47.3, -121.9,
                46.3, -122.3, 45.4, -122.2, 44.4, -122.6, 43.7, -122.8, 43.4, -123.4).spots()),
                new Border("cascades east", Follows.FOOT, 0, new Line(49, -119.9, 48, -120.1, 47.2, -120.6,
                46.4, -120.9, 45.6, -121.1, 44.6, -121.4, 43.5, -121.5, 42.4, -121.6, 41.5, -121.6, 40.7, -121.3,
                40.2, -121).spots()),
                new Border("klamath north", Follows.GRADUAL, 40, new Line(43.4, -123.4, 43, -123.8,
                42.6, -124.7).spots()),
                new Border("klamath east", Follows.GRADUAL, 40, new Line(43.4, -123.4, 42.6, -122.8, 41.8, -122.6,
                40.8, -122.3, 40.4, -122.4).spots()),
                new Border("klamath south", Follows.GRADUAL, 40, new Line(40.4, -122.4, 40.2, -123, 40.7, -123.7,
                41.3, -124.4).spots()),
                new Border("valley west", Follows.FOOT, 0, new Line(40.4, -122.4, 39.5, -122.4, 38.5, -122.1,
                37.7, -121.6, 36.8, -120.9, 35.9, -120.2, 35, -119.3, 34.95, -119).spots()),
                new Border("valley east", Follows.FOOT, 0, new Line(40.4, -122.4, 40, -121.8, 39.3, -121.4,
                38.5, -121, 37.6, -120.3, 36.7, -119.4, 35.8, -118.9, 35.2, -118.8, 34.95, -119).spots()),
                new Border("lassen", Follows.GRADUAL, 40, new Line(40, -121.8, 40.2, -121).spots()),
                new Border("sierra east", Follows.FOOT, 0, new Line(40.2, -121, 39.4, -119.9, 38.6, -119.6,
                37.8, -118.9, 36.8, -118.2, 35.8, -117.9, 35, -118.5, 34.95, -119).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("transverse north", Follows.FOOT, 0, new Line(34.95, -119, 34.7, -118.6, 34.4, -117.6,
                34.2, -116.7, 33.9, -116).spots()),
                new Border("transverse west", Follows.GRADUAL, 40, new Line(34.95, -119, 34.9, -119.8,
                34.8, -120.8).spots()),
                new Border("salton", Follows.FOOT, 0, new Line(33.9, -116, 33.4, -116.4, 32.53, -116.1).spots()),
                new Border("blue mountains east", Follows.GRADUAL, 40, new Line(46.4, -117, 45.6, -116.6,
                44.6, -117.2, 44.1, -117.6).spots()),
                new Border("blue mountains west", Follows.FOOT, 0, new Line(46.4, -117, 46, -118.3, 45.5, -119.3,
                44.9, -120.3, 44.2, -120.6, 43.9, -119.5, 44, -118.4, 44.1, -117.6).spots()),
                new Border("northern rockies west", Follows.FOOT, 0, new Line(49, -119, 48.2, -118.5, 47.8, -117.4,
                47, -116.9, 46.4, -116.2, 46.4, -117).spots()),
                new Border("idaho west", Follows.GRADUAL, 40, new Line(45.6, -116.6, 44.6, -116.3,
                43.7, -115.9).spots()),
                new Border("columbia and basin", Follows.GRADUAL, 60, new Line(42.4, -121.6, 42.9, -120,
                42.9, -118.5, 42.3, -117.2, 42.1, -115, 42.1, -113.4, 42.6, -112.4).spots()),
                new Border("blue and snake", Follows.GRADUAL, 40, new Line(44.6, -121.4, 44.2, -120.6).spots()),
                new Border("basin and desert", Follows.GRADUAL, 60, new Line(35.8, -117.9, 36.6, -116.7, 37, -115.2,
                37.3, -113.8).spots()),
                new Border("plateau west", Follows.FOOT, 0, new Line(42.6, -112.4, 41.5, -111.9, 40.4, -111.7,
                39.4, -111.9, 38.3, -112.6, 37.3, -113.8).spots()),
                new Border("mogollon", Follows.FOOT, 0, new Line(37.3, -113.8, 36.4, -113.9, 35.6, -113.8,
                35, -112.6, 34.4, -111.4, 33.9, -110, 33.7, -108.6, 33.9, -107.4, 34.4, -107, 35.4, -107).spots()));
    }

    private List<Border> third() {
        return List.of(
                new Border("mexican highland west", Follows.GRADUAL, 60, new Line(33.9, -110, 33, -109.9,
                32.2, -110, 31.37, -110).spots()),
                new Border("rio grande east", Follows.FOOT, 0, new Line(35.4, -107, 35.6, -106.2, 34.8, -106.2,
                33.8, -105.5, 32.9, -105.3, 32, -104.7, 31.2, -104.2, 30.4, -103.6, 29.43, -102.72).spots()));
    }
}
