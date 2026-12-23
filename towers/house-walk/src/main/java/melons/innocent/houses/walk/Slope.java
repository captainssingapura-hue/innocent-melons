package melons.innocent.houses.walk;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.bake.Bake;
import com.example.fxsuite.vulkan.bake.Order;
import com.example.fxsuite.vulkan.bake.Stood;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Fact;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Plane;
import melons.innocent.core.motion.Spot;
import melons.innocent.houses.core.Bed;
import melons.innocent.houses.core.Clay;
import melons.innocent.houses.core.Courses;
import melons.innocent.houses.core.Tiled;

import java.util.List;

/**
 * The field of a tiled roof's slope as it is baked, and what wears the bake. A roof's two slopes are laid alike and are
 * one bake, and so are the slopes of every roof laid the same, however high its house stands and whatever its tiles'
 * colour: so a roof is put here as the one roof all of those are, its front slope's foot at nothing and its clay told
 * no colour of its own.
 *
 * <p>The field is every course but the lowest, from the middle line of the covers up one verge to that of those up the
 * other: what lies about it, the lowest course that hangs out over the eave, the covers up the verges and the row along
 * the ridge, is the roof's outline, and stays the tiles themselves ({@link TilesFormed#edges}).
 *
 * @param tiles the roof, put so
 */
record Slope(Tiled tiles) {

    /** Counted up whenever tiles described the same are no longer formed the same. */
    private static final int FORMED = 1;
    /** The grey the clay is told as it is baked: short of white, so that what comes out brighter is not cut off. */
    private static final double TOLD = 0.8;
    /**
     * To how many parts of a centimetre a roof's figures are taken, so that two come to alike by other ways are one.
     */
    private static final double FINELY = 1e6;
    private static final double ROOM = 0.2;
    /** How far what stands about a tile may hide sky from it, in centimetres: further than any stands over another. */
    private static final double REACH = 60;

    /** The slope of {@code tiles}, wherever it is and whatever its colour. */
    Slope(final Tiled tiles) {
        this.tiles = new Alike(tiles).put();
    }

    /** One roof put as every roof laid the same is. */
    private record Alike(Tiled tiles) {

        private Tiled put() {
            final Spot foot = tiles.slopes().getFirst().foot();
            return new Tiled(tiles.arc(), new Clay(TOLD, TOLD, TOLD), tiles.slopes().stream().map(bed -> bed(bed, foot))
                    .toList(), bed(tiles.ridge(), foot), tiles.pans(), even(tiles.apart()), courses(tiles.up()),
                    courses(tiles.along()), even(tiles.covers()), even(tiles.caps()));
        }

        private Bed bed(final Bed bed, final Spot foot) {
            return new Bed(even(bed.foot().minus(foot)), even(bed.aside()), even(bed.up()), even(bed.out()));
        }

        private Courses courses(final Courses of) {
            return new Courses(of.count(), even(of.exposed()), even(of.tilt()), even(of.first()));
        }

        private Spot even(final Spot of) {
            return new Spot(even(of.across()), even(of.up()), even(of.along()));
        }

        private double even(final double of) {
            // nothing added, so that nothing less than nothing is nothing
            return Math.rint(of * FINELY) / FINELY + 0.0;
        }
    }

    /**
     * What is asked of the baker: pictures {@code size} points across and as few up the slope as leave a point no
     * taller than it is wide, for a slope is much wider than it is long; their colour told by whoever wears them.
     */
    Order order(final int size) {
        final Plane view = view(tiles.slopes().getFirst());
        int up = size;
        while (up > 4 && view.tall() / (up / 2) <= view.wide() / size) {
            up /= 2;
        }
        return new Order("the field of a tiled roof's slope, formed as " + FORMED + ": " + tiles + "\n" + new Look(
                new Laid(), surface()).fragment().code(), view, size, up, List.of(Fact.values()), REACH, true);
    }

    private Surface surface() {
        return new Shades().of((Material) tiles.clay().cover().material());
    }

    /** What is baked: the front slope's tiles, and beside them the row along the ridge, which hides sky from them. */
    List<Stood> pieces() {
        final Surface clay = surface();
        final Vec3 told = new Vec3(TOLD, TOLD, TOLD);
        final TilesFormed formed = new TilesFormed(tiles);
        return List.of(new Stood(clay, told, formed.formed(tile -> tile.on() == 0), new Mat4(), true),
                new Stood(clay, told, formed.formed(tile -> tile.on() == tiles.slopes().size()), new Mat4(), false));
    }

    /**
     * The field of the slope on {@code bed}, looked at straight on: from the deck the tiles lie on to over them all.
     */
    private Plane view(final Bed bed) {
        final Courses up = tiles.up();
        return view(bed, up.first() + up.exposed(), up.first() + (up.count() - 1) * up.exposed() + tiles.arc().tile()
                .length() * Math.cos(up.tilt()), tiles.pans() * tiles.apart());
    }

    /** So wide of the slope on {@code bed}, from {@code low} up it to {@code high}, looked at the same way. */
    private Plane view(final Bed bed, final double low, final double high, final double wide) {
        final double over = tiles.arc().tile().length() * Math.sin(tiles.up().tilt()) + tiles.covers() + tiles.arc()
                .outer();
        // to the right of whoever looks at a slope from before it is back along its foot
        return new Plane(vec(bed.at(0, (low + high) / 2, 0)), vec(bed.aside().times(-1)), vec(bed.up()), wide, high
                - low, over + ROOM, ROOM);
    }

    /** How far over the deck {@code bake} has the tiles, on the mean. */
    double high(final Bake bake) {
        return view(tiles.slopes().getFirst()).high(bake.mean());
    }

    /**
     * What wears {@code bake} on {@code roof}, a roof this is the slope of: a flat sheet to each slope over its field,
     * as high over the deck as the tiles are on the mean.
     */
    Mesh sheets(final Tiled roof, final Bake bake) {
        return new Merged(roof.slopes().stream().map(bed -> new Merged.Placed(view(bed).sheet(high(bake)), new Mat4()))
                .toList()).mesh();
    }

    /**
     * What wears {@code bake} on {@code roof} where not even its outline is laid: a flat sheet over the whole of each
     * slope, from the lower ends of the lowest course to where the two meet over the ridge, and from verge to verge.
     * It wears the field's picture drawn out over all of it, by a tile or so in a whole slope.
     */
    Mesh covers(final Tiled roof, final Bake bake) {
        final double high = high(bake);
        return new Merged(roof.slopes().stream().map(bed -> {
            final double ridge = -(bed.foot().along() + bed.out().along() * high) / bed.up().along();
            return new Merged.Placed(view(bed, roof.up().first(), ridge, roof.pans() * roof.apart() + roof.arc().tile()
                    .wide()).sheet(high), new Mat4());
        }).toList()).mesh();
    }

    /** What a sheet is told for its colour, on a roof of {@code clay}. */
    Vec3 told(final Clay clay) {
        return new Vec3(clay.red(), clay.green(), clay.blue()).times(1 / TOLD);
    }

    private Vec3 vec(final Spot spot) {
        return new Vec3(spot.across(), spot.up(), spot.along());
    }
}
