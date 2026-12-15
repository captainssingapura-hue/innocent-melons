package com.example.fxsuite.vulkan.onfoot;

import melons.innocent.core.rest.Box;
import melons.innocent.core.rest.Ellipsoid;
import melons.innocent.core.rest.Rigid;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The trials a walk on the core's walker can be made with, chosen as the walk begins. Each is for trying one
 * thing:
 *
 * <ul>
 * <li>{@code single}: one figure, of the kind said, with a few melons and small boxes lying about and coming down,
 * to try how loose things go;</li>
 * <li>{@code few}: the four kinds of figure abreast, to see a movement of the legs with empty hands, one hand
 * taken, both taken and no hands at all;</li>
 * <li>{@code crowd}: many figures in ranks, to try how fast it all goes.</li>
 * </ul>
 *
 * <p>A new trial is one more case in {@link #of} and a method that makes it; nothing else learns of it.
 *
 * @param test   which trial: {@code single}, {@code few} or {@code crowd}
 * @param figure the kind of the one figure, in the single trial: bare, sword, melon or gun
 * @param crowd  how many figures, in the crowd
 */
public record Trials(String test, String figure, int crowd) {

    /** How far apart figures are set down, and how many stand in a rank of the crowd. */
    private static final double APART = 150;
    private static final int RANK = 6;

    /** How dense a melon and a box of timber are, in kilograms a cubic metre. */
    private static final double RIND = 960;
    private static final double TIMBER = 600;

    /** What {@code -Dbench.test=}, {@code -Dbench.figure=} and {@code -Dbench.crowd=} say; the few, unless said. */
    public Trials() {
        this(System.getProperty("bench.test", "few"), System.getProperty("bench.figure", "bare"),
                Integer.getInteger("bench.crowd", 24));
    }

    /** The trial chosen. */
    public Trial of() {
        return switch (test.trim().toLowerCase(Locale.ROOT)) {
            case "single" -> single();
            case "few" -> few();
            case "crowd" -> thronged();
            default -> throw new IllegalArgumentException("a walk is tried as single, few or crowd, not " + test);
        };
    }

    /** One figure, and loose things round it: melons and small boxes, on the ground, stacked and let go from above. */
    private Trial single() {
        final List<Trial.Scattered> strewn = new ArrayList<>();
        strewn.add(new Trial.Scattered(melon("a melon on the ground"), -120, 14, 250));
        strewn.add(new Trial.Scattered(melon("a melon let go from overhead"), 60, 320, 330));
        strewn.add(new Trial.Scattered(melon("a melon let go from high up"), -200, 600, 420));
        strewn.add(new Trial.Scattered(box("a box on the ground"), 150, 15, 260));
        strewn.add(new Trial.Scattered(box("a box stood on it"), 150, 45, 260));
        strewn.add(new Trial.Scattered(box("a box let go over them"), 158, 260, 262));
        strewn.add(new Trial.Scattered(box("a box let go from high up"), -40, 500, 480));
        return new Trial("one figure, with melons and small boxes loose", Kind.BARE.said(figure), List.of(), strewn);
    }

    /** The four kinds abreast: the walk's own bare-handed, then a sword, a melon and the gun's legs. */
    private Trial few() {
        return new Trial("four figures abreast", Kind.BARE, List.of(new Trial.Figure(Kind.SWORD, APART, 0),
                new Trial.Figure(Kind.MELON, 2 * APART, 0), new Trial.Figure(Kind.GUN, 3 * APART, 0)), List.of());
    }

    /** Many figures in ranks of six, every kind in turn. */
    private Trial thronged() {
        final List<Trial.Figure> beside = new ArrayList<>();
        for (int place = 1; place < Math.max(1, crowd); place++) {
            beside.add(new Trial.Figure(Kind.values()[place % Kind.values().length], APART * (place % RANK),
                    APART * (place / RANK)));
        }
        return new Trial(Math.max(1, crowd) + " figures in ranks", Kind.BARE, beside, List.of());
    }

    private Rigid melon(final String name) {
        return new Rigid(name, new Ellipsoid(36, 28, 26), RIND);
    }

    private Rigid box(final String name) {
        return new Rigid(name, new Box(30, 30, 30), TIMBER);
    }
}
