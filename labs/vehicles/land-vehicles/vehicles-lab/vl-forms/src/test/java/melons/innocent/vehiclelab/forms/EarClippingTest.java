package melons.innocent.vehiclelab.forms;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** That an outline with holes in it is cut into triangles whole, however its holes lie. */
class EarClippingTest {

    private final Outlines outlines = new Outlines(20);

    /** The hole's furthest point and the outline's nearest in line with it are on either side of the hole. */
    @Test
    void aHoleNearOneEndOfALongArm() {
        final List<Spot> arm = List.of(new Spot(-0.85, 0), new Spot(0, -0.85), new Spot(2.6, 0), new Spot(2.6, 0.5),
                new Spot(0, 0.85));
        whole(arm, List.of(new Outlines(16).circle(new Spot(0, 0), 0.4)));
    }

    /** Four bores in a row, and two small holes beside each: many of them joined to the same spots. */
    @Test
    void aRowOfBoresWithSmallHolesBesideThem() {
        final List<List<Spot>> holes = new ArrayList<>();
        for (int k = 0; k < 4; k++) {
            holes.add(outlines.circle(new Spot(9.05, 5.79 + 11.506 * k), 0.8));
            holes.add(outlines.circle(new Spot(9.04, 10.75 + 11.506 * k), 0.8));
        }
        for (int k = 0; k < 4; k++) {
            holes.add(outlines.circle(new Spot(0, 7.953 + 11.506 * k), 5.36));
        }
        whole(List.of(new Spot(-7.4, 0), new Spot(10.3, 0), new Spot(10.3, 50.4), new Spot(-7.4, 50.4)), holes);
    }

    private void whole(final List<Spot> outline, final List<List<Spot>> holes) {
        final EarClipping cut = new EarClipping(outline, holes);
        final List<Spot> spots = cut.spots();
        final List<Integer> triangles = cut.triangles();
        double left = area(outline);
        for (final List<Spot> hole : holes) {
            left -= area(hole);
        }
        double made = 0;
        for (int k = 0; k < triangles.size(); k += 3) {
            made += area(triangles.subList(k, k + 3).stream().map(spots::get).toList());
        }
        assertEquals(left, made, 1e-6);
        assertEquals(spots.size() + 2 * holes.size() - 2, triangles.size() / 3);
    }

    private double area(final List<Spot> loop) {
        double twice = 0;
        for (int k = 0; k < loop.size(); k++) {
            twice += new Spot(0, 0).turn(loop.get(k), loop.get((k + 1) % loop.size()));
        }
        return Math.abs(twice) / 2;
    }
}
