package melons.innocent.towers.walk;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Lamp;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.States;
import melons.innocent.towers.core.Matrix;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Supplier;

/**
 * The matrix of towers on the card, on concrete: each tower one mesh made from how its faces and its panels' are laid
 * out as they are in the scene, and made again when a panel of it is in another state. Nothing here knows what a tower
 * is, or what states a panel has.
 */
public final class TowersPlace implements Place {

    /** How far the ground reaches each way and how thick it is, in centimetres. */
    private static final double GROUND = 200_000;
    private static final double THICK = 100;

    /** How many towers are still said one by one in the walk's window. */
    private static final int LISTED = 20;

    /** A tower's mesh, where it stands, and the states of its parts that the mesh was made for. */
    private record Stood(Whole whole, Copies copies, States made) {
    }

    private final Card card;
    private final Laid laid;
    private final List<Stand> stands;
    private final Supplier<Scene> scene;
    private final Optional<Engines> walking;
    /** Which figure goes about: the bot, or the robot dog. */
    private final Dial figure = new Dial("The figure", List.of("the bot", "the robot dog"),
            "dog".equals(System.getProperty("towers.figure", "bot")) ? 1 : 0);
    private final Map<String, Stood> all = new TreeMap<>();
    /** The lights each thing gives, where it stands; and all of them together, kept until a thing is made again. */
    private final Map<String, List<Lamp>> lit = new TreeMap<>();
    private List<Lamp> lights = List.of();
    private LampsOf lampsOf;
    private Meshing meshing;
    private Looks looks;
    private Shaped ground;
    private Looked paved;
    private final boolean grounded;
    private int remade;

    /** The matrix as it is set beforehand, nothing of it ever changed. */
    TowersPlace(final Card card, final Laid laid, final Stand stand) {
        this(card, laid, stand, new Fixed(stand.scene()), Optional.empty());
    }

    /**
     * The matrix as it is in whatever scene {@code scene} gives, asked before each frame; whichever figure is chosen in
     * the walk's window is the one of {@code walking} that goes about.
     */
    public TowersPlace(final Card card, final Laid laid, final Stand stand, final Supplier<Scene> scene,
                final Optional<Engines> walking) {
        this(card, laid, stand, scene, walking, true);
    }

    /** As the other, drawing the level ground under the towers only where {@code grounded}. */
    public TowersPlace(final Card card, final Laid laid, final Stand stand, final Supplier<Scene> scene,
                final Optional<Engines> walking, final boolean grounded) {
        this(card, laid, List.of(stand), scene, walking, grounded);
    }

