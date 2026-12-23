package com.example.fxsuite.texture.materials;

import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Scatter;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Term;
import com.example.fxsuite.vulkan.term.Tint;

import java.util.List;

/**
 * Fired clay as a roof's tiles are of: the colour the thing is told, grey or red as its kiln made it, matt, each tile
 * a little its own shade of it and clouded where the fire caught it. It mirrors nothing and has no shine. Nothing here
 * is of how tiles lie: where one laps another is the tiles' own shape, and what is dark there is so because no light
 * comes to it.
 *
 * <p>Which tile a point is on is said by the thing, in where on its surface the point is: each tile has a cell of its
 * own so many centimetres each way ({@link #cell}), the point lying in its cell as it lies on its tile. On a thing
 * that says only where its points are, as the bench's shapes do, each such cell of it is a shade of its own.
 */
public record FiredTile() {

    private static final double CELL = 100;

    /** How much of a tile is told apart by its shade: about what shows of one, in centimetres. */
    private static final double SHOWN = 9;
    private static final int FIRED = 311;
    private static final int PALE = 312;
    private static final int CLOUD = 313;
    private static final int GRAIN = 314;
    private static final double STOREY = 131;

    /** How big the cell is that each tile has of where on the surface a point is, each way, in centimetres. */
    public double cell() {
        return CELL;
    }

    /** Its surface, worked out from where on the thing a point is. */
    public Surface surface() {
        final Seen seen = new Seen();
        final Point at = seen.at();
        final Colour told = new Tint().colour();
        final Real across = at.across().over(CELL).floored().plus(at.along().over(CELL).floored().times(STOREY));
        final Real up = at.up().over(CELL).floored();
        return new Surface(told, List.of(
                new Term("a tile's own firing", told.scaled(new Real(0.62)), new Scatter(across, up, FIRED, SHOWN)
                        .settling(seen.covers()).times(0.7), SHOWN),
                new Term("the few that came out pale", new Colour("#a9a69c"), new Scatter(across, up, PALE, SHOWN)
                        .some(0.05, seen.covers()).times(0.18), SHOWN),
                new Term("clouds of the fire", told.scaled(new Real(0.7)), new Mottle(6, CLOUD)
                        .soft(at, seen.covers()).times(0.45), 3),
                new Term("grain", told.scaled(new Real(1.2)), new Mottle(0.5, GRAIN).cell(at, 0, 0, 0)
                        .some(0.12, seen.covers()).times(0.35), 0.5)), new Colour(0, 0, 0), 1);
    }
}
