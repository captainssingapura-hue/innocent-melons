package com.example.fxsuite.vulkan.view;

import com.example.fxsuite.vulkan.space.Clip;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The ways a thing is pictured from: each of the grid falls on its own place on the square; a way of the grid is stood
 * for by itself alone, and any other by three, whose shares are one together, which lie about it, and which change by
 * next to nothing as it does; the level ways are the grid's rim and no way is under level; and each turns a thing so
 * that it is looked back along.
 */
class SkywaysTest {

    private final List<Skyways> all = List.of(new Skyways(2, 1), new Skyways(8, 1), new Skyways(9, 1),
            new Skyways(10, 2), new Skyways(16, 3));

    private Vec3 any(final Random chance) {
        final double up = chance.nextDouble();
        final double round = chance.nextDouble() * 2 * Math.PI;
        final double level = Math.sqrt(1 - up * up);
        return new Vec3(level * Math.cos(round), up, level * Math.sin(round));
    }

    @Test
    void eachWayOfTheGridFallsOnItsOwnPlaceAndIsStoodForByItselfAlone() {
        for (final Skyways ways : all) {
            for (int row = 0; row < ways.across(); row++) {
                for (int column = 0; column < ways.across(); column++) {
                    final Vec3 way = ways.way(column, row);
                    assertEquals(1, way.length(), 1e-12);
                    final double[] placed = ways.placed(way);
                    assertEquals((double) column / (ways.across() - 1), placed[0], 2e-5);
                    assertEquals((double) row / (ways.across() - 1), placed[1], 2e-5);
                    final int at = column;
                    final int down = row;
                    final double own = ways.near(way).stream().filter(near -> near.column() == at && near.row() == down)
                            .mapToDouble(Skyways.Near::share).sum();
                    assertEquals(1, own, 3e-4, ways + " " + column + ", " + row);
                }
            }
        }
    }

    @Test
    void theRimIsLevelAndNothingIsUnderIt() {
        for (final Skyways ways : all) {
            for (int place = 0; place < ways.across(); place++) {
                assertEquals(0, ways.way(place, 0).y(), 1e-4);
                assertEquals(0, ways.way(place, ways.across() - 1).y(), 1e-4);
                assertEquals(0, ways.way(0, place).y(), 1e-4);
                assertEquals(0, ways.way(ways.across() - 1, place).y(), 1e-4);
                for (int other = 0; other < ways.across(); other++) {
                    assertTrue(ways.way(place, other).y() >= 0);
                }
            }
        }
        final Skyways ways = new Skyways(10, 2);
        final Vec3 under = new Vec3(0.6, -0.5, 0.62).unit();
        assertEquals(ways.near(new Vec3(under.x(), 0, under.z()).unit()), ways.near(under),
                "from under, as from level");
        assertTrue(new Skyways(9, 1).way(4, 4).y() > 0.999999, "and the middle of an odd grid is straight up");
    }

    @Test
    void anyWayIsStoodForByThreeAboutItWhoseSharesAreOne() {
        final Random chance = new Random(5);
        for (final Skyways ways : all) {
            for (int one = 0; one < 5_000; one++) {
                final Vec3 way = any(chance);
                final double[] placed = ways.placed(way);
                final Set<List<Integer>> which = new HashSet<>();
                double shares = 0;
                double column = 0;
                double row = 0;
                for (final Skyways.Near near : ways.near(way)) {
                    assertTrue(near.share() >= 0 && near.column() < ways.across() && near.row() < ways.across());
                    which.add(List.of(near.column(), near.row()));
                    shares += near.share();
                    column += near.share() * near.column();
                    row += near.share() * near.row();
                }
                assertEquals(3, which.size());
                assertEquals(1, shares, 1e-12);
                assertEquals(placed[0] * (ways.across() - 1), column, 1e-9,
                        "their middle by their shares is its place");
                assertEquals(placed[1] * (ways.across() - 1), row, 1e-9);
            }
        }
    }

    @Test
    void whatStandsForAWayChangesByNextToNothingAsItDoes() {
        final Random chance = new Random(6);
        final Skyways ways = new Skyways(10, 2);
        for (int one = 0; one < 5_000; one++) {
            final Vec3 way = any(chance);
            final Vec3 beside = way.plus(new Vec3(1e-6, 1e-6, -1e-6)).unit();
            final double[] shares = new double[100];
            ways.near(way).forEach(near -> shares[near.row() * 10 + near.column()] += near.share());
            ways.near(beside).forEach(near -> shares[near.row() * 10 + near.column()] -= near.share());
            for (final double left : shares) {
                assertEquals(0, left, 1e-4);
            }
        }
    }

    @Test
    void takenHigherThanTheyAreMoreOfTheGridIsNearLevel() {
        assertTrue(new Skyways(8, 2).way(1, 3).y() < 0.6 * new Skyways(8, 1).way(1, 3).y());
    }

    @Test
    void aThingIsTurnedSoThatTheWayLooksBackAndItsUpIsUp() {
        for (final Skyways ways : all) {
            for (int place = 0; place < ways.across() * ways.across(); place++) {
                final Vec3 way = ways.way(place % ways.across(), place / ways.across());
                final Clip looked = ways.turned(place % ways.across(), place / ways.across()).clip(way);
                assertEquals(-1, looked.z(), 1e-12);
                final Clip up = ways.turned(place % ways.across(), place / ways.across()).clip(new Vec3(0, 1, 0));
                assertEquals(0, up.x(), 1e-12, "level to the right");
                assertTrue(up.y() >= 0, "and up is up");
            }
        }
    }
}
