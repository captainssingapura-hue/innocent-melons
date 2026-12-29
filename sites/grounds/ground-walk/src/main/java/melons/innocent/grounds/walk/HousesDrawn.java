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
import melons.innocent.building.mocks.HouseMock;
import melons.innocent.building.mocks.Housing;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The stand-in houses of a land on the card: each {@link Housing} once, its mock in the lab's painted render, and every
 * house that is one a copy of it where it stands, so a land's thousands of houses are a few draws. What
 * they are to whoever comes to one is the scene's ({@link HousesInScene}). Those near the eye stand for rays
 * ({@link Scattered}), so they cast shadows and show in mirrors, unless {@code -Dland.houses.shadows=false}.
 */
public final class HousesDrawn implements AutoCloseable {

    /** A house, every one of it, and which of them cast a shadow. */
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
        for (final Housing one : Housing.values()) {
            final List<Housed> these = all.stream().filter(house -> house.house() == one).toList();
            if (!these.isEmpty()) {
                final HouseMock mock = new HouseMock(one.sheet());
                final Whole whole = new Whole(card, laid, mock.parts().stream().map(part -> new Whole.Piece(render,
                        part.tint(), part.mesh(), new Mat4())).toList());
                final Copies copies = card.copies(laid, these.size()).filled(these.stream().map(house -> laid.copied(
                        placed(house))).toList());
                drawn.add(new Drawn(whole, copies, stands ? Optional.of(new Scattered(these.stream().map(house ->
                        mock.within(house.foot(), house.sized())).toList(), new Casting().within()))
                        : Optional.empty()));
            }
        }
    }

    /** Where a house stands: sized, turned about the upright, then moved to its foot. */
    public Mat4 placed(final Housed house) {
        return new Mat4(new Vec3(house.foot().across(), house.foot().up(), house.foot().along())).times(new Turned(
                new Vec3(0, 1, 0), house.turned()).matrix()).times(new Sized(house.sized()).matrix());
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
