package com.example.fxsuite.building;

import com.example.fxsuite.avatar.build.Material;
import com.example.fxsuite.avatar.build.Point;
import com.example.fxsuite.avatar.build.Role;
import com.example.fxsuite.avatar.build.Solid;
import melons.innocent.lifts.spec.Bank;
import melons.innocent.lifts.spec.Landing;
import melons.innocent.lifts.spec.Opening;
import melons.innocent.lifts.spec.Shaft;
import melons.innocent.lifts.spec.Stated;
import melons.innocent.lifts.spec.Well;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A shaft of three storeys that is as it is said, turned and moved, and the same with one thing wrong at a time. */
class WellHeldTest {

    private static final double STOREY = 300;
    private static final double WALL = 15;

    private final List<Solid> solids = new ArrayList<>();

    private Well well(final double over, final double turned) {
        return new Well("the well", 500, -200, turned, WALL, new Bank(new Shaft(200, 200, over),
                List.of(new Landing("1", 20), new Landing("2", 20 + STOREY), new Landing("3", 20 + 2 * STOREY)), 1,
                new Stated(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                        Optional.of(new Opening(90, 210)))));
    }

    /** A box in the well's own frame, put where that is. */
    private void box(final double turned, final double x0, final double x1, final double z0, final double z1,
                     final double y0, final double y1) {
        final double cos = Math.cos(Math.toRadians(turned));
        final double sin = Math.sin(Math.toRadians(turned));
        final List<Point> corners = new ArrayList<>();
        for (int corner = 0; corner < 8; corner++) {
            final double x = (corner & 1) == 0 ? x0 : x1;
            final double z = (corner & 2) == 0 ? z0 : z1;
            corners.add(new Point(500 + cos * x + sin * z, -200 - sin * x + cos * z, (corner & 4) == 0 ? y0 : y1));
        }
        solids.add(new Solid("a box", Role.WALL, Material.CONCRETE, corners));
    }

    /** The shaft's walls, its openings 90 by 210 at three storeys, and a floor before each. */
    private void built(final double turned) {
        solids.clear();
        final double top = 20 + 3 * STOREY;
        box(turned, -115, 115, -115, -100, 0, top);
        box(turned, -115, -100, -100, 115, 0, top);
        box(turned, 100, 115, -100, 115, 0, top);
        box(turned, -100, -45, 100, 115, 0, top);
        box(turned, 45, 100, 100, 115, 0, top);
        for (int at = 0; at < 3; at++) {
            final double high = 20 + at * STOREY;
            box(turned, -45, 45, 100, 115, high + 210, high + STOREY - 20);
            box(turned, -300, 300, 100, 600, high - 20, high);
        }
    }

    private List<String> problems(final double over, final double turned) {
        return new WellHeld(well(over, turned), solids).problems();
    }

    @Test
    void oneThatIsAsItIsSaidHoldsHoweverItIsTurned() {
        for (final double turned : new double[] {0, 90, 180, -90, 30, 217}) {
            built(turned);
            assertEquals(List.of(), problems(1_000, turned), turned + " degrees");
        }
    }

    @Test
    void whateverIsWrongIsSaid() {
        for (final double turned : new double[] {0, 30}) {
            // a floor that runs on through the shaft, as a block of flats' does
            built(turned);
            box(turned, -300, 300, -300, 100, 300, 320);
            wrong("something in the shaft", turned, 1_000);
            // the same slantwise, by one corner only
            built(turned);
            box(turned, 90, 300, -300, -90, 300, 320);
            wrong("something in the shaft", turned, 1_000);
            // a ceiling lower over the highest landing than is said
            built(turned);
            box(turned, -115, 115, -115, 115, 620 + 240, 620 + 260);
            wrong("something in the shaft", turned, 1_000);
            assertEquals(List.of(), problems(240, turned), "said to be so low, it is as it is said");
            // an opening walled up, and a pillar before another
            built(turned);
            box(turned, -45, 45, 100, 115, 320, 530);
            wrong("not clear at 2", turned, 1_000);
            built(turned);
            box(turned, -10, 10, 140, 160, 620, 800);
            wrong("not clear at 3", turned, 1_000);
        }
    }

    @Test
    void aFloorThatIsNotThereAndAWallWithAHoleAreSaid() {
        for (final double turned : new double[] {0, 30}) {
            built(turned);
            solids.removeLast();
            wrong("no floor before lift 1 at 3", turned, 1_000);
            built(turned);
            solids.removeFirst();
            box(turned, -115, 115, -115, -100, 0, 400);
            box(turned, -115, 115, -115, -100, 450, 920);
            wrong("open at the back, from 400 to 450", turned, 1_000);
            built(turned);
            solids.remove(4);
            wrong("open at the front", turned, 1_000);
        }
    }

    private void wrong(final String said, final double turned, final double over) {
        final List<String> problems = problems(over, turned);
        assertTrue(problems.stream().anyMatch(problem -> problem.contains(said)), said + ", and not " + problems);
    }
}
