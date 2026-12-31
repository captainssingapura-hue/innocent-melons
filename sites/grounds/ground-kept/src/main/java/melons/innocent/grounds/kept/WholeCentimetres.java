package melons.innocent.grounds.kept;

import melons.innocent.grounds.leaves.Figures;
import melons.innocent.grounds.leaves.FinerHeights;
import melons.innocent.grounds.leaves.HeightGrid;
import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.leaves.NaturalLand;
import melons.innocent.grounds.leaves.TreeTops;

/**
 * The leaves of a land as they are kept: its finer ground and its tree tops in whole centimetres, finer than any survey
 * knows them. Its ground stays as it is to the last figure, being no large grid: where two points beside each other are
 * all but level, half a centimetre settles which of them is a mountain's top, and so what shape the top has.
 */
public record WholeCentimetres(LandLeaves from) {

    public LandLeaves leaves() {
        final NaturalLand land = new NaturalLand();
        final FinerHeights finer = new FinerHeights(from.finer().grids().stream().map(this::whole).toList());
        final TreeTops trees = new TreeTops(from.trees().points(), whole(from.trees().over()));
        return from.with(land.finer(), finer).with(land.trees(), trees);
    }

    private HeightGrid whole(final HeightGrid grid) {
        return new HeightGrid(grid.points(), grid.over(), whole(grid.high()));
    }

    private Figures whole(final Figures figures) {
        final float[] whole = new float[figures.count()];
        for (int at = 0; at < whole.length; at++) {
            whole[at] = Math.round(figures.at(at));
        }
        return new Figures(whole);
    }
}
