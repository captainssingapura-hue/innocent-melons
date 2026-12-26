package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A piece of surface of any outline. */
class AreaTest {

    /** A plus sign, as two roads that cross have it, its arms 10 wide and 40 from end to end; on a slope. */
    private final Area cross = new Area(List.of(at(-5, -20), at(5, -20), at(5, -5), at(20, -5), at(20, 5), at(5, 5), at(
            5, 20), at(-5, 20), at(-5, 5), at(-20, 5), at(-20, -5), at(-5, -5)));

    private Spot at(final double across, final double along) {
        return new Spot(across, 3 + 0.1 * across - 0.05 * along, along);
    }

    private double taken(final List<Flat> flats) {
        return flats.stream().mapToDouble(flat -> Math.abs(new Clip().twice(flat.corners())) / 2).sum();
    }

    @Test
    void itIsPiecesBesideEachOtherAndNoMore() {
        assertEquals(700, taken(cross.flats()), 1e-9);
        final Random chance = new Random(5);
        for (int k = 0; k < 4_000; k++) {
            final double x = -25 + 50 * chance.nextDouble();
            final double z = -25 + 50 * chance.nextDouble();
            final boolean in = Math.abs(x) < 5 && Math.abs(z) < 20 || Math.abs(z) < 5 && Math.abs(x) < 20;
            final List<Flat> there = cross.flats().stream().filter(flat -> flat.holds(x, z)).toList();
            assertEquals(in ? 1 : 0, there.size(), x + ", " + z);
            there.forEach(flat -> assertEquals(at(x, z).up(), flat.plane().high(x, z), 1e-9));
        }
    }

    @Test
    void whicheverWayItsCornersGoRoundItIsTheSame() {
        assertEquals(700, taken(new Area(cross.round().reversed()).flats()), 1e-9);
        // a cross again, its arms 14 wide and 44 from end to end
        assertEquals(2 * 14 * 44 - 14 * 14, taken(new Area(cross.round().reversed()).wider(2).flats()), 1e-9);
    }

    @Test
    void itsSideGoesOutAllRoundItAndUp() {
        final List<Spot> edge = cross.edge(new Slant(0.5, 4));
        for (int k = 0; k < edge.size(); k++) {
            assertEquals(cross.round().get(k).up() + 2, edge.get(k).up(), 1e-9);
        }
        final List<List<Flat>> sided = cross.sided(new Slant(0.5, 4));
        assertEquals(cross.flats().size() + 12, sided.size());
        final double all = taken(sided.stream().flatMap(List::stream).toList());
        assertEquals(taken(cross.wider(4).flats()), all, 1e-9);
    }

    @Test
    void cornersThatAreNoneAreLetGo() {
        final List<Spot> round = new ArrayList<>();
        for (int k = 0; k < 360; k++) {
            final double way = Math.toRadians(k);
            round.add(new Spot(1_000 * Math.cos(way), 0, 1_000 * Math.sin(way)));
        }
        final Area simpler = new Area(round).simpler(1);
        assertTrue(simpler.round().size() < 120, "" + simpler.round().size());
        assertEquals(taken(new Area(round).flats()), taken(simpler.flats()), 2 * Math.PI * 1_000);
        simpler.round().forEach(corner -> assertTrue(round.contains(corner)));
        assertEquals(cross.round().size(), cross.simpler(1).round().size());
    }

    @Test
    void whatTakesUpNothingOrGoesOverItselfIsNone() {
        assertThrows(IllegalArgumentException.class, () -> new Area(List.of(at(0, 0), at(5, 0), at(9, 0))));
        assertThrows(IllegalStateException.class, () -> new Area(List.of(at(0, 0), at(10, 0), at(2, 8), at(10, 10)))
                .flats());
    }
}