    /**
     * As the other, the buildings of each of {@code stands}, which may each be of another kind, drawn together as
     * one place.
     */
    public TowersPlace(final Card card, final Laid laid, final List<Stand> stands, final Supplier<Scene> scene,
                final Optional<Engines> walking, final boolean grounded) {
        this.grounded = grounded;
        this.walking = walking;
        this.card = card;
        this.laid = laid;
        this.stands = List.copyOf(stands);
        this.scene = scene;
        try {
            looks = new Looks(card, laid);
            final Surfaced surfaces = new Surfaced();
            meshing = new Meshing(looks, surfaces);
            lampsOf = new LampsOf(looks, surfaces);
            stands.forEach(stand -> stand.fits(meshing.needs()));
            paved = looks.of(surfaces.of(new Materials.Concrete()));
            ground = new Shaped(card, laid, new Cuboid(2 * GROUND, THICK, 2 * GROUND).formed(), false);
            followed();
            remade = 0;
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /** The scene that never changes. */
    private record Fixed(Scene scene) implements Supplier<Scene> {

        @Override
        public Scene get() {
            return scene;
        }
    }

    /**
     * Makes again the mesh of each tower whose parts are in other states than its mesh was made for, and the lights
     * of all together where any was.
     */
    private void followed() {
        final Scene now = scene.get();
        final int before = remade;
        for (final Stand stand : stands) {
            for (final Matrix.Stood one : stand.matrix().stood()) {
                followed(now, stand, one);
            }
        }
        if (remade != before) {
            lights = lit.values().stream().flatMap(List::stream).toList();
        }
    }

    /** Makes the mesh of {@code one} of {@code stand} again if its parts are in other states than it was made for. */
    private void followed(final Scene now, final Stand stand, final Matrix.Stood one) {
        final String name = stand.name(one);
        final States states = now.states(name);
        final Stood before = all.get(name);
        if (before == null || !before.made().equals(states)) {
            final Faces faces = stand.faces(one, now);
            final Whole whole = new Whole(card, laid, meshing.pieces(faces));
            lit.put(name, lampsOf.of(faces, now.frame(new Path(name))));
            // where the scene has it, whatever it stands on, and turned as it is there
            final Copies copies = card.copies(laid, 1).filled(List.of(new Filling(laid.copy()).with("copied",
                    placed(now.frame(new Path(name))).columns())));
            all.put(name, new Stood(whole, copies, states));
            if (before != null) {
                before.whole().close();
                before.copies().close();
            }
            remade++;
        }
    }

    /** The matrix that takes a point of a thing's own frame to where {@code frame} puts it, moved and turned. */
    private Mat4 placed(final Frame frame) {
        final Spot at = frame.outward(new Spot(0, 0, 0));
        final Spot right = frame.outward(new Spot(1, 0, 0)).minus(at);
        final Spot up = frame.outward(new Spot(0, 1, 0)).minus(at);
        final Spot ahead = frame.outward(new Spot(0, 0, 1)).minus(at);
        // each of the frame's own ways is a column, so a point's share of each is carried along it
        return new Mat4(new double[] {right.across(), up.across(), ahead.across(), at.across(),
                right.up(), up.up(), ahead.up(), at.up(),
                right.along(), up.along(), ahead.along(), at.along(),
                0, 0, 0, 1});
    }

    /** How many times a tower's mesh has been made again since the first. */
    int remade() {
        return remade;
    }

    /** How many triangles they are drawn with. */
    long triangles() {
        return all.values().stream().mapToLong(one -> one.whole().triangles()).sum();
    }

    @Override
    public List<Dial> dials() {
        return walking.isPresent() ? List.of(figure) : List.of();
    }

    @Override
    public void readied(final Camera camera) {
        walking.ifPresent(engines -> engines.chosen(figure.step()));
        followed();
    }

    @Override
    public String said() {
        final String what = all.size() > LISTED ? " varied towers, " : " towers of one skeleton, ";
        final StringBuilder lines = new StringBuilder(all.size() + what + triangles()
                + " triangles in " + all.values().stream().mapToInt(one -> one.whole().draws()).sum() + " draws; "
                + scene.get().stated().size() + " panels changed in play, " + remade + " meshes made again");
        String row = "";
        // of a great many, how many says enough
        final List<Matrix.Stood> said = all.size() > LISTED ? List.of() : stands.stream().flatMap(stand -> stand
                .matrix().stood().stream()).toList();
        for (final Matrix.Stood one : said) {
            lines.append(one.row().equals(row) ? ", " : "\n" + one.row() + ": ").append(one.said());
            row = one.row();
        }
        return lines.toString();
    }

    @Override
    public List<Lamp> lights() {
        return lights;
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
    public void drawn(final Pass pass, final Camera camera) {
        if (grounded) {
            paved.drawn(pass, ground, new Mat4(new Vec3(0, -THICK / 2, 0)), camera, 1);
        }
        all.values().forEach(one -> one.whole().drawn(pass, camera, one.copies()));
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        all.values().forEach(one -> one.whole().seenThrough(pass, camera, one.copies()));
    }

    @Override
    public void close() {
        all.values().forEach(one -> {
            one.whole().close();
            one.copies().close();
        });
        all.clear();
        if (ground != null) {
            ground.close();
            ground = null;
        }
        if (looks != null) {
            looks.close();
            looks = null;
        }
    }
}
