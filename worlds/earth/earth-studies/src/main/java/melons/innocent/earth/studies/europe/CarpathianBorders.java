package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines the lands of the Carpathians is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record CarpathianBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("alps east", Follows.EDGE, 0, new Line(48.25, 16.35, 47.8, 16.15, 47.4, 16.4, 47, 15.9,
                46.7, 15.9, 46.5, 15.4, 46.25, 14.8, 46, 14.3, 45.8, 14, 45.6, 13.65).spots()),
                new Border("moravia", Follows.EDGE, 0, new Line(48.25, 16.35, 48.4, 15.9, 48.8, 16.1, 49.1, 16.5,
                49.4, 17.2, 49.55, 17.8).spots()),
                new Border("carpathians north", Follows.EDGE, 0, new Line(49.55, 17.8, 49.75, 18.6, 49.85, 19.5,
                49.95, 20.6, 49.75, 21.8, 49.5, 22.6, 49.1, 23.5, 48.6, 24.4, 48.1, 25.1, 47.5, 25.9, 46.9, 26.4,
                46.2, 26.9, 45.7, 27).spots()),
                new Border("danube delta", Follows.EDGE, 0, new Line(45.7, 27, 45.4, 28.1, 45.25, 28.9,
                45.4, 29.9).spots()),
                new Border("little carpathians", Follows.FOOT, 0, new Line(49.55, 17.8, 49.1, 17.7, 48.7, 17.4,
                48.15, 17.1, 48.4, 18, 48.3, 18.8, 48.2, 19.4, 48.2, 20, 48.45, 21, 48.65, 21.8, 48.8, 22.4,
                48.3, 23, 47.9, 23.4).spots()),
                new Border("bukovec", Follows.GRADUAL, 30, new Line(48.8, 22.4, 49.1, 22.6, 49.5, 22.6).spots()),
                new Border("bakony", Follows.GRADUAL, 40, new Line(48.3, 18.8, 47.75, 18.6, 47.2, 17.5, 46.9, 16.7,
                46.7, 15.9).spots()),
                new Border("danube", Follows.RIVER, 0, new Line(48.3, 18.8, 47.8, 18.95, 47.2, 18.9, 46.4, 18.8,
                45.9, 18.8, 45.3, 19.1, 44.95, 20.1, 44.8, 20.5).spots()),
                new Border("apuseni west", Follows.FOOT, 0, new Line(47.9, 23.4, 47.6, 22.8, 47.2, 22.4,
                46.5, 21.95, 45.9, 22, 45.2, 21.6, 44.8, 21.4).spots()),
                new Border("morava mouth", Follows.GRADUAL, 20, new Line(44.8, 20.5, 44.8, 21.4).spots()),
                new Border("transylvania east", Follows.FOOT, 0, new Line(47.9, 23.4, 47.4, 24.4, 46.8, 25,
                46.2, 25.4, 45.8, 25.3).spots()),
                new Border("transylvania south", Follows.FOOT, 0, new Line(45.8, 25.3, 45.75, 24.4, 45.8, 23.6,
                45.9, 22).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("prahova", Follows.GRADUAL, 30, new Line(45.8, 25.3, 45.6, 25.9, 45.7, 27).spots()),
                new Border("walachia north", Follows.FOOT, 0, new Line(45.7, 27, 45.2, 26.3, 45.1, 25.3, 45.1, 24.2,
                45, 23, 44.7, 22.6).spots()),
                new Border("iron gates", Follows.GRADUAL, 20, new Line(44.7, 22.6, 44.6, 22, 44.8, 21.4).spots()),
                new Border("balkan north", Follows.FOOT, 0, new Line(44.7, 22.6, 44.2, 22.5, 43.6, 22.8, 43.2, 23.6,
                43, 24.6, 42.95, 25.6, 42.9, 26.6, 42.8, 27.6, 42.75, 28).spots()),
                new Border("dobruja west", Follows.RIVER, 0, new Line(45.4, 28.1, 44.8, 27.95, 44.3, 28,
                44.1, 27.3).spots()),
                new Border("dobruja south", Follows.GRADUAL, 40, new Line(44.1, 27.3, 43.9, 28,
                43.75, 28.7).spots()),
                new Border("sava south", Follows.FOOT, 0, new Line(46, 14.3, 45.7, 15.3, 45.3, 16.2, 45, 17,
                44.95, 17.9, 44.7, 18.8, 44.6, 19.6, 44.8, 20.5).spots()));
    }
}
