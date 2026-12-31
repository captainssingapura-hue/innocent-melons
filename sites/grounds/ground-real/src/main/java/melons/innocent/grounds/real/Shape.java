package melons.innocent.grounds.real;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Refined;
import melons.innocent.grounds.core.Smoothed;
import melons.innocent.grounds.core.lakes.Basin;
import melons.innocent.grounds.core.lakes.Laked;
import melons.innocent.grounds.core.lakes.Shore;
import melons.innocent.grounds.leaves.HeightGrid;
import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.leaves.StandingWater;

import java.util.List;

/**
 * How a real land comes to its shape, one layer over another, each finer or of less ground than the one before: its
 * points made smooth between, {@code fine} halvings finer; the ground that is known more finely; and the beds of its
 * lakes.
 */
record Shape(Sampled heights, int fine) {

    Heights shape() {
        final LandLeaves leaves = heights.leaves();
        final Place place = new Place(leaves);
        Heights now = fine > 0 ? new Smoothed(heights, leaves.ground().points().apart(), place.wide() * 100, place
                .deep() * 100, fine) : heights;
        for (final HeightGrid grid : leaves.finer().grids()) {
            now = new Refined(now, grid);
        }
        final Heights dry = now;
        final List<Basin> basins = leaves.standing().lakes().stream().map(lake -> basin(lake, place, dry)).toList();
        return basins.isEmpty() ? dry : new Laked(dry, basins);
    }

    private Basin basin(final StandingWater lake, final Place place, final Heights land) {
        return new Basin(new Shore(lake.shore().stream().map(at -> new Spot((at.east() - place.east()) * place
                .eastward() * 100, 0, (at.north() - place.north()) * place.northward() * 100)).toList()), lake.deepest()
                        * 100, land::high);
    }
}
