package melons.innocent.grounds.walk;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Block;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.form.Drum;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * The ride on the card: the shuttle's deck, the turntable on it and the garden on that, each drawn where the scene says
 * it stands at that moment, moved and turned as it is. The garden's mesh is the one it has anywhere.
 */
final class RidePlace implements Place {

    private static final double GROUND = 200_000;
    private static final double SLAB = 100;
    private static final double UNDER = 2;

    private final Supplier<Scene> scene;
    private final Optional<Engines> walking;
    private final Dial figure = new Dial("The figure", List.of("the bot", "the robot dog"),
            "dog".equals(System.getProperty("pitch.figure", "bot")) ? 1 : 0);
    private final Laid laid;
    private final String said;
    private Looks looks;
    private Shaped ground;
    private Shaped plate;
    private Looked paved;
    private Looked steel;
    private Whole deck;
    private Copies decked;
    private Whole garden;
    private Copies gardened;

    RidePlace(final Card card, final Laid laid, final Ride ride, final Supplier<Scene> scene,
              final Optional<Engines> walking) {
        this.scene = scene;
        this.walking = walking;
        this.laid = laid;
        try {
            looks = new Looks(card, laid);
            final Surfaced surfaces = new Surfaced();
            paved = looks.of(surfaces.of(new Materials.Concrete()));
            steel = looks.of(surfaces.of(new Materials.BrushedSteel()));
            ground = new Shaped(card, laid, new Cuboid(2 * GROUND, SLAB, 2 * GROUND).formed(), false);
            plate = new Shaped(card, laid, new Drum().formed(), true);
            final List<Whole.Piece> pieces = new ArrayList<>();
            for (final Bounds box : ride.deck()) {
                pieces.add(new Whole.Piece(looks.of(surfaces.of(new Materials.Gunmetal())), new Vec3(1, 1, 1),
                        new Block(new Vec3(box.least().across(), box.least().up(), box.least().along()), new Vec3(
                                box.most().across(), box.most().up(), box.most().along())).formed(), new Mat4()));
            }
            deck = new Whole(card, laid, pieces);
            decked = card.copies(laid, 1);
            garden = new Whole(card, laid, new Meshed(looks, surfaces).pieces(ride.laid().faces(ride.garden())));
            gardened = card.copies(laid, 1);
            final Bounds box = ride.laid().box(ride.garden());
            said = String.format("a garden of %.0f by %.0f m, %s", (box.most().along() - box.least().along()) / 100,
                    (box.most().across() - box.least().across()) / 100, ride.garden().said());
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /** Where what stands at {@code path} is now: the matrix that takes its own frame to the world's. */
    private Mat4 stands(final Path path) {
        return new Standing(scene.get().frame(path)).matrix();
    }

    @Override
    public Obstacles inTheWay() {
        return Obstacles.NONE;
    }

    @Override
    public boolean onTheFlat() {
        return false;
    }

    @Override
    public String said() {
        final Spot at = scene.get().frame(new Path(Ride.GARDEN)).outward(new Spot(0, 0, 0));
        return said + String.format("%nit is %.1f m along and %.1f m up now", at.along() / 100, at.up() / 100);
    }

    @Override
    public List<Dial> dials() {
        return walking.isPresent() ? List.of(figure) : List.of();
    }

    @Override
    public void readied(final Camera camera) {
        walking.ifPresent(engines -> engines.chosen(figure.step()));
        decked.filled(List.of(new Filling(laid.copy()).with("copied", stands(new Path(Ride.SHUTTLE, "deck"))
                .columns())));
        gardened.filled(List.of(new Filling(laid.copy()).with("copied", stands(new Path(Ride.GARDEN)).columns())));
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        paved.drawn(pass, ground, new Mat4(new Vec3(0, -SLAB / 2 - UNDER, 0)), camera, 1);
        deck.drawn(pass, camera, decked);
        steel.drawn(pass, plate, stands(new Path(Ride.TABLE, "table")).times(new Mat4(new Vec3(0, Ride.PLATE / 2,
                0))).times(new Sized(2 * Ride.ROUND, Ride.PLATE, 2 * Ride.ROUND).matrix()), camera, 1);
        garden.drawn(pass, camera, gardened);
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        garden.seenThrough(pass, camera, gardened);
    }

    @Override
    public void close() {
        for (final AutoCloseable one : new AutoCloseable[] {deck, decked, garden, gardened, ground, plate, looks}) {
            if (one != null) {
                try {
                    one.close();
                } catch (final Exception refused) {
                    throw new IllegalStateException(refused);
                }
            }
        }
        deck = null;
        decked = null;
        garden = null;
        gardened = null;
        ground = null;
        plate = null;
        looks = null;
    }
}
