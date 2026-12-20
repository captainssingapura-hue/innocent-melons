package melons.innocent.grounds.roads;

import melons.innocent.core.faces.Patch;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Strip;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.dressing.CommonDressing;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Where a road winds round over itself each of its turns has its own lines on it, and none of another's. */
class PaintedTest {

    private static final int TURNS = 3;
    private static final double RISE = 1_600;
    private static final double INNER = 5_660;
    private final Lanes lanes = new Lanes(75, List.of(375.0), 225);

    /**
     * A pavement round and round to the left. Its places do not come to lie over each other from turn to turn, and nor
     * do a road's.
     */
    private Strip pavement() {
        final List<Spot> left = new ArrayList<>();
        final List<Spot> right = new ArrayList<>();
        for (double degrees = 0; degrees <= 360 * TURNS; degrees += 3.7) {
            final double turned = Math.toRadians(-degrees);
            final double high = RISE * degrees / 360;
            left.add(new Spot(INNER * Math.sin(turned), high, INNER * Math.cos(turned)));
            right.add(new Spot((INNER + lanes.width()) * Math.sin(turned), high, (INNER + lanes.width()) * Math.cos(
                    turned)));
        }
        return new Strip(left, right);
    }

    @Test
    void eachTurnHasItsOwnLinesAndNoOther() {
        final Strip pavement = pavement();
        final List<Patch> paint = new Painted(pavement, lanes, new CommonDressing().dressing().marks(), 0).sheets()
                .stream().flatMap(sheet -> sheet.patches().stream()).toList();
        double painted = 0;
        for (final Patch patch : paint) {
            final List<Spot> corners = patch.corners();
            painted += corners.get(1).minus(corners.get(0)).cross(corners.get(2).minus(corners.get(0))).length() / 2
                    + corners.get(2).minus(corners.get(0)).cross(corners.get(3).minus(corners.get(0))).length() / 2;
        }
        final double length = pavement.along().getLast();
        // a line along either side of its one lane, fifteen centimetres wide, as long as it is there
        final double middle = INNER + lanes.width() / 2;
        final double lines = 15 * length * (INNER + 82.5 + INNER + 442.5) / middle;
        assertEquals(1, painted / lines, 0.01, "as much paint as its lines take, and no more");
    }
}
