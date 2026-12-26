package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Levelled;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Sliding;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.index.Bounds;
import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.IntStream;

/**
 * A land on the card at two levels and no more: as fine as it is made, and one so many times plainer; each a mesh to
 * every ground of every square of it, sent once and never again. Each frame a square is drawn at the one or the other,
 * by where the eye is; and drawn fine, its points stand wherever between the two the boundary's rule has them.
 */
final class LevelsDrawn implements AutoCloseable {

    /** How many of the finest patches a square of land has each way. */
    private static final int SIZE = 32;
    /** How far down a skirt hangs, of how wide a square is: as every land's blocks have it. */
    private static final double HUNG = 0.35;

    /** One square of land as the card has it. */
    private record Square(Bounds box, Map<Skin, Shaped> fine, Map<Skin, Shaped> plain) {
    }

    private record Made(Bounds box, Map<Skin, Levelled> fine, Map<Skin, Levelled> plain) {
    }

    private final Change change;
    private final int ratio;
    private final LevelLooks looks;
    private final List<Square> all = new ArrayList<>();
    private final Setting setting;
    private int fine;

    /** {@code land}, whose points {@code grid} has, its plainer level as many times plainer as {@code setting} says. */
    LevelsDrawn(final Card card, final LevelLooks looks, final Relief land, final Grid grid, final Change change,
                final Setting setting) {
        this.change = change;
        this.setting = setting;
        this.ratio = setting.ratio();
        this.looks = looks;
        final double foot = land.foot().orElseThrow(() -> new IllegalArgumentException("a land drawn by itself has a"
                + " level foot"));
        final int across = grid.patches() / SIZE;
        // land that changes at once has a step wherever its two levels meet, and hides it as every land's blocks do
        final double skirt = change == Change.AT_ONCE || change == Change.AT_ONCE_LIT ? HUNG * SIZE * grid.step() : 0;
        // worked out beside each other, and put on the card one after another
        final List<Made> made = IntStream.range(0, across * across).parallel().mapToObj(at -> new Chunk(grid, at % across
                * SIZE, at / across * SIZE, SIZE, ratio, foot, skirt)).map(chunk -> new Made(chunk.box(), chunk.fine(),
                        change.lit() ? chunk.plainAsFine() : chunk.plain())).toList();
        for (final Made one : made) {
            all.add(new Square(one.box(), sent(card, one.fine()), sent(card, one.plain())));
        }
    }

    private Map<Skin, Shaped> sent(final Card card, final Map<Skin, Levelled> meshes) {
        final Map<Skin, Shaped> sent = new LinkedHashMap<>();
        meshes.forEach((skin, mesh) -> sent.put(skin, new Shaped(card, looks.laid(), mesh)));
        return sent;
    }

    /** How many times as large the plainer level's patches are. */
    int ratio() {
        return ratio;
    }

    /** What was last drawn, in a line. */
    String said() {
        return fine + " of " + all.size() + " squares of land drawn as finely as they are made";
    }

    /** All of it as {@code camera} sees it; or, gathered for rays, as they are to meet it. */
    void drawn(final Pass pass, final Camera camera) {
        final Camera by = setting.by(camera);
        final Vec3 ahead = ahead(by);
        final Setting.Rays rays = setting.rays();
        final Predicate<Square> near = change == Change.NEVER ? square -> true : square -> setting.boundary()
                .reaches(square.box(), by.eye(), ahead, setting.band());
        if (pass.gathers()) {
            // rays meet a mesh as it was sent, however far its points have slid as it is drawn
            drawn(pass, camera, rays == Setting.Rays.DRAWN ? near : square -> rays == Setting.Rays.FINE, by);
        } else {
            fine = (int) all.stream().filter(near).count();
            drawn(pass, camera, near, by);
        }
    }

    private void drawn(final Pass pass, final Camera camera, final Predicate<Square> near, final Camera by) {
        // only what slides goes by the boundary's own rule: all else is a circle beyond everything, so nothing slides
        final boolean slides = change == Change.BLENDED;
        final Boundary rule = slides ? setting.boundary() : new Round();
        final Sliding.Told sliding = (slides ? setting.band() : new Band()).told(ahead(by), camera.eye()
                .minus(by.eye()));
        final Map<Looked, Filling> told = new IdentityHashMap<>();
        for (final Square square : all) {
            (near.test(square) ? square.fine() : square.plain()).forEach((skin, shaped) -> {
                final Looked look = looks.of(skin, rule);
                look.drawn(pass, shaped, told.computeIfAbsent(look, one -> one.told(camera, looks.wears(), sliding)));
            });
        }
    }

    /** Which way the camera looks, on the level and one long; where it looks straight down, its up is ahead. */
    private Vec3 ahead(final Camera camera) {
        final Vec3 level = new Vec3(camera.ahead().x(), 0, camera.ahead().z());
        final Vec3 way = level.length() > 1e-3 ? level : new Vec3(camera.up().x(), 0, camera.up().z());
        return way.unit();
    }

    @Override
    public void close() {
        all.forEach(square -> {
            square.fine().values().forEach(Shaped::close);
            square.plain().values().forEach(Shaped::close);
        });
        all.clear();
    }
}
