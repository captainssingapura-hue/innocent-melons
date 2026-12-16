package melons.innocent.testkit;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Materials;

import java.util.ArrayList;
import java.util.List;

/**
 * A site laid out round the ground a thing stands on: what the land is of, and what is laid on that, each layer over
 * the ones before it. The thing's front is toward along. Nothing in it is by chance: the same ground gives the same
 * site.
 *
 * @param site  what is laid out
 * @param under the ground the thing stands on
 * @param in    how far across its way in is
 * @param reach how far the land goes from the middle of all
 */
record LaidOut(Site site, Plot under, double in, double reach) {

    /** How wide a block of a city is at least, and a street; how far a block's pavement is before the thing. */
    private static final double BLOCK = 6_000;
    private static final double STREET = 1_200;
    private static final double BEFORE = 1_300;
    private static final double KERB = 15;
    private static final double PAVEMENT = 400;
    /** A line of a street's middle: so long, so wide, from one to the next, and how far off they are still drawn. */
    private static final double DASH = 300;
    private static final double LINE = 12;
    private static final double APART = 900;
    private static final double SEEN = 40_000;
    /** A field: so wide and so deep. */
    private static final double FIELD_WIDE = 5_500;
    private static final double FIELD_DEEP = 4_000;

    /**
     * Some of the ground laid with one material.
     *
     * @param of    the material
     * @param plots where it lies
     */
    record Layer(Material of, List<Plot> plots) {
    }

    /** What the land is of that all else is laid on. */
    Material land() {
        return switch (site) {
            case CITY -> new Materials.Asphalt();
            case EARTH -> new Materials.Topsoil();
            case SAND -> new Materials.Sand();
            case RULED, VILLAGE, COURT, PARK -> new Materials.Turf();
        };
    }

    /** What is laid on the land, the lowest first. */
    List<Layer> layers() {
        return switch (site) {
            case CITY -> city();
            case VILLAGE -> village();
            case COURT -> court();
            case PARK -> park();
            case RULED, EARTH, SAND -> List.of();
        };
    }

    /** The block the thing is in: round it, and no smaller than a block is. */
    private Plot block() {
        final double aside = Math.max(BEFORE, (BLOCK - under.right() + under.left()) / 2);
        final double front = under.front() + BEFORE;
        return new Plot(under.left() - aside, under.right() + aside, Math.min(under.back() - BEFORE, front - BLOCK),
                front);
    }

    private List<Layer> city() {
        final Plot block = block();
        final double across = block.right() - block.left() + STREET;
        final double along = block.front() - block.back() + STREET;
        final List<Plot> blocks = new ArrayList<>();
        final List<Plot> lawns = new ArrayList<>();
        final List<Plot> lots = new ArrayList<>();
        final int many = (int) (reach / Math.min(across, along)) + 1;
        for (int row = -many; row <= many; row++) {
            for (int column = -many; column <= many; column++) {
                final Plot one = block.moved(column * across, row * along);
                if (one.reach() < reach) {
                    blocks.add(one);
                    final int kind = Math.floorMod(column * 7 + row * 11, 5);
                    if ((row != 0 || column != 0) && kind < 4) {
                        (kind < 2 ? lawns : lots).add(one.out(-PAVEMENT));
                    }
                }
            }
        }
        return List.of(new Layer(new Materials.RoadPaint(), lines(block, across, along)),
                new Layer(new Materials.DressedStone(), blocks),
                new Layer(new Materials.Concrete(), blocks.stream().map(one -> one.out(-KERB)).toList()),
                new Layer(new Materials.Turf(), lawns), new Layer(new Materials.Gravel(), lots));
    }

    /** The broken lines down the middles of the streets near the thing, none where two streets cross. */
    private List<Plot> lines(final Plot block, final double across, final double along) {
        final List<Plot> lines = new ArrayList<>();
        final double far = Math.min(SEEN, reach / 2);
        for (int row = (int) (-far / along); row <= far / along; row++) {
            for (int column = (int) (-far / across); column <= far / across; column++) {
                final Plot one = block.moved(column * across, row * along);
                final double before = one.front() + STREET / 2;
                for (double at = one.left() + DASH; at + DASH < one.right(); at += APART) {
                    lines.add(new Plot(at, at + DASH, before - LINE / 2, before + LINE / 2));
                }
                final double beside = one.right() + STREET / 2;
                for (double at = one.back() + DASH; at + DASH < one.front(); at += APART) {
                    lines.add(new Plot(beside - LINE / 2, beside + LINE / 2, at, at + DASH));
                }
            }
        }
        return lines;
    }

    private List<Layer> village() {
        final double lane = under.front() + BEFORE;
        final double far = reach * 0.7;
        final Plot yard = new Plot(under.left() - PAVEMENT, under.right() + PAVEMENT, under.back() - PAVEMENT, lane);
        final Plot kept = new Plot(yard.left() - BLOCK / 4, yard.right() + BLOCK / 4, yard.back() - BLOCK / 4,
                lane + BLOCK / 4);
        final List<Plot> fields = new ArrayList<>();
        final int many = (int) (far / FIELD_DEEP);
        for (int row = -many; row <= many; row++) {
            for (int column = -many; column <= many; column++) {
                final double back = lane + row * FIELD_DEEP;
                final Plot field = new Plot(column * FIELD_WIDE, (column + 1) * FIELD_WIDE, back,
                        back + FIELD_DEEP).out(-PAVEMENT);
                if (Math.floorMod(column * 5 + row * 3, 7) < 3 && !field.meets(kept) && field.reach() < far) {
                    fields.add(field);
                }
            }
        }
        fields.add(yard);
        return List.of(new Layer(new Materials.Topsoil(), fields),
                new Layer(new Materials.Gravel(), List.of(new Plot(-far, far, lane, lane + PAVEMENT))));
    }

    private List<Layer> court() {
        final Plot court = new Plot(under.left() - BEFORE, under.right() + BEFORE, under.back() - BEFORE,
                under.front() + 2 * BEFORE);
        return List.of(new Layer(new Materials.Gravel(), List.of(court.out(2 * BEFORE))),
                new Layer(new Materials.DressedStone(), List.of(court, way(court.front(), PAVEMENT))));
    }

    private List<Layer> park() {
        final double across = under.front() + 2 * BEFORE;
        return List.of(new Layer(new Materials.Gravel(), List.of(under.out(PAVEMENT / 2),
                way(under.front(), PAVEMENT / 2), new Plot(-reach / 2, reach / 2, across, across + PAVEMENT))));
    }

    /** A way up to the thing, to where its way in is: so wide to each side, beginning {@code from}. */
    private Plot way(final double from, final double half) {
        return new Plot(in - half, in + half, from, Math.max(from, reach / 2));
    }
}
