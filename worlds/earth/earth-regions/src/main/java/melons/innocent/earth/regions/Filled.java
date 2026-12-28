package melons.innocent.earth.regions;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Region;
import melons.innocent.earth.studies.Study;

import java.util.ArrayList;
import java.util.List;

/**
 * A study's regions filled in: from each region's seeds outward as far as its borders and the sea.
 *
 * @param ground the land round it
 * @param study  the study
 * @param of     whose each cell is: the region's number and one more, or nothing where it is no region's
 * @param gaps   what is wrong with its borders: regions that run together, or out of the study
 */
record Filled(Ground ground, Study study, byte[] of, List<String> gaps) {

    private static final int[][] FOUR = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
    private static final byte OUTSIDE = -1;
    private static final byte WALL = -2;
    private static final byte SEA = Cells.SEA;
    /** So many cells shut in by borders are what was left over between two; more are land the study is not about. */
    private static final int LITTLE = 1_000;

    /** That of {@code study}. */
    Filled(final Ground ground, final Study study) {
        this(ground, study, new byte[ground.cells()], new ArrayList<>());
        for (int cell = 0; cell < of.length; cell++) {
            of[cell] = ground.sea(cell) ? SEA : 0;
        }
        study.borders().forEach(this::wall);
        for (int number = 0; number < study.regions().size(); number++) {
            for (final Spot seed : study.regions().get(number).seeds()) {
                region(number, ground.cell(seed));
            }
        }
        for (int cell = 0; cell < of.length; cell++) {
            if (ground.edge(cell) && of[cell] == 0) {
                spread(cell, OUTSIDE);
            }
        }
        for (int cell = 0; cell < of.length; cell++) {
            if (of[cell] == 0) {
                final Reached shutIn = spread(cell, OUTSIDE);
                if (shutIn.size() <= LITTLE) {
                    shutIn.all().forEach(one -> of[one] = WALL);
                }
            }
        }
        closed();
    }

    /** Whose each cell is, with no more of the ground than where it is. */
    Cells cells() {
        return new Cells((int) Math.round(ground.north() * Cells.TO_A_DEGREE), (int) Math.round(ground.west()
                * Cells.TO_A_DEGREE), ground.rows(), ground.columns(), of);
    }

    private void wall(final Border border) {
        new Drawn(border.line()).over(ground).filter(cell -> of[cell] != SEA).forEach(cell -> of[cell] = WALL);
    }

    private void region(final int number, final int seed) {
        final Region region = study.regions().get(number);
        if (of[seed] > 0) {
            if (of[seed] != number + 1) {
                gaps.add(region.name() + " and " + study.regions().get(of[seed] - 1).name() + " run together");
            }
        } else if (of[seed] != 0) {
            gaps.add(region.name() + " has a seed " + (of[seed] == SEA ? "in the sea" : "on a border"));
        } else if (spread(seed, (byte) (number + 1)).all().anyMatch(ground::edge)) {
            gaps.add(region.name() + " runs out of the study");
        }
    }

    /** All that is joined to a cell taken, and which cells those are. */
    private Reached spread(final int from, final byte taken) {
        final Reached all = new Reached();
        all.add(from);
        of[from] = taken;
        for (int next = 0; next < all.size(); next++) {
            final int cell = all.get(next);
            for (final int[] way : FOUR) {
                final int beside = ground.beside(cell, way[0], way[1]);
                if (beside >= 0 && of[beside] == 0) {
                    of[beside] = taken;
                    all.add(beside);
                }
            }
        }
        return all;
    }

    /** The cells under the borders, and what little is shut in between two of them, given to the nearest region. */
    private void closed() {
        final Reached next = new Reached();
        for (int cell = 0; cell < of.length; cell++) {
            if (of[cell] > 0 && byWall(cell)) {
                next.add(cell);
            }
        }
        for (int one = 0; one < next.size(); one++) {
            final int cell = next.get(one);
            for (final int[] way : FOUR) {
                final int beside = ground.beside(cell, way[0], way[1]);
                if (beside >= 0 && of[beside] == WALL) {
                    of[beside] = of[cell];
                    next.add(beside);
                }
            }
        }
    }

    private boolean byWall(final int cell) {
        for (final int[] way : FOUR) {
            final int beside = ground.beside(cell, way[0], way[1]);
            if (beside >= 0 && of[beside] == WALL) {
                return true;
            }
        }
        return false;
    }
}
