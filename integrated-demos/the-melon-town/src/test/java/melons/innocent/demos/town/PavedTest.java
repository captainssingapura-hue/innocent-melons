package melons.innocent.demos.town;

import com.example.fxsuite.avatar.sim.Prism;
import com.example.fxsuite.avatar.sim.Volume;
import melons.innocent.core.subworld.Footing;
import melons.innocent.core.subworld.Smooth;
import melons.innocent.core.subworld.Walkable;
import melons.innocent.demos.village.Built;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The town's roads as smooth surfaces lie where the roads are drawn. Up the ramp, along the viaduct and down the
 * far ramp, the surface is never over the deck's pieces under it and never more than a hand under their tops, a
 * piece being a box round a stretch of slope. A street is its carriageway and two kerbs, the kerbs higher than the
 * gutter beside them and lower than a figure walks over; every one of them is declared smooth.
 */
class PavedTest {

    private final Town town = new Town();
    private final Indexed indexed = new Indexed(town);

    /** The highest top of any piece of {@code built} wider than a painted line that lies under the spot. */
    private double top(final Built built, final double across, final double along) {
        double top = Double.NEGATIVE_INFINITY;
        for (final Volume volume : built.inTheWay()) {
            final Prism piece = (Prism) volume;
            final Volume.Bounds flat = piece.bounds();
            final boolean deck = flat.maxX() - flat.minX() >= 100 && piece.top() - piece.bottom() < 60;
            if (deck && flat.minX() <= across && across <= flat.maxX() && flat.minZ() <= along
                    && along <= flat.maxZ()) {
                top = Math.max(top, piece.top());
            }
        }
        return top;
    }

    private Walkable named(final String provider) {
        return indexed.surfaces().stream().filter(surface -> surface.provider().equals(provider)).findFirst()
                .orElseThrow();
    }

    @Test
    void theElevatedRoadsSurfacesLieOnItsDeckUpTheRampAlongTheViaductAndDown() {
        final List<Built> elevated = town.roads().elevatedRoad();
        for (int piece = 0; piece < elevated.size(); piece++) {
            final Walkable surface = named("elevated road " + (piece + 1));
            final double from = piece == 0 ? -29_900 : piece == 1 ? -39_900 : 30_100;
            int tried = 0;
            for (double along = from; along < from + (piece == 0 ? 59_800 : 9_800); along += 137) {
                for (final double across : new double[] {-650, -333, -20, 180, 512, 790}) {
                    final double high = surface.at(across, along).map(Footing::high).orElseThrow();
                    final double top = top(elevated.get(piece), across, along);
                    assertTrue(top >= high - 0.2 && top <= high + 25, "at " + across + ", " + along + ": the surface "
                            + high + ", the deck's piece under it up to " + top);
                    tried++;
                }
            }
            assertTrue(tried > 400);
        }
    }

    @Test
    void aStreetIsItsCarriagewayFallingFromItsCrownAndTwoKerbsAllSmooth() {
        final Walkable road = named("street 1");
        final Walkable kerb = named("street 1, its kerb on one side");
        assertTrue(road instanceof Smooth && kerb instanceof Smooth && named("the ground") instanceof Smooth);
        final double crown = road.at(0, -45_000).orElseThrow().high();
        final double gutter = road.at(0, -45_000 + 649).orElseThrow().high();
        assertEquals(Roads.FALL * 649, crown - gutter, 0.01, "falling from its crown");
        assertTrue(road.at(0, -45_000 + 651).isEmpty(), "the carriageway ends where its kerb begins");
        final double kerbed = kerb.at(0, -45_000 - 657).orElseThrow().high();
        assertTrue(kerbed > gutter + 10 && kerbed < 30, "a kerb over the gutter, and low enough to walk onto: "
                + kerbed + " over " + gutter);
        assertEquals(top(town.roads().streets().get(0), 0, -45_000 + 300),
                road.at(0, -45_000 + 300).orElseThrow().high(), 8.2, "within a lane's fall of its piece's top");
    }
}
