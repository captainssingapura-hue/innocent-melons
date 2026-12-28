package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines Germany, Bohemia and Poland is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record GermanAndPolishBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("jutland", Follows.EDGE, 0, new Line(54.3, 8.6, 54.3, 9.7, 54.4, 10.3,
                54.65, 10.6).spots()),
                new Border("moravia", Follows.EDGE, 0, new Line(48.25, 16.35, 48.4, 15.9, 48.8, 16.1, 49.1, 16.5,
                49.4, 17.2, 49.55, 17.8).spots()),
                new Border("carpathians", Follows.EDGE, 0, new Line(49.55, 17.8, 49.75, 18.6, 49.85, 19.5,
                49.95, 20.6, 49.75, 21.8, 49.5, 22.6).spots()),
                new Border("vistula", Follows.EDGE, 0, new Line(54.45, 19.6, 54.1, 20.3, 53.7, 21.9, 53.3, 23.5,
                52.7, 23.6, 52, 23.5, 51.3, 23.2, 50.7, 23, 50.1, 23.1, 49.5, 22.6).spots()),
                new Border("ardennes north", Follows.FOOT, 0, new Line(50.3, 3.6, 50.5, 4.6, 50.7, 5.9, 50.7, 7,
                51.2, 7.2, 51.5, 8.2, 51.4, 8.9).spots()),
                new Border("hunsruck", Follows.GRADUAL, 30, new Line(49.6, 5.9, 49.6, 6.7, 49.9, 7.6,
                50, 8.1).spots()),
                new Border("westerwald", Follows.GRADUAL, 30, new Line(51.4, 8.9, 50.9, 8.8, 50.4, 8.6,
                50, 8.7).spots()),
                new Border("mainz", Follows.GRADUAL, 10, new Line(50, 8.1, 50, 8.7).spots()),
                new Border("rhine west", Follows.FOOT, 0, new Line(47.45, 7.5, 47.8, 7.2, 48.3, 7.4, 49, 7.75,
                49.6, 7.95, 50, 8.1).spots()),
                new Border("rhine east", Follows.FOOT, 0, new Line(47.6, 7.7, 48.4, 8, 49, 8.5, 49.6, 8.7,
                50, 8.7).spots()),
                new Border("gau", Follows.GRADUAL, 30, new Line(47.6, 8.6, 48.2, 8.5, 48.8, 8.5, 49, 8.5).spots()),
                new Border("danube north", Follows.GRADUAL, 30, new Line(47.6, 8.6, 48, 9.3, 48.4, 10, 48.7, 10.8,
                48.9, 11.8, 49, 12.5).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("bavarian forest", Follows.FOOT, 0, new Line(49, 12.5, 48.6, 13.4, 48.4, 14.2, 48.4, 15,
                48.4, 15.9).spots()),
                new Border("main north", Follows.GRADUAL, 40, new Line(50, 8.7, 50.2, 9.6, 50.5, 10.3, 50.3, 11,
                50, 11.6).spots()),
                new Border("bohemia west", Follows.GRADUAL, 30, new Line(50, 11.6, 49.5, 12.2, 49, 12.5).spots()),
                new Border("vogtland", Follows.GRADUAL, 30, new Line(50, 11.6, 50.4, 11.9, 50.7, 12.3).spots()),
                new Border("uplands north", Follows.FOOT, 0, new Line(51.5, 8.2, 52, 8, 52.3, 8.4, 52.3, 9.3,
                52.2, 10.2, 52, 11, 51.5, 11.6, 51, 12, 50.7, 12.3).spots()),
                new Border("ore mountains north", Follows.FOOT, 0, new Line(50.7, 12.3, 50.9, 13.2, 51.1, 14.2,
                51.1, 15.4, 51, 16, 50.6, 16.8, 50.2, 17.4, 49.8, 17.6, 49.55, 17.8).spots()),
                new Border("bohemia north", Follows.FOOT, 0, new Line(50, 11.6, 50.2, 12.6, 50.5, 13.5, 50.7, 14.4,
                50.5, 15.8, 50.2, 16.5, 49.9, 16.9, 49.4, 17.2).spots()),
                new Border("young ice", Follows.GRADUAL, 40, new Line(54.3, 9.7, 53.9, 10.3, 53.3, 11.3, 52.8, 12.6,
                52.3, 13.6, 52.2, 14.8, 52.2, 16.3, 52.4, 17.8, 52.7, 19.2, 53.3, 20.5, 53.7, 21.9).spots()),
                new Border("oder", Follows.GRADUAL, 60, new Line(52.2, 14.8, 51.6, 14.8, 51.1, 15.4).spots()),
                new Border("malopolska north", Follows.GRADUAL, 40, new Line(50.6, 16.8, 50.6, 17.8, 50.9, 18.7,
                51.2, 19.8, 51.5, 21.2, 51.6, 22.4, 51.3, 23.2).spots()));
    }
}
