package com.example.fxsuite.vulkan.form;

import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** A board says where in its log each of its points is, the same from whichever face a corner is come to. */
class BoardTest {

    @Test
    void aCornerIsAtOnePlaceInTheLogOnAllThreeFacesThatMeetThere() {
        final Mesh board = new Board(new Vec3(10, 20, 30), new Vec3(0, 180, 0), new Vec3(12, 0, 0),
                new Vec3(0, 0, 2), new Cut(700, 14, 35)).formed();
        final Map<String, Vec3> seen = new HashMap<>();
        assertEquals(24, board.points().size(), "four corners to each of six faces");
        for (int point = 0; point < board.points().size(); point++) {
            final Vec3 where = board.points().get(point);
            final Vec3 on = board.ons().get(point);
            final Vec3 before = seen.putIfAbsent(where.toString(), on);
            if (before != null) {
                assertEquals(0, before.minus(on).length(), 1e-9, "one place in the log at " + where);
            }
        }
        assertEquals(8, seen.size(), "its eight corners");
        assertEquals(12, board.triangles());
        for (int triangle = 0; triangle < board.triangles(); triangle++) {
            final Vec3 centre = board.corner(triangle, 0).plus(board.corner(triangle, 1))
                    .plus(board.corner(triangle, 2)).times(1.0 / 3);
            assertEquals(true, board.crossed(triangle).dot(centre.minus(new Vec3(10, 20, 30))) > 0,
                    "every face is turned outward");
        }
    }

    @Test
    void sawnAlongTheRingsItsThicknessLiesOutFromThePithAndSawnAcrossThemItsWidthDoes() {
        assertEquals(new Vec3(100, 21, 5), new Cut(100, 20, 0).in(0, 5, 1));
        final Vec3 quarter = new Cut(100, 20, 90).in(0, 5, 1);
        assertEquals(15, quarter.y(), 1e-9);
        assertEquals(1, quarter.z(), 1e-9);
    }
}
