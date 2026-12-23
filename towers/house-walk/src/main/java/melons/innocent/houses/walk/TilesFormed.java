package melons.innocent.houses.walk;

import com.example.fxsuite.texture.materials.FiredTile;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.houses.core.LaidTile;
import melons.innocent.houses.core.Tiled;

import java.util.function.Predicate;

/**
 * A roof's tiles as one mesh, each of them truly there: its face that is seen, its lower end and its two edges, curved
 * round its arc; and its underside and upper end as well where those can be seen, on the lowest course, on the covers
 * up the verges and along the ridge. Everywhere else they lie on the tile below and are left out. Each point says
 * which tile it is on and where on it, by the cell that fired clay gives each ({@link FiredTile#cell}), so each has a
 * shade of its own, but for the like tile of the other slope, which has the same. No card is asked, so it may be made
 * on any thread.
 */
public record TilesFormed(Tiled tiles) {

    /** How many flat pieces a tile's arc is made in: none is more than a millimetre off it. */
    private static final int ROUND = 6;

    /** All of them. */
    public Mesh formed() {
        return formed(tile -> true);
    }

    /**
     * Those that are the roof's outline: the lowest course, which hangs out over the eave, the covers up the verges,
     * and the row along the ridge.
     */
    public Mesh edges() {
        return formed(this::whole);
    }

    /** All the rest: what a slope has between them, each tile lying on the one below it. */
    public Mesh field() {
        return formed(tile -> !whole(tile));
    }

    /** Those of them that {@code which} has. */
    public Mesh formed(final Predicate<LaidTile> which) {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        for (final LaidTile tile : tiles.laid().stream().filter(which).toList()) {
            final double thick = tile.arc().tile().thick();
            final double seen = tile.hollow() ? 0 : thick;
            face(forming, tile, seen);
            end(forming, tile, 0);
            edge(forming, tile, -1);
            edge(forming, tile, 1);
            if (whole(tile)) {
                face(forming, tile, thick - seen);
                end(forming, tile, tile.length());
            }
        }
        return forming.formed();
    }

    /** Whether all of {@code tile} is to be made: nothing lies under it, or its side is seen. */
    private boolean whole(final LaidTile tile) {
        final boolean verge = !tile.hollow() && (tile.column() == 0 || tile.column() == tiles.pans());
        return tile.course() == 0 || verge || tile.on() == tiles.slopes().size();
    }

    private double round(final LaidTile tile, final int turn) {
        return tile.arc().half() * (2.0 * turn / ROUND - 1);
    }

    /** The face {@code into} its clay from the hollow one: nothing, or all of how thick it is. */
    private void face(final Forming forming, final LaidTile tile, final double into) {
        int before = -1;
        for (int turn = 0; turn <= ROUND; turn++) {
            final double at = round(tile, turn);
            final Spot out = into > 0 ? tile.outward(at) : tile.outward(at).times(-1);
            final int here = point(forming, tile, at, 0, into, out);
            point(forming, tile, at, tile.length(), into, out);
            quad(forming, before, here);
            before = here;
        }
    }

    /** The end {@code up} its length. */
    private void end(final Forming forming, final LaidTile tile, final double up) {
        final Spot out = up > 0 ? tile.downward().times(-1) : tile.downward();
        int before = -1;
        for (int turn = 0; turn <= ROUND; turn++) {
            final int here = point(forming, tile, round(tile, turn), up, 0, out);
            point(forming, tile, round(tile, turn), up, tile.arc().tile().thick(), out);
            quad(forming, before, here);
            before = here;
        }
    }

    /** The edge on one {@code side}, along its length. */
    private void edge(final Forming forming, final LaidTile tile, final int side) {
        final double at = side * tile.arc().half();
        final Spot out = tile.at(at, 0, 0).minus(tile.at(at - side * 0.01, 0, 0)).unit();
        final int first = point(forming, tile, at, 0, 0, out);
        point(forming, tile, at, tile.length(), 0, out);
        final int next = point(forming, tile, at, 0, tile.arc().tile().thick(), out);
        point(forming, tile, at, tile.length(), tile.arc().tile().thick(), out);
        quad(forming, first, next);
    }

    /** The piece between the points at {@code before} and those at {@code here}, where there are any before. */
    private void quad(final Forming forming, final int before, final int here) {
        if (before >= 0) {
            forming.faced(before, before + 1, here + 1);
            forming.faced(before, here + 1, here);
        }
    }

    private int point(final Forming forming, final LaidTile tile, final double round, final double up,
                      final double into, final Spot out) {
        final double cell = new FiredTile().cell();
        // each kind has a sheet of cells to itself, a tile's by its column and course, the two slopes' the same: they
        // are laid alike, and one bake is worn by both
        final double sheet = 2 * (tile.on() == tiles.slopes().size() ? tile.on() : 0) + (tile.hollow() ? 0 : 1);
        return forming.point(vec(tile.at(round, up, into)), vec(out), new Vec3((tile.column() + 0.5) * cell
                + round * tile.arc().inner(), (tile.course() + 0.5) * cell + up - tile.length() / 2,
                (sheet + 0.5) * cell + into));
    }

    private Vec3 vec(final Spot spot) {
        return new Vec3(spot.across(), spot.up(), spot.along());
    }
}
