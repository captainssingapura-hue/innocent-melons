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
 * The ride on the card: the shuttle's deck, the turntable on it and whatever is tried on that, each drawn where the
 * scene says it stands at that moment, moved and turned as it is. What is tried is drawn by the mesh of its own faces,
 * the one it has anywhere.
 */
public final class RidePlace implements Place {

    private static final double GROUND = 200_000;
    private static final double SLAB = 100;
    private static final double UNDER = 2;

    /** One thing drawn, where the scene has what is at its path. */
    private record Drawn(Path path, Whole whole, Copies copies) {
    }

    private final OnTheRide ride;
    private final Supplier<Scene> scene;
    private final Optional<Engines> walking;
    private final Dial figure = new Dial("The figure", List.of("the bot", "the robot dog"),
            "dog".equals(System.getProperty("pitch.figure", "bot")) ? 1 : 0);
    private final Laid laid;
    private final List<Drawn> drawn = new ArrayList<>();
    private Looks looks;
    private Shaped ground;
    private Shaped plate;
    private Looked paved;
    private Looked steel;
    private Whole deck;
    private Copies decked;

    /** The ride, its subject in whatever scene {@code scene} gives, and the figures of {@code walking} if any. */
    public RidePlace(final Card card, final Laid laid, final OnTheRide ride, final Supplier<Scene> scene,
                     final Optional<Engines> walking) {
        this.ride = ride;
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
            final Meshed meshed = new Meshed(looks, surfaces);
            for (final OnTheRide.Shown one : ride.shown()) {
                drawn.add(new Drawn(one.path(), new Whole(card, laid, meshed.pieces(one.faces())),
                        card.copies(laid, 1)));
            }
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    private Mat4 stands(final Path path) {
        return ride.drawn(scene.get(), path);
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
        final Spot at = scene.get().frame(ride.table()).outward(new Spot(0, 0, 0));
        return ride.said() + String.format("%non the ride, %.1f m along and %.1f m up now", at.along() / 100,
                at.up() / 100);
    }

    @Override
    public List<Dial> dials() {
        return walking.isPresent() ? List.of(figure) : List.of();
    }

    @Override
    public void readied(final Camera camera) {
        walking.ifPresent(engines -> engines.chosen(figure.step()));
        decked.filled(List.of(new Filling(laid.copy()).with("copied", stands(new Path(OnTheRide.SHUTTLE, "deck"))
                .columns())));
        drawn.forEach(one -> one.copies().filled(List.of(new Filling(laid.copy()).with("copied",
                stands(one.path()).columns()))));
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        paved.drawn(pass, ground, new Mat4(new Vec3(0, -SLAB / 2 - UNDER, 0)), camera, 1);
        deck.drawn(pass, camera, decked);
        steel.drawn(pass, plate, stands(new Path(OnTheRide.TABLE, "table")).times(new Mat4(new Vec3(0,
                OnTheRide.PLATE / 2, 0))).times(new Sized(2 * ride.round(), OnTheRide.PLATE, 2 * ride.round())
                .matrix()), camera, 1);
        drawn.forEach(one -> one.whole().drawn(pass, camera, one.copies()));
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        drawn.forEach(one -> one.whole().seenThrough(pass, camera, one.copies()));
    }

    @Override
    public void close() {
        drawn.forEach(one -> {
            one.whole().close();
            one.copies().close();
        });
        drawn.clear();
        for (final AutoCloseable one : new AutoCloseable[] {deck, decked, ground, plate, looks}) {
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
        ground = null;
        plate = null;
        looks = null;
    }
}
