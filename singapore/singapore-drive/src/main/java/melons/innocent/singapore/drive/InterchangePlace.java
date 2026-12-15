package melons.innocent.singapore.drive;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.render.Formed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.road.tiles.Roads;

import java.util.List;
import java.util.Optional;

/**
 * Roads on flat ground, as a place to be driven round: drawn in tiles round the eye ({@link TiledRoads}), the ground a
 * sheet that goes where the eye does, and what is solid said again each time the eye has gone some way on
 * ({@link Underfoot}).
 */
final class InterchangePlace implements Place {

    /** How far the eye goes before what is under it is said again: less than it was said for by far. */
    private static final double STRAYED = 5_000;
    private static final String GRASS = "#8fa66f";
    private static final double DEEP = 100;
    private static final double WIDE = 1_600_000;

    private final TiledRoads roads;
    private final Underfoot underfoot;
    private final Formed ground;
    private double eyeX;
    private double eyeZ;
    private double saidX;
    private double saidZ;

    /** {@code roads} on {@code card}, looked at first from ({@code x}, {@code z}). */
    InterchangePlace(final Card card, final Laid laid, final Roads roads, final double x, final double z) {
        this.underfoot = new Underfoot(roads);
        this.eyeX = x;
        this.eyeZ = z;
        this.roads = new TiledRoads(card, laid, roads);
        try {
            this.ground = new Formed(card, new Look(laid, new Surface(new Colour(GRASS), List.of(),
                    new Colour(0, 0, 0), 1)), new Cuboid(1, 1, 1).formed());
        } catch (final RuntimeException refused) {
            this.roads.close();
            throw refused;
        }
    }

    @Override
    public boolean onTheFlat() {
        return false;
    }

    @Override
    public Obstacles inTheWay() {
        saidX = eyeX;
        saidZ = eyeZ;
        return underfoot.at(eyeX, eyeZ);
    }

    @Override
    public Optional<Obstacles> rearranged() {
        return Math.hypot(eyeX - saidX, eyeZ - saidZ) > STRAYED ? Optional.of(inTheWay()) : Optional.empty();
    }

    @Override
    public void readied(final Camera camera) {
        eyeX = camera.eye().x();
        eyeZ = camera.eye().z();
        roads.readied(eyeX, eyeZ);
    }

    @Override
    public boolean settled() {
        return roads.settled();
    }

    @Override
    public String said() {
        return roads.said();
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        ground.drawn(pass, new Mat4(new Vec3(eyeX, -DEEP / 2, eyeZ)).times(new Sized(WIDE, DEEP, WIDE).matrix()),
                camera, 1);
        roads.drawn(pass, camera);
    }

    @Override
    public void close() {
        ground.close();
        roads.close();
    }
}
