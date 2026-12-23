package melons.innocent.houses.walk;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Lamp;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.scene.Scene;
import melons.innocent.houses.core.Tiled;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * A place with houses in it, and the tiles of their roofs drawn on them, each where the scene has its house. The place
 * draws everything else of a house, the plain decks of its slopes among it, and knows nothing of tiles; so the same
 * houses are drawn without this, or with something else in its stead. Roofs tiled alike are one mesh, drawn a copy to
 * each house.
 *
 * <p>A roof near by is every tile of it, truly there. One further off is its outline's tiles alone, along its eaves,
 * its verges and its ridge, and over the field between them on each slope a flat sheet that wears a bake of the field,
 * taken once for every roof laid the same ({@link Slope}). Further yet the outline is left out too, and the sheets are
 * drawn over the whole of each slope. {@code -Dhouses.tiles=real} or {@code baked} has every roof
 * the one or the other to begin with, {@code -Dhouses.tiles.near=} says how near is near, and
 * {@code -Dhouses.tiles.outline=} how far off an outline is laid, in metres; all may be set while the place is walked.
 * {@code -Dhouses.bake=} says how many points across a bake's pictures are.
 */
public final class Roofed implements Place {

    private static final double METRE = 100;
    /**
     * How near a roof is drawn by its tiles, in metres, unless a run says: about where, seen along its slope from the
     * ground in a window two thousand pixels high, what shows of a tile comes to two pixels, and its tiles drawn a
     * pixel at a time are no longer lines but glitter; in one half as high they are so from nearer than that.
     */
    private static final int NEAR = 50;
    /**
     * How far off the outline of a roof that is baked is laid, in metres, unless a run says: where, in such a window,
     * what stands up of a row of tiles along a ridge or a verge comes to a pixel and a half.
     */
    private static final int OUTLINE = 200;
    /**
     * How many points across a bake's pictures are, unless a run says, and as many up the slope as make a point no
     * taller than it is wide: on a usual slope one is two centimetres each way or less, and as near as a roof is baked,
     * a pixel of such a window covers two. A roof baked from nearer wants twice as many.
     */
    private static final int POINTS = 512;

    private final Place around;
    private final Card card;
    private final Laid laid;
    private final Supplier<Scene> scene;
    /** The scene as it was when the picture that is being made was begun: a value, so no step changes it. */
    private Scene standing;
    private final Map<Tiled, AlikeRoofs> all = new LinkedHashMap<>();
    private final Dial shown;
    private final Dial near = new Dial("Every tile of a roof laid out to, metres", 0, 300, Integer.getInteger(
            "houses.tiles.near", NEAR));
    private final Dial outline = new Dial("A baked roof's outline laid out to, metres", 0, 1_000, Integer.getInteger(
            "houses.tiles.outline", OUTLINE));
    private final Gallery gallery;
    /** Whether the pictures are of this alone, and go when it does. */
    private final boolean own;
    private Looks looks;
    private Optional<Slopes> slopes = Optional.empty();

    /** {@code around} with the tiles of {@code roofs}, whose houses are wherever the scene has them, drawn as asked. */
    public Roofed(final Card card, final Laid laid, final Place around, final List<Roofs.Roof> roofs,
                  final Supplier<Scene> scene) {
        this(card, laid, around, roofs, scene, Shown.NEAR.asked());
    }

    /** The same, drawn as {@code first} says to begin with. */
    public Roofed(final Card card, final Laid laid, final Place around, final List<Roofs.Roof> roofs,
                  final Supplier<Scene> scene, final Shown first) {
        this(card, laid, around, roofs, scene, first, Optional.empty());
    }

