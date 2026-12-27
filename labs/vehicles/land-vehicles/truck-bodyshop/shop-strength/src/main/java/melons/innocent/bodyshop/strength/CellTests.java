package melons.innocent.bodyshop.strength;

import melons.innocent.bodyshop.spec.Place;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.parts.core.Material;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A safety cell tested as UN Regulation 29 has a heavy truck's cab tested, worked out from its bars alone: its glass,
 * its doors, its sheet and the plates in its corners, which all help, left out. Its floor is held where the cab's
 * mounts are.
 *
 * @param cell   its figures
 * @param metal  what it is made of
 * @param joints how much of its strength the metal keeps by a joint
 */
public record CellTests(SafetyCell cell, Material metal, double joints) {

    /** What the roof's edge is struck with from the side, and the windscreen pillars from ahead, in joules. */
    public static final double SIDE = 17_600;
    public static final double PILLARS = 29_400;
    /** The most a roof is pressed down with, however much the front axle may carry, in newtons. */
    public static final double MOST = 98_000;
    /** How far from upright what strikes the roof is, in degrees. */
    private static final double SLANTED = 20;
    private static final double FAR = 60;

    /** Struck along the right edge of its roof, by a flat face that leans in {@link #SLANTED} degrees. */
    public Pushed side() {
        final double lean = Math.toRadians(SLANTED);
        return pushed(List.of("right roof rail"), new Place(-Math.cos(lean), -Math.sin(lean), 0), FAR);
    }

    /** Struck from ahead halfway up both windscreen pillars. */
    public Pushed pillars() {
        final Skeleton skeleton = new Skeleton(cell);
        final Map<Integer, Double> at = new LinkedHashMap<>();
        for (final String side : List.of("right ", "left ")) {
            final List<Integer> along = skeleton.along(side + "windscreen pillar");
            at.put(along.get(along.size() / 2), 0.5);
        }
        return new Push(skeleton, metal, joints, skeleton.held()).until(at, new Place(0, 0, -1), FAR);
    }

    /** Pressed straight down on both edges of its roof. */
    public Pushed roof() {
        return pushed(List.of("right roof rail", "left roof rail"), new Place(0, -1, 0), 5);
    }

    /** Pushed evenly along the bars called {@code names}. */
    private Pushed pushed(final List<String> names, final Place way, final double far) {
        final Skeleton skeleton = new Skeleton(cell);
        final Map<Integer, Double> at = new LinkedHashMap<>();
        double all = 0;
        for (final String name : names) {
            final List<Integer> along = skeleton.along(name);
            for (int k = 1; k < along.size(); k++) {
                final double half = skeleton.nodes().get(along.get(k)).minus(skeleton.nodes().get(along.get(k - 1)))
                        .length() / 2;
                at.merge(along.get(k - 1), half, Double::sum);
                at.merge(along.get(k), half, Double::sum);
                all += 2 * half;
            }
        }
        final double whole = all;
        at.replaceAll((node, share) -> share / whole);
        return new Push(skeleton, metal, joints, skeleton.held()).until(at, way, far);
    }
}
