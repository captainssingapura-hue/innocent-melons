package melons.innocent.driving.roads;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.driving.navigator.Fix;
import melons.innocent.driving.navigator.Lead;
import melons.innocent.road.spec.Padding;
import melons.innocent.road.tiles.Roads;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Roads over flat ground and under it, as a place to be driven round: drawn in tiles round the eye
 * ({@link TiledRoads}), what is solid said again each time the eye has gone some way on ({@link Underfoot}).
 */
final class RoadsPlace implements Place {

    /** How far the eye goes before what is under it is said again: less than it was said for by far. */
    private static final double STRAYED = 5_000;

    private final TiledRoads roads;
    private final Underfoot underfoot;
    private final Leading leading;
    private final Runnable each;
    private double eyeX;
    private double eyeZ;
    private double saidX;
    private double saidZ;

    /**
     * {@code roads} over {@code land} on {@code card}, looked at first from ({@code x}, {@code z}); {@code each} done
     * once a frame, on the thread that draws it and moves what is on it; the car that {@code car} says the place of led
     * along the line that {@code lead} says.
     */
    RoadsPlace(final Card card, final Laid laid, final Roads roads, final Padding.Cover land, final double x,
               final double z, final Runnable each, final Supplier<Optional<Lead>> lead,
               final Supplier<Optional<Fix>> car) {
        this.each = each;
        this.underfoot = new Underfoot(roads);
        this.eyeX = x;
        this.eyeZ = z;
        this.roads = new TiledRoads(card, laid, roads, land);
        try {
            this.leading = new Leading(card, laid, lead, car);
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
        each.run();
        leading.readied();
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
        roads.drawn(pass, camera);
        leading.drawn(pass, camera);
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        leading.seenThrough(pass, camera);
    }

    @Override
    public void close() {
        leading.close();
        roads.close();
    }
}