    /**
     * The same, its baked pictures among those of {@code shared}, where whatever else there is about it has any of its
     * own there: one budget for them all. With none said, it has one to itself.
     */
    public Roofed(final Card card, final Laid laid, final Place around, final List<Roofs.Roof> roofs,
                  final Supplier<Scene> scene, final Shown first, final Optional<Gallery> shared) {
        this.gallery = shared.orElseGet(() -> new Gallery(card));
        this.own = shared.isEmpty();
        this.around = around;
        this.card = card;
        this.laid = laid;
        this.scene = scene;
        this.standing = scene.get();
        this.shown = new Dial("Roofs' tiles", first.all(), first.ordinal());
        try {
            looks = new Looks(card, laid);
            final Map<Material, Surface> surfaces = new LinkedHashMap<>();
            roofs.forEach(roof -> all.computeIfAbsent(roof.tiles(), tiles -> new AlikeRoofs(card, laid, tiles,
                    material -> looks.of(surfaces.computeIfAbsent(material, new Shades()::of)))).on(roof));
            if (first == Shown.NEAR && !all.isEmpty()) {
                // both forms of every roof on the card before anything is drawn, so that nothing waits for them after
                followed(standing, new Vec3(0, 0, 0), Shown.REAL);
                followed(standing, new Vec3(0, 0, 0), Shown.BAKED);
            }
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /** Puts the tiles where the houses now are, and each roof in the form it is to be drawn in from {@code eye}. */
    private void followed(final Scene now, final Vec3 eye, final Shown how) {
        final Map<Slope, Double> nearest = new HashMap<>();
        all.values().forEach(alike -> alike.wished(now, eye, how, near.value() * METRE,
                outline.value() * METRE).ifPresent(far -> nearest.merge(
                alike.slope(), far, Math::min)));
        if (slopes.isEmpty() && !nearest.isEmpty()) {
            // the bakes of all of them, made or found kept the first time any is wanted
            slopes = Optional.of(new Slopes(card, laid, all.values().stream().map(AlikeRoofs::slope).toList(), Integer
                    .getInteger("houses.bake", POINTS), gallery));
        }
        slopes.ifPresent(bakes -> bakes.wanted(nearest));
        all.values().forEach(alike -> alike.readied(now, slopes));
    }

    /** From the next frame on, every roof drawn as {@code how} says. */
    public void shown(final Shown how) {
        shown.set(how.ordinal());
    }

    /** How many bakes they wear, where any has been drawn baked: one to each roof laid otherwise than the rest. */
    public int bakes() {
        return slopes.map(Slopes::count).orElse(0);
    }

    /** How many roofs are now drawn baked. */
    public int baked() {
        return all.values().stream().mapToInt(AlikeRoofs::baked).sum();
    }

    /** From the next frame on, roofs nearer than so many metres drawn by their tiles, where those near are. */
    public void near(final double metres) {
        near.set(metres);
    }

    /** How many triangles the roofs are now drawn in, each roof counted. */
    public long triangles() {
        return all.values().stream().mapToLong(AlikeRoofs::triangles).sum();
    }

    /** How many tiles there are on all of them. */
    public long tiles() {
        return all.values().stream().mapToLong(AlikeRoofs::tiled).sum();
    }

    @Override
    public void readied(final Camera camera) {
        begun(camera);
        loaded(camera);
    }

    @Override
    public void begun(final Camera camera) {
        around.begun(camera);
        standing = scene.get();
    }

    @Override
    public void loaded(final Camera camera) {
        around.loaded(camera);
        followed(standing, camera.eye(), Shown.values()[shown.step()]);
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        around.drawn(pass, camera);
        all.values().forEach(alike -> alike.drawn(pass, camera, slopes));
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        around.seenThrough(pass, camera);
    }

    @Override
    public void laidOver(final Pass pass, final Camera camera) {
        around.laidOver(pass, camera);
    }

    @Override
    public String said() {
        return tiles() + " tiles laid on " + all.values().stream().mapToInt(AlikeRoofs::roofs).sum() + " roofs, "
                + baked() + " of them drawn baked: " + triangles()
                + " triangles\n" + slopes.map(bakes -> bakes.said() + "\n" + (own ? gallery.said() + "\n" : "")).orElse(
                        "") + around.said();
    }

    @Override
    public Obstacles inTheWay() {
        return around.inTheWay();
    }

    @Override
    public Optional<Obstacles> rearranged() {
        return around.rearranged();
    }

    @Override
    public boolean onTheFlat() {
        return around.onTheFlat();
    }

    @Override
    public boolean settled() {
        return around.settled();
    }

    @Override
    public boolean apart() {
        return around.apart();
    }

    @Override
    public List<Dial> dials() {
        if (all.isEmpty()) {
            return around.dials();
        }
        final List<Dial> dials = new ArrayList<>(around.dials());
        dials.add(shown);
        dials.add(near);
        dials.add(outline);
        return dials;
    }

    @Override
    public void moving(final Motion observer) {
        around.moving(observer);
    }

    @Override
    public List<Lamp> lights() {
        return around.lights();
    }

    @Override
    public void close() {
        all.values().forEach(AlikeRoofs::close);
        all.clear();
        slopes.ifPresent(Slopes::close);
        slopes = Optional.empty();
        if (own) {
            gallery.close();
        }
        if (looks != null) {
            looks.close();
            looks = null;
        }
        around.close();
    }
}
