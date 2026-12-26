package melons.innocent.testkit.curved;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.loose.Loose;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.rest.Box;
import melons.innocent.core.rest.Ellipsoid;
import melons.innocent.core.rest.Ground;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.Rigid;
import melons.innocent.core.rest.Slab;
import melons.innocent.core.rest.World;
import melons.innocent.core.surface.Facts;
import melons.innocent.physics.existences.Conditions;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The things tried here: simple things whose tops are not level, each a regular thing of a regular shape, fixed
 * in place. Nothing of them is a surface made apart: what a walker stands on is worked out from the shape of what
 * it stands on, and whatever else comes against one meets it as the shape it is.
 *
 * <p>A mound: a great ball of bronze most of it under the ground, the dome of it that shows seven metres out and
 * a little over two high. A boulder: a stone egg a third sunk, too steep to walk up and to be jumped onto. Two
 * slopes: slabs of concrete leaning with their lower edges on the ground, twelve degrees and twenty-eight, each
 * held up at its upper end by two steel posts.
 *
 * <p>The spiral ramp and the vault that stood here are gone until each is a shape of its own.
 */
final class Curves implements Facts {

    static final String MOUND = "the mound";
    static final String BOULDER = "the boulder";
    static final String GENTLE = "the gentle slope";
    static final String STEEP = "the steep slope";

    /** How thick a slope's slab is, and how wide its posts are. */
    private static final double THICK = 20;
    private static final double POST = 24;

    private final World world;
    private final Map<String, Material> made = new LinkedHashMap<>();

    Curves() {
        World built = new World(new Ground(), new Loose())
                .stood(new Rigid(MOUND, new Ellipsoid(2_448), 8_700).anchored(),
                        new Placed(new Spot(-2_000, -1_004, 1_000)))
                .stood(new Rigid(BOULDER, new Ellipsoid(360, 300, 320), 2_600).anchored(),
                        new Placed(new Spot(-500, 50, 900)));
        made.put(MOUND, new Materials.Bronze());
        made.put(BOULDER, new Materials.Rubble());
        built = sloped(built, GENTLE, 12, new Spot(500, 0, 600), 400, 900);
        built = sloped(built, STEEP, 28, new Spot(1_150, 0, 600), 400, 700);
        this.world = built;
    }

    /**
     * {@code to} with a slope stood in it: a slab so wide and so long leaning {@code degrees}, the middle of its
     * top's lower edge at {@code foot}, rising the way along grows, and a post under each corner of its upper end.
     */
    private World sloped(final World to, final String name, final double degrees, final Spot foot,
                         final double wide, final double length) {
        final Turn leans = new Turn(new Spot(1, 0, 0), -Math.toRadians(degrees));
        final Placed placed = new Placed(foot.minus(leans.turned(new Spot(0, THICK / 2, -length / 2))), leans);
        World next = to.stood(new Rigid(name, new Slab(new Box(wide, THICK, length)), 2_400), placed);
        made.put(name, new Materials.Concrete());
        for (final int side : new int[] {-1, 1}) {
            // as tall as the slab's underside is over the post's downhill edge, so its top is not in the slab
            final Spot under = placed.at().plus(leans.turned(
                    new Spot(side * (wide / 2 - POST), -THICK / 2, length / 2 - 2 * POST)));
            final String post = name + ": its " + (side < 0 ? "left" : "right") + " post";
            next = next.stood(new Rigid(post, new Box(POST, under.up(), POST), 7_800).anchored(),
                    new Placed(new Spot(under.across(), under.up() / 2, under.along() + POST / 2)));
            made.put(post, new Materials.Steel());
        }
        return next;
    }

    /** The world they stand in, at rest. */
    World world() {
        return world;
    }

    /** What they are called, in the order they were stood. */
    List<String> names() {
        return List.copyOf(made.keySet());
    }

    /** The thing called {@code name}. */
    Rigid thing(final String name) {
        return world.thing(name);
    }

    /** Where the thing called {@code name} stands. */
    Placed placed(final String name) {
        return world.placed(name).orElseThrow();
    }

    /** What the thing called {@code name} is made of. */
    Material made(final String name) {
        return made.get(name);
    }

    @Override
    public Node material(final String provider, final Spot spot) {
        return made.containsKey(provider) ? made.get(provider) : new Materials.Turf();
    }

    @Override
    public Node condition(final String provider, final Spot spot) {
        return new Conditions.Dry();
    }
}
