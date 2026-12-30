package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pits dug in a surface wherever they fall, between its points or over them, in each other or alone. */
class PitTest {

    private final Random chance = new Random(11);
    /** Which way each pit faces: chosen apart, so the rest is chosen as it was. */
    private final Random facing = new Random(12);

    private Surface hilly() {
        return new Lined(new Bounds(new Spot(0, 0, 0), new Spot(8_000, 0, 8_000)), 1_000, (x, z) -> 500 + 0.1 * x + 200
                * Math.sin(x / 900) * Math.cos(z / 1_300)).surface();
    }

    /** Pits, each facing any way, and every other one a trench that bends, climbs and leans. */
    private Surface dug(final int pits) {
        final List<Dug> all = new ArrayList<>();
        for (int k = 0; k < pits; k++) {
            all.add(chance.nextBoolean() ? trench() : new Pad(8_000 * chance.nextDouble(), 8_000 * chance.nextDouble(),
                    100 + 900 * chance.nextDouble(), 100 + 900 * chance.nextDouble(), 300 + 600 * chance.nextDouble(),
                    0.5 + chance.nextDouble(), 4_000, facing()));
        }
        return hilly().with(all);
    }

    private Facing facing() {
        final double way = 2 * Math.PI * facing.nextDouble();
        return new Facing(Math.sin(way), Math.cos(way));
    }

    private Trench trench() {
        final List<Spot> left = new ArrayList<>();
        final List<Spot> right = new ArrayList<>();
        double way = 2 * Math.PI * chance.nextDouble();
        Spot at = new Spot(2_000 + 4_000 * chance.nextDouble(), 400 + 400 * chance.nextDouble(), 2_000 + 4_000 * chance
                .nextDouble());
        final double turns = 0.16 * (chance.nextDouble() - 0.5);
        for (int k = 0; k < 8; k++) {
            final Spot side = new Spot(400 * Math.cos(way), 20, -400 * Math.sin(way));
            left.add(at.minus(side));
            right.add(at.plus(side));
            at = at.plus(new Spot(370 * Math.sin(way), 15, 370 * Math.cos(way)));
            way += turns;
        }
        return new Trench(new Formed(new Strip(left, right), new Slant(1, 900)).flats());
    }

    @Test
    void itIsCutToTheVeryEdgeOfAPitAndCoversEverySpotOnce() {
        for (int round = 0; round < 30; round++) {
            final Surface top = dug(1 + round % 4);
            for (int cell = 0; cell < 64; cell++) {
                final List<Cell.Part> pieces = new Cell(top, cell % 8, cell / 8).pieces();
                double all = 0;
                for (final Cell.Part piece : pieces) {
                    final List<Spot> corners = piece.corners();
                    for (int k = 1; k + 1 < corners.size(); k++) {
                        final Spot one = corners.get(k).minus(corners.getFirst());
                        final Spot other = corners.get(k + 1).minus(corners.getFirst());
                        final double twice = one.across() * other.along() - other.across() * one.along();
                        assertTrue(twice > -1e-3, "each turned as the ground's own are");
                        all += twice / 2;
                        // anywhere in it, it is as high as whoever asks is told
                        final double s = chance.nextDouble();
                        final double t = (1 - s) * chance.nextDouble();
                        final Spot at = corners.getFirst().plus(one.times(s)).plus(other.times(t));
                        assertEquals(top.high(at.across(), at.along()), at.up(), 1e-5);
                    }
                }
                assertEquals(pieces.isEmpty() ? 0 : 1_000_000, all, 1, "the whole cell, and no spot twice");
                if (pieces.isEmpty()) {
                    for (int k = 0; k < 20; k++) {
                        final double x = 1_000 * (cell % 8 + chance.nextDouble());
                        final double z = 1_000 * (cell / 8 + chance.nextDouble());
                        assertEquals(top.bare(x, z), top.high(x, z), 1e-5, "where nothing is cut, nothing is dug");
                    }
                }
            }
        }
    }

