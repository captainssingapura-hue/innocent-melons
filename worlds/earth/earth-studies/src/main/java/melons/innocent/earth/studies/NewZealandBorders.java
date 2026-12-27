package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines New Zealand is divided by: drawn from general knowledge, good to some 20 to 40
 * km.
 */
record NewZealandBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("auckland south", Follows.GRADUAL, 20, new Line(-37.4, 174.6, -37.3, 174.95,
                -37.2, 175.1, -37.1, 175.35).spots()),
                new Border("kaimai", Follows.FOOT, 0, new Line(-37.02, 175.47, -37.2, 175.58, -37.5, 175.74,
                -37.8, 175.85).spots()),
                new Border("coromandel south", Follows.GRADUAL, 20, new Line(-37.8, 175.85, -37.7, 176,
                -37.42, 176.05).spots()),
                new Border("plateau west", Follows.GRADUAL, 30, new Line(-37.8, 175.85, -38.2, 175.7, -38.6, 175.6,
                -39, 175.35, -39.4, 175.3, -39.5, 175.7).spots()),
                new Border("plateau east", Follows.FOOT, 0, new Line(-39.5, 175.7, -39.2, 175.95, -38.8, 176.4,
                -38.5, 176.65, -38.1, 176.85, -37.98, 177.1, -37.9, 177.35).spots()),
                new Border("axial west", Follows.FOOT, 0, new Line(-39.5, 175.7, -39.8, 175.95, -40.2, 175.9,
                -40.4, 175.75, -40.7, 175.4, -40.95, 175.1, -41.1, 174.8).spots()),
                new Border("axial east", Follows.FOOT, 0, new Line(-37.5, 178.35, -37.9, 178.05, -38.3, 177.7,
                -38.7, 177.3, -39, 176.9, -39.4, 176.5, -39.9, 176.25, -40.3, 176.05, -40.6, 175.75, -40.9, 175.5,
                -41.2, 175.2, -41.5, 175.1).spots()),
                new Border("king country", Follows.GRADUAL, 40, new Line(-38.1, 174.65, -38.1, 175.1,
                -38.15, 175.45, -38.2, 175.7).spots()),
                new Border("taranaki", Follows.LAVAS, 0, new Line(-38.9, 174.35, -39.1, 174.4, -39.3, 174.45,
                -39.5, 174.4, -39.7, 174.2).spots()),
                new Border("manawatu", Follows.GRADUAL, 30, new Line(-40.02, 174.9, -39.88, 175.15, -39.9, 175.55,
                -39.8, 175.95).spots()),
                new Border("alpine", Follows.FOOT, 0, new Line(-43.95, 168.4, -44.05, 168.8, -44, 169.1,
                -43.8, 169.5, -43.5, 169.95, -43.2, 170.45, -42.95, 170.95, -42.75, 171.3, -42.5, 171.8,
                -42.3, 172.1).spots()),
                new Border("lewis", Follows.GRADUAL, 40, new Line(-42.3, 172.1, -42.4, 172.4, -42.5, 172.8).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("buller", Follows.GRADUAL, 40, new Line(-42.3, 172.1, -42, 172.1, -41.7, 172,
                -41.4, 172.1, -41.05, 172.05).spots()),
                new Border("kaikoura foot", Follows.FOOT, 0, new Line(-42.5, 172.8, -42.7, 173.1,
                -42.9, 173.4).spots()),
                new Border("canterbury foot", Follows.FOOT, 0, new Line(-42.5, 172.8, -42.95, 172.5, -43.2, 172.15,
                -43.5, 171.7, -43.8, 171.4, -44.1, 171.1, -44.4, 170.95).spots()),
                new Border("waitaki mouth", Follows.GRADUAL, 30, new Line(-44.4, 170.95, -44.7, 170.95,
                -44.85, 171.3).spots()),
                new Border("banks", Follows.LAVAS, 0, new Line(-43.53, 172.8, -43.6, 172.63, -43.72, 172.6,
                -43.95, 172.6).spots()),
                new Border("basins west", Follows.FOOT, 0, new Line(-44.4, 170.95, -44.1, 170.7, -43.9, 170.5,
                -43.95, 170.2, -44.2, 169.85, -44.5, 169.5, -44.65, 169.1, -44.8, 168.95, -45.05, 168.7,
                -45.3, 168.75).spots()),
                new Border("basins east", Follows.FOOT, 0, new Line(-45.3, 168.75, -45.6, 169.1, -45.6, 169.6,
                -45.4, 170, -45.1, 170.3, -44.75, 170.6, -44.7, 170.95).spots()),
                new Border("milford", Follows.GRADUAL, 40, new Line(-44.25, 168, -44.7, 168.2, -45, 168.1,
                -45.3, 167.95, -45.4, 167.85).spots()),
                new Border("fiordland east", Follows.FOOT, 0, new Line(-45.4, 167.85, -45.5, 167.6, -45.8, 167.5,
                -46, 167.4, -46.35, 167.4).spots()),
                new Border("southland north", Follows.FOOT, 0, new Line(-45.4, 167.85, -45.45, 168.2,
                -45.3, 168.75).spots()),
                new Border("catlins", Follows.GRADUAL, 40, new Line(-45.6, 169.1, -45.9, 168.95, -46.2, 169.1,
                -46.5, 169, -46.75, 169).spots()));
    }
}
