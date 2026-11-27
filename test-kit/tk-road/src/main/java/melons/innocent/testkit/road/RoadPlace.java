package melons.innocent.testkit.road;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.rest.Placed;
import melons.innocent.road.objects.Piece;

import java.util.Map;
import java.util.TreeMap;

/**
 * The elevated road on the card: every piece drawn as the shape it keeps, in what it is made of, where it stands.
 * What is drawn is what is walked on, made from the same objects; nothing is said to the old engine of what is
 * in the way, which is the core's to find from the things themselves.
 */
public final class RoadPlace implements Place {

    private final Roads roads;
    /** A look to each material, by its name, and a mesh to each piece, by its own. */
    private final Map<String, Looked> looks = new TreeMap<>();
    private final Map<String, Shaped> shapes = new TreeMap<>();

    /** The road as {@code roads} stands it. */
    public RoadPlace(final Card card, final Laid laid, final Roads roads) {
        this.roads = roads;
        final Shades shades = new Shades();
        try {
            for (final Piece piece : roads.pieces()) {
                final Material made = roads.made(piece.name());
                if (!looks.containsKey(made.toString())) {
                    looks.put(made.toString(), new Looked(card, new Look(laid, shades.of(made))));
                }
                shapes.put(piece.name(), new Shaped(card, laid, new Meshed(piece.shape()).formed()));
            }
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /** The road works' elevated road. */
    public RoadPlace(final Card card, final Laid laid) {
        this(card, laid, new Roads());
    }

    @Override
    public Obstacles inTheWay() {
        return Obstacles.NONE;
    }

    @Override
    public String said() {
        return "The road works' elevated road as " + roads.pieces().size() + " objects of the core: a ramp climbing"
                + " 6% to 11 m, 120 m of viaduct, and a spiral of a turn and a half, in one piece";
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        for (final Piece piece : roads.pieces()) {
            looks.get(roads.made(piece.name()).toString()).drawn(pass, shapes.get(piece.name()),
                    stands(piece.placed()), camera, 1, new Vec3(1, 1, 1));
        }
    }

    /** Where a thing placed so stands, as the card is told it. */
    private Mat4 stands(final Placed placed) {
        final Turn back = placed.turned().back();
        final Spot across = back.turned(new Spot(1, 0, 0));
        final Spot up = back.turned(new Spot(0, 1, 0));
        final Spot along = back.turned(new Spot(0, 0, 1));
        return new Mat4(new Vec3(placed.at().across(), placed.at().up(), placed.at().along())).times(new Mat4(
                new Vec3(across.across(), across.up(), across.along()), new Vec3(up.across(), up.up(), up.along()),
                new Vec3(along.across(), along.up(), along.along())));
    }

    @Override
    public void close() {
        shapes.values().forEach(Shaped::close);
        looks.values().forEach(Looked::close);
    }
}
