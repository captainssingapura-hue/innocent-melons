package melons.innocent.grounds.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Scattered;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The stand-in houses of a land on the card: each sort of house once, its walls and roof in the lab's painted render,
 * and every house of that sort a copy of it where it stands, so a land's thousands of houses are a few draws. They are
 * in nobody's way. Those near the eye stand for rays ({@link Scattered}), so they cast shadows and show in mirrors,
 * unless {@code -Dland.houses.shadows=false}.
 */
public final class HousesDrawn implements AutoCloseable {

    /** A sort of house, every one of it, and which of them cast a shadow. */
    private record Drawn(Whole whole, Copies copies, Optional<Scattered> casting) {
    }

    private final List<Drawn> drawn = new ArrayList<>();
    private final Looks looks;
    private final int houses;

    /** All the houses {@code land} knows of. */
    public HousesDrawn(final Card card, final Laid laid, final Relief land) {
        this(card, laid, land.heights().map(heights -> heights.houses(land::high)).orElse(List.of()));
    }

    /** {@code all} the houses there are to be. */
    public HousesDrawn(final Card card, final Laid laid, final List<Housed> all) {
        this.looks = new Looks(card, laid);
        this.houses = all.size();
        final Looked render = looks.of(new Surfaced().of(new Materials.Render()));
        final boolean stands = !"false".equals(System.getProperty("land.houses.shadows"));
        for (int sort = 0; sort < Housed.SORTS; sort++) {
            final int one = sort;
            final List<Housed> these = all.stream().filter(house -> house.sort() == one).toList();
            if (!these.isEmpty()) {
                final HouseFormed formed = formed(sort);
                final Whole whole = new Whole(card, laid, List.of(new Whole.Piece(render, walls(sort), formed.walls(),
                        new Mat4()), new Whole.Piece(render, roofs(sort), formed.roof(), new Mat4())));
                final Copies copies = card.copies(laid, these.size()).filled(these.stream().map(house -> laid.copied(
                        placed(house))).toList());
                drawn.add(new Drawn(whole, copies, stands ? Optional.of(new Scattered(these.stream().map(house ->
                        formed.within(house.foot(), house.sized())).toList(), new Casting().within()))
                        : Optional.empty()));
            }
        }
    }

    /** Where a house stands: sized, turned about the upright, then moved to its foot. */
    public Mat4 placed(final Housed house) {
        return new Mat4(new Vec3(house.foot().across(), house.foot().up(), house.foot().along())).times(new Turned(
                new Vec3(0, 1, 0), house.turned()).matrix()).times(new Sized(house.sized()).matrix());
    }

    /** A sort of house's shape: a cottage, a house of two storeys, a hut, a long house. */
    public HouseFormed formed(final int sort) {
        return switch (sort) {
            case 0 -> new HouseFormed(700, 1_000, 300, 480);
            case 1 -> new HouseFormed(800, 1_200, 580, 780);
            case 2 -> new HouseFormed(600, 900, 280, 430);
            default -> new HouseFormed(900, 1_400, 320, 520);
        };
    }

    /** The colour a sort's walls are painted. */
    private Vec3 walls(final int sort) {
        return switch (sort) {
            case 0 -> new Vec3(0.86, 0.82, 0.70);
            case 1 -> new Vec3(0.90, 0.90, 0.87);
            case 2 -> new Vec3(0.62, 0.62, 0.60);
            default -> new Vec3(0.80, 0.68, 0.50);
        };
    }

    /** The colour its roof is: grey tile, or red on the long house. */
    private Vec3 roofs(final int sort) {
        return sort == 3 ? new Vec3(0.50, 0.27, 0.20) : new Vec3(0.26, 0.27, 0.29);
    }

    /** How many houses stand. */
    public int houses() {
        return houses;
    }

    /** The houses, drawn; or, gathered for rays, those near enough to cast a shadow. */
    public void drawn(final Pass pass, final Camera camera) {
        for (final Drawn one : drawn) {
            if (pass.gathers()) {
                one.casting().ifPresent(casting -> one.whole().standing(pass, camera, one.copies(), casting.by(pass,
                        camera)));
            } else {
                one.whole().drawn(pass, camera, one.copies());
            }
        }
    }

    @Override
    public void close() {
        drawn.forEach(one -> {
            one.whole().close();
            one.copies().close();
        });
        drawn.clear();
        looks.close();
    }
}
