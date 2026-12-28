package melons.innocent.earth.regions.text;

import java.util.List;

/**
 * A stretch of the way round a region that has the same beside it all along.
 *
 * @param beside whose the cells beside it are, as {@link melons.innocent.earth.regions.Cells#of} has it: a region's
 *               number and one more, the sea, or 0 where they are no region's
 * @param steps  the way along it
 */
record Side(int beside, List<Step> steps) {

    Side {
        steps = List.copyOf(steps);
    }

    /** How many rows down it goes from its beginning to its end. */
    int down() {
        return steps.stream().mapToInt(step -> step.way().down() * step.far()).sum();
    }

    /** How many columns across. */
    int across() {
        return steps.stream().mapToInt(step -> step.way().across() * step.far()).sum();
    }
}
