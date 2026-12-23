package melons.innocent.grounds.villages;

import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.shade.Laid;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.walk.Stacked;
import melons.innocent.grounds.works.Besides;
import melons.innocent.houses.walk.Roofed;
import melons.innocent.houses.walk.Roofs;
import melons.innocent.houses.walk.Shown;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * The houses of a land that knows only where houses are, truly there: each a village house of frame and tiles on a
 * plinth of stone, gone about, walked into and up onto. In the scene they are one thing, "the village", whose houses
 * are made as they are met; on the card each kind of house is there once and every house is a copy of it, its roof in
 * laid tiles near by and baked further off.
 *
 * @param land  the land as it was, with its stand-ins
 * @param homes which houses stand on it
 */
public record Village(Relief land, Homes homes) implements Besides {

    /** What it is called in the scene. */
    public static final String NAME = "the village";

    /** The houses of {@code land}, none on any of the ground {@code kept} for something else. */
    public Village(final Relief land, final List<Oblong> kept) {
        this(land, new Homes(land, new HouseKinds(), kept));
    }

    /** {@code heights}, which are the land's, with no stand-ins, and nothing growing where a house is. */
    public Heights cleared(final Heights heights) {
        return new Cleared(heights, homes);
    }

    @Override
    public Changes into(final Changes changes) {
        return changes.rooted(NAME, new HomesInScene(homes, new Stacked(land).umbrella().bounds()), new Frame());
    }

    @Override
    public Place drawn(final Card card, final Laid laid, final Place around, final Gallery gallery,
                       final Supplier<Scene> scene) {
        final List<Home> all = homes.all();
        final HomesDrawn walls;
        try {
            walls = new HomesDrawn(card, laid, around, homes.kinds(), all);
        } catch (final RuntimeException refused) {
            around.close();
            throw refused;
        }
        // the roofs are said to stand for good where they do, so nobody asks the scene for hundreds of them
        final List<Roofs.Roof> roofs = all.stream().flatMap(home -> homes.kinds().roof(home.kind()).stream().map(
                roof -> new Roofs.Roof(home.name(), roof.tiles(), Optional.of(home.stands())))).toList();
        return new Roofed(card, laid, walls, roofs, scene, Shown.NEAR.asked(), Optional.of(gallery));
    }
}