    @Test
    void noSeamIsOpenBetweenItsPiecesNorToTheCellsRoundIt() {
        for (int round = 0; round < 12; round++) {
            final Surface top = dug(1 + round % 3);
            final Seams seams = new Seams(top);
            final var cells = seams.cells();
            // each edge between two corners is had by another piece as well, the other way, but round the very outside
            final Map<String, Integer> edges = new HashMap<>();
            for (int cell = 0; cell < 64; cell++) {
                final Cell here = new Cell(top, cell % 8, cell / 8);
                for (final Cell.Part part : cells.getOrDefault(seams.key(cell % 8, cell / 8), here.bare())) {
                    final List<Spot> corners = part.corners();
                    for (int k = 0; k < corners.size(); k++) {
                        final String one = told(corners.get(k));
                        final String other = told(corners.get((k + 1) % corners.size()));
                        if (!one.equals(other)) {
                            edges.merge(one + other, 1, Integer::sum);
                            edges.merge(other + one, -1, Integer::sum);
                        }
                    }
                }
            }
            final long open = edges.entrySet().stream().filter(edge -> edge.getValue() > 0).filter(edge -> {
                final String[] at = edge.getKey().split("[;,]");
                final boolean across = at[0].equals(at[3]) && (at[0].equals("0.00") || at[0].equals("8000.00"));
                final boolean along = at[2].equals(at[5]) && (at[2].equals("0.00") || at[2].equals("8000.00"));
                return !across && !along;
            }).count();
            assertEquals(0, open, "edges that nothing else has");
        }
    }

    private String told(final Spot spot) {
        return String.format(Locale.ROOT, "%.2f,%.2f,%.2f;", spot.across() + 0.0, spot.up(), spot.along()
                + 0.0);
    }

    @Test
    void whatIsMetIsTheGroundLessThePitAndIsNeverSaidFurtherThanItIs() {
        for (int round = 0; round < 12; round++) {
            final Surface top = dug(1 + round % 3);
            final Heaped ground = new Heaped(new Bounds(new Spot(0, -5_000, 0), new Spot(8_000, 5_000, 8_000)), top);
            for (int k = 0; k < 20_000; k++) {
                final double x = 8_000 * chance.nextDouble();
                final double z = 8_000 * chance.nextDouble();
                final double over = 600 * (2 * chance.nextDouble() - 1);
                final double far = ground.off(new Spot(x, top.high(x, z) + over, z)).far();
                assertTrue(far * over >= -1e-6, "in the ground or out of it as its surface has it");
                assertTrue(Math.abs(far) <= Math.abs(over) + 1e-6, "and no further off than straight up or down");
            }
        }
    }

    @Test
    void groundHoweverFarUnderWhatIsDugIsStillThere() {
        // cleared round a deck high over a valley: the valley is as it was
        final List<Spot> left = List.of(new Spot(1_000, 30_000, 1_000), new Spot(1_000, 30_000, 7_000));
        final List<Spot> right = List.of(new Spot(2_000, 30_000, 1_000), new Spot(2_000, 30_000, 7_000));
        final Surface top = hilly().with(List.of(new Trench(new Formed(new Strip(left, right), new Slant(1, 900))
                .flats())));
        final Heaped ground = new Heaped(new Bounds(new Spot(0, -5_000, 0), new Spot(8_000, 50_000, 8_000)), top);
        for (int k = 0; k < 2_000; k++) {
            final double x = 8_000 * chance.nextDouble();
            final double z = 8_000 * chance.nextDouble();
            assertEquals(top.bare(x, z), top.high(x, z), 1e-9);
            assertTrue(ground.off(new Spot(x, top.bare(x, z) - 5, z)).far() < 0, "solid just under its surface");
            assertTrue(ground.off(new Spot(x, top.bare(x, z) + 5, z)).far() > 0, "and nothing just over it");
        }
    }

    @Test
    void alongAnEdgeItGoesDownIntoWhateverIsDugAcrossIt() {
        for (int round = 0; round < 200; round++) {
            final Surface top = dug(1 + round % 3);
            final boolean across = chance.nextBoolean();
            final int line = chance.nextInt(9);
            final int from = chance.nextInt(8);
            final Spot one = across ? top.point(from, line) : top.point(line, from);
            final Spot other = across ? top.point(from + 1, line) : top.point(line, from + 1);
            // the cell on the one side of the line, or, at the surface's end, on the other
            final List<Cell.Part> pieces = across ? new Seams(top).cell(from, Math.min(line, 7)) : new Seams(top).cell(
                    Math.min(line, 7), from);
            final List<Spot> spots = new Edge(top, pieces).from(one, other);
            for (final Spot spot : spots) {
                assertTrue(spot == spots.getFirst() || spot == spots.getLast() || pieces.stream().flatMap(piece ->
                        piece.corners().stream()).anyMatch(corner -> corner.minus(spot).length() < 1e-2),
                        "it turns where the pieces beside it have a corner, and nowhere else");
            }
            for (int k = 0; k + 1 < spots.size(); k++) {
                final double share = chance.nextDouble();
                final Spot at = spots.get(k).plus(spots.get(k + 1).minus(spots.get(k)).times(share));
                assertEquals(top.high(at.across(), at.along()), at.up(), 1e-4);
            }
            assertEquals(one.across(), spots.getFirst().across(), 1e-5);
            assertEquals(other.along(), spots.getLast().along(), 1e-5);
        }
    }
}
