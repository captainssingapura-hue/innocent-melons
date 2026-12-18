package melons.innocent.grounds.walk;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.TileAt;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * A square of natural land on the card: each tile of the stack its own mesh, made from how its faces are laid out, set
 * where the stack puts it. There is no ground drawn but the land.
 */
public final class LandPlace implements Place {

    private record Drawn(String name, Whole whole, Copies copies) {
    }

    private Predicate<String> only = name -> true;

    private final List<Drawn> all = new ArrayList<>();
    private final Optional<Engines> walking;
    private final Dial figure = new Dial("The figure", List.of("the bot", "the robot dog"),
            "dog".equals(System.getProperty("pitch.figure", "bot")) ? 1 : 0);
    private final String said;
    private Looks looks;

    public LandPlace(final Card card, final Laid laid, final Stacked land, final Optional<Engines> walking) {
        this(card, laid, land, walking, String.format("a basin, a plateau %.0f m up, a valley between",
                land.relief().high() / 100));
    }

    /** As the other, saying of the land {@code what} it is. */
    public LandPlace(final Card card, final Laid laid, final Stacked land, final Optional<Engines> walking,
                     final String what) {
        this.walking = walking;
        try {
            looks = new Looks(card, laid);
            final Meshed meshed = new Meshed(looks, new Surfaced());
            long triangles = 0;
            for (final TileAt at : land.tiles()) {
                // only a tile's faces are asked for the picture; its shape waits until something reaches into it
                final List<Whole.Piece> pieces = meshed.pieces(land.faces(at));
                if (!pieces.isEmpty()) {
                    final Whole whole = new Whole(card, laid, pieces);
                    final Spot corner = land.stack().corner(at);
                    all.add(new Drawn(at.toString(), whole, card.copies(laid, 1).filled(List.of(new Filling(
                            laid.copy()).with("copied", new Mat4(new Vec3(corner.across(), corner.up(),
                            corner.along())).columns())))));
                    triangles += whole.triangles();
                }
            }
            said = String.format("a square of land %.1f km each way in %d tiles of %.0f m, %d of them drawn, %d"
                    + " triangles: %s", land.relief().side() / 100_000,
                    land.tiles().size(), land.relief().tile() / 100, all.size(), triangles, what);
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /** Has only the tiles drawn whose names pass; every tile, unless said. */
    public void only(final Predicate<String> passes) {
        this.only = passes;
    }

    /** How many tiles have anything to draw, and how many of them are drawn now. */
    public String drawing() {
        return all.stream().filter(one -> only.test(one.name())).count() + " of " + all.size();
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
        return said;
    }

    @Override
    public List<Dial> dials() {
        return walking.isPresent() ? List.of(figure) : List.of();
    }

    @Override
    public void readied(final Camera camera) {
        walking.ifPresent(engines -> engines.chosen(figure.step()));
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        all.stream().filter(one -> only.test(one.name())).forEach(one -> one.whole().drawn(pass, camera,
                one.copies()));
    }

    @Override
    public void close() {
        all.forEach(one -> {
            one.whole().close();
            one.copies().close();
        });
        all.clear();
        if (looks != null) {
            looks.close();
            looks = null;
        }
    }
}
