package melons.innocent.demos.town;

import com.example.fxsuite.avatar.build.Point;
import com.example.fxsuite.avatar.sim.Prism;
import com.example.fxsuite.avatar.sim.Volume;
import melons.innocent.core.subworld.Footing;
import melons.innocent.core.subworld.Walkable;
import melons.innocent.road.surface.Strip;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Every road of the town has its pavement as a surface, had of its own section and course and of nothing said by
 * hand, and it lies where the road is built: all along every street, up each ramp, along the viaduct and round
 * every turn of every spiral, on each lane and shoulder, the surface is on the pieces the road is drawn and in the
 * way as, a piece being a flat-topped box round a stretch of what slopes. Where a spiral's turns pass one over
 * another, each is told at its own height. Off the pavement, on a kerb or past a parapet, there is none.
 */
class SweptTest {

    private final Town town = new Town();
    private final Indexed indexed = new Indexed(town);

    private Walkable named(final String provider) {
        return indexed.surfaces().stream().filter(surface -> surface.provider().equals(provider)).findFirst()
                .orElseThrow();
    }

    /** How far the nearest top of a thin piece of {@code way} under the spot is over {@code high}. */
    private double over(final Roads.Way way, final double across, final double along, final double high) {
        double nearest = Double.NaN;
        for (final Volume volume : way.built().inTheWay()) {
            final Prism piece = (Prism) volume;
            if (piece.top() - piece.bottom() < 60 && piece.covers(across, along, 0) && (Double.isNaN(nearest)
                    || Math.abs(piece.top() - high) < Math.abs(nearest))) {
                nearest = piece.top() - high;
            }
        }
        return nearest;
    }

    @Test
    void everyRoadsPavementLiesOnThePiecesItIsBuiltOfAllAlongItOnEveryLaneAndShoulder() {
        for (final Roads.Way way : town.roads().ways()) {
            final Walkable surface = named(way.name());
            double least = Double.POSITIVE_INFINITY;
            double most = Double.NEGATIVE_INFINITY;
            int tried = 0;
            for (double far = 61.3; far < way.course().length() - 60; far += 137.7) {
                final Point line = way.course().at(far);
                final double heading = way.course().heading(far);
                for (int strip = 0; strip < way.section().strips().size(); strip++) {
                    final Strip laid = way.section().strips().get(strip);
                    if (!laid.paved()) {
                        continue;
                    }
                    final double aside = way.section().edge(strip) + laid.wide() / 2;
                    final double across = line.across() + aside * Math.cos(heading);
                    final double along = line.along() - aside * Math.sin(heading);
                    final Optional<Footing> footing = surface.under(across, along, line.up() + 150, 300);
                    assertTrue(footing.isPresent(), way.name() + " has its pavement " + far + " along, " + aside
                            + " aside");
                    final double over = over(way, across, along, footing.get().high());
                    assertTrue(!Double.isNaN(over), way.name() + " has a piece under its pavement " + far
                            + " along, " + aside + " aside, at " + across + ", " + along);
                    least = Math.min(least, over);
                    most = Math.max(most, over);
                    tried++;
                }
            }
            System.out.println("SWEPT " + way.name() + ": its pieces' tops from " + least + " to " + most
                    + " cm over its pavement, at " + tried + " spots");
            assertTrue(tried > 10, way.name());
            assertTrue(least > -15 && most < 25, way.name() + ": its pieces' tops from " + least + " to " + most
                    + " cm over its pavement");
        }
    }

    @Test
    void whereASpiralsTurnsPassOneOverAnotherEachIsToldAtItsOwnHeight() {
        final Roads.Way spiral = town.roads().spirals().get(0);
        final Walkable surface = named(spiral.name());
        // half a turn round, and a turn further on: the same spot of ground, a turn's rise apart
        final double half = Math.PI * 1_400;
        final Point lower = spiral.course().at(half);
        final Point upper = spiral.course().at(3 * half);
        assertEquals(lower.across(), upper.across(), 0.01);
        assertEquals(700, upper.up() - lower.up(), 0.01, "a turn's rise apart");
        final double under = surface.under(lower.across(), lower.along(), lower.up() + 200, 400).orElseThrow()
                .high();
        final double above = surface.under(upper.across(), upper.along(), upper.up() + 200, 400).orElseThrow()
                .high();
        assertEquals(700, above - under, 0.01, "each at its own height");
        assertEquals(above, surface.at(lower.across(), lower.along()).orElseThrow().high(), 0.01,
                "and asked of no height, the highest");
        assertTrue(surface.under(lower.across(), lower.along(), lower.up() - 100, 400).isEmpty(),
                "none under the lowest");
    }

    @Test
    void offThePavementThereIsNoneOnAKerbPastAParapetOrBeyondARoadsEnd() {
        final Walkable street = named("street 1");
        assertTrue(street.at(0, -45_000 + 600).isPresent(), "on the carriageway");
        assertTrue(street.at(0, -45_000 + 660).isEmpty(), "none on its kerb");
        assertTrue(street.at(0, -45_000 + 900).isEmpty(), "none beside it");
        final Walkable viaduct = named("elevated road 1");
        assertTrue(viaduct.at(700, 0).isPresent() && viaduct.at(830, 0).isEmpty(), "none past its parapet");
        assertTrue(viaduct.at(0, 30_100).isEmpty(), "none beyond its end");
        final Footing ramp = named("elevated road 2").at(200, -35_000).orElseThrow();
        assertEquals(0.08, -ramp.faces().along() / ramp.faces().up(), 0.001, "a ramp faces as it climbs");
        assertEquals(-Roads.FALL, -ramp.faces().across() / ramp.faces().up(), 0.001, "and as it falls aside");
    }
}
