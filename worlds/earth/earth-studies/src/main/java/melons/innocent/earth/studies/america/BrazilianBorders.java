package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the Brazilian Highlands and the lands round them is divided by: drawn from general knowledge, good to
 * some 20 to 60 km.
 */
record BrazilianBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("amazon", Follows.EDGE, 0, new Line(-17.9, -63.5, -16.5, -62.3, -15.3, -60.3, -14.3, -60,
                -13, -60.6, -12, -62.6, -10.8, -64.3, -9.3, -64.6, -8.5, -62.8, -7.5, -60.5, -6.3, -58.3, -5, -56.8,
                -4, -54.8, -3.3, -52.3, -3.2, -49.8, -2.2, -48.6, -1.2, -46.8, -0.6, -46.3).spots()),
                new Border("chaco", Follows.EDGE, 0, new Line(-17.9, -63.5, -18.7, -61.3, -19.3, -59.3,
                -20.3, -58.2, -22.2, -57.8, -23.8, -57.2, -25.3, -57.3, -26.9, -58.2, -28.5, -59, -30.5, -59.7,
                -32, -60.7, -33.5, -59.5, -34.3, -58.4, -35.5, -56, -36.5, -54.5).spots()),
                new Border("parecis north", Follows.FOOT, 0, new Line(-13, -60.6, -12.2, -59.5, -12.2, -57.5,
                -12.5, -55.5, -12.8, -53.5).spots()),
                new Border("parecis south", Follows.FOOT, 0, new Line(-14.3, -60, -14.4, -58.3, -14.3, -56.5,
                -15, -55.2, -15.2, -53.5).spots()),
                new Border("parecis east", Follows.GRADUAL, 40, new Line(-12.8, -53.5, -14, -53.4,
                -15.2, -53.5).spots()),
                new Border("pantanal east", Follows.FOOT, 0, new Line(-15.3, -60.3, -16, -58.3, -16.2, -56.3,
                -17.2, -54.8, -18.6, -54.6, -20, -55, -21, -56.2, -22.2, -57.8).spots()),
                new Border("cuiaba west", Follows.GRADUAL, 40, new Line(-15.3, -60.3, -14.3, -60).spots()),
                new Border("parana basin north", Follows.FOOT, 0, new Line(-16.2, -56.3, -15.5, -55.2, -15.2, -53.5,
                -16, -52, -17, -51, -17.8, -49.8, -18.5, -48.5, -19.8, -47.5).spots()),
                new Border("parana basin east", Follows.FOOT, 0, new Line(-19.8, -47.5, -21, -47.6, -22.2, -48,
                -23, -48.8, -24, -49.9, -25.3, -50.5, -26.8, -50.4, -28, -49.6, -28.9, -49.9, -29.6, -50.8,
                -29.7, -52.5, -29.6, -54, -29.2, -55.5, -28, -56.3).spots()),
                new Border("parana basin west", Follows.GRADUAL, 40, new Line(-21, -56.2, -22.3, -55.6, -24, -55,
                -25.8, -55.6, -27.3, -56, -28, -56.3).spots()),
                new Border("mesopotamia", Follows.GRADUAL, 60, new Line(-28, -56.3, -28, -57.5,
                -26.9, -58.2).spots()),
                new Border("lower edge of the first plateau", Follows.FOOT, 0, new Line(-19.8, -47.5, -21.5, -46.8,
                -22.8, -47.2, -23.7, -48, -24.9, -49.3, -26.4, -49.7, -28, -49.6).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("rio grande plain", Follows.GRADUAL, 40, new Line(-29.7, -52.5, -30.6, -52, -31.8, -52.8,
                -33, -53.8, -34.2, -54.6, -34.9, -55.3, -35.6, -55.5).spots()),
                new Border("uruguay north", Follows.GRADUAL, 60, new Line(-29.6, -54, -30.6, -55.4, -30.3, -57,
                -30.5, -59.7).spots()),
                new Border("parnaiba west", Follows.FOOT, 0, new Line(-2.2, -48.6, -3.8, -48.6, -5.3, -48,
                -7, -47.6, -9, -47.3, -10.5, -46.7).spots()),
                new Border("tocantins north", Follows.GRADUAL, 60, new Line(-12.8, -53.5, -11, -53, -9, -52.5,
                -7.5, -50.6, -5.3, -49.6, -3.8, -48.6).spots()),
                new Border("tocantins south", Follows.FOOT, 0, new Line(-15.2, -53.5, -15.4, -52, -14.6, -51,
                -14, -49.6, -13, -48.6, -12.5, -47, -13, -46.3).spots()),
                new Border("goias south", Follows.GRADUAL, 60, new Line(-13, -46.3, -14.5, -46.3, -16, -46.4,
                -17.5, -46.8, -19, -47, -19.8, -47.5).spots()),
                new Border("sao francisco tableland west", Follows.FOOT, 0, new Line(-10.5, -46.7, -11.5, -46.6,
                -13, -46.3).spots()),
                new Border("chapadas east", Follows.GRADUAL, 60, new Line(-10.5, -46.7, -9.8, -45, -9.4, -43.4,
                -8, -42, -6.5, -41, -4.8, -41, -3.6, -41.1, -2.9, -41.3).spots()),
                new Border("maranhao coast", Follows.GRADUAL, 40, new Line(-1.2, -46.8, -2.6, -45.7, -3.4, -44.5,
                -3.3, -42.8, -3.6, -41.1).spots()),
                new Border("sao francisco east", Follows.FOOT, 0, new Line(-9.4, -43.4, -10.5, -42.7, -12, -42.9,
                -13.5, -43.3, -15, -43.7, -16.5, -44.2, -18, -44.3, -19.3, -44.7).spots()),
                new Border("sao francisco south", Follows.GRADUAL, 60, new Line(-19.3, -44.7, -19.8, -46,
                -19.8, -47.5).spots()),
                new Border("espinhaco east", Follows.FOOT, 0, new Line(-9.4, -43.4, -9.9, -41, -11, -40.4,
                -12.5, -40.9, -14, -41.3, -15.5, -42.2, -17, -42.8, -18.5, -43.3, -20, -43.4, -20.3, -44.2,
                -19.3, -44.7).spots()));
    }

    private List<Border> third() {
        return List.of(
                new Border("coast tablelands west", Follows.FOOT, 0, new Line(-3.6, -41.1, -4, -39.5, -4.6, -38,
                -5.6, -36.3, -6.8, -35.6, -8.2, -35.6, -9.6, -36.6, -11, -37.8, -12.6, -38.9, -14.4, -39.6,
                -16, -39.9, -17.6, -40.2, -19, -40.4, -20.4, -41, -21.6, -41.8, -22.4, -42.6, -22.9, -44,
                -23.7, -45.8, -24.4, -47.6, -25.4, -48.7, -27, -48.9, -28.3, -49.1, -28.9, -49.9).spots()),
                new Border("borborema south", Follows.GRADUAL, 40, new Line(-9.6, -36.6, -9, -38.3, -8.9, -40,
                -9.9, -41).spots()),
                new Border("chapadas and coast", Follows.GRADUAL, 20, new Line(-2.9, -41.3, -2.6, -41.4).spots()));
    }
}
