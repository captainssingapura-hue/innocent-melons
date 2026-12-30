package melons.innocent.grounds.stated;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Still;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.walk.GrowthDrawn;
import melons.innocent.grounds.walk.HousesDrawn;
import melons.innocent.grounds.walk.Reach;
import melons.innocent.grounds.walk.Stacked;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * All that is on a land besides its ground, each part of it a {@link Layer} that comes by itself: its sea, its lakes,
 * its rivers, its houses and what grows. Each goes by as much of what is stated as bears on it, so stating anything
 * else leaves it as it is.
 */
final class Parts implements AutoCloseable {

    /** How long the same must be stated before what is slow to put on the card is fitted to it, in seconds. */
    private static final double STILL = 0.4;

    /** What grows on a land, and that land as it is stated. */
    private record Planted(Relief land, List<Grown> all) {
    }

    private final Layer<Sea, Double, Waters.Formed> sea;
    private final Map<Part, Layer<?, Stated, ?>> layers = new EnumMap<>(Part.class);
    private final Looks looks;
    private final Gallery gallery;

    /**
     * Those of {@code real}, whose land is {@code on}, worked out on {@code workers}; {@code by} says how it is
     * covered as anything is stated, {@code icing} what of its lakes is frozen, and {@code reached} where a sea would
     * come. Where the land is {@code wooded}, all
     * that grows is drawn with its ground and is none of these.
     */
    Parts(final Card card, final Laid laid, final RealLand real, final Stacked on, final Executor workers,
          final Function<Stated, Restated> by, final Function<Stated, Icing> icing, final Supplier<Sea> reached,
          final boolean wooded) {
        final Relief land = on.relief();
        this.looks = new Looks(card, laid);
        this.gallery = new Gallery(card);
        final Surfaced surfaced = new Surfaced();
        final Map<Material, Looked> tops = new HashMap<>();
        for (final Material top : List.of(new Materials.LakeWater(), new Materials.Ice(), new Materials.Snow())) {
            tops.put(top, looks.of(surfaced.of(top)));
        }
        final Looked water = tops.get(new Materials.LakeWater());
        final double base = real.heights().base();
        this.sea = new Layer<>(workers, reached, (where, stands) -> new Waters.Formed(new SeaSheet(where, (stands - base)
                * 100).mesh(), (stands - base) * 100, water), formed -> new Waters(card, laid, formed, formed.prepared()
                .triangles() == 0 ? "it reaches nowhere here" : "there"), 0);
        final Still still = new Still(land);
        final Function<Waters.Formed, Drawn> wet = formed -> new Waters(card, laid, formed, formed.said());
        layers.put(Part.LAKES, new Layer<List<Still.Lying>, Stated, Waters.Formed>(workers, () -> {
            final List<Still.Lying> all = new ArrayList<>(still.pools());
            all.addAll(still.outside(real.heights().standing(land::high)));
            return all;
        }, (all, stated) -> new Waters.Formed(icing.apply(stated).on(by.apply(stated).lying(all)), tops), wet, STILL));
        // running water is taken to stay open
        layers.put(Part.RIVERS, new Layer<List<Still.Lying>, Stated, Waters.Formed>(workers, () -> still.outside(real
                .heights().running(land::high)), (all, stated) -> new Waters.Formed(by.apply(stated).lying(all)
                .stream().map(Iced::new).toList(), tops), wet, STILL));
        layers.put(Part.HOUSES, new Layer<List<Housed>, Stated, List<Housed>>(workers, () -> real.shape().houses(
                land::high), (all, stated) -> by.apply(stated).standing(all), all -> new Houses(new HousesDrawn(card,
                laid, all), all), STILL));
        // its far woods are baked with the ground they stand on, so that has to be as it is stated too
        layers.put(Part.GROWTH, new Layer<List<Grown>, Stated, Planted>(workers, () -> wooded ? List
                .of() : on.ground().all(), (all, stated) -> new Planted(land.having(by.apply(stated)), by.apply(stated)
                        .growing(all)), planted -> new Growth(new GrowthDrawn(card, laid, planted.land(),
                                planted.all(), gallery, new Reach())), STILL));
    }

    /** Looked after for a picture, as is {@code stated} now, those there are {@code of} the land, at so many seconds. */
    void tended(final Stated stated, final Natural of, final Camera camera, final double at) {
        sea.tended(stated.sea().isPresent(), stated.sea().orElse(of.lowest()), at);
        final Stated wetted = new Stated().sea(stated.sea());
        layers.forEach((part, layer) -> layer.tended(stated.shown().contains(part) && of.offered().contains(part),
                part == Part.GROWTH ? stated.bearing() : part == Part.LAKES ? stated.icing() : wetted, at));
        shown().forEach(one -> one.readied(camera));
    }

    /** Those there, the sea last. */
    List<Drawn> shown() {
        final List<Drawn> all = new ArrayList<>();
        layers.values().forEach(layer -> layer.shown().ifPresent(all::add));
        sea.shown().ifPresent(all::add);
        return all;
    }

    /** What was stated when what grows was last put there; nothing, where none is there. */
    Optional<Stated> grown() {
        return layers.get(Part.GROWTH).of();
    }

    /** The stand-in houses that are there now. */
    List<Housed> housed() {
        return layers.get(Part.HOUSES).shown().filter(Houses.class::isInstance).map(one -> ((Houses) one).all()).orElse(
                List.of());
    }

    /** The lakes that are there now and are walked on. */
    List<Iced> frozen() {
        return layers.get(Part.LAKES).shown().filter(Waters.class::isInstance).map(one -> ((Waters) one).waters()
                .stream().filter(Iced::bears).toList()).orElse(List.of());
    }

    boolean settled() {
        return sea.settled() && layers.values().stream().allMatch(Layer::settled);
    }

    /** How it goes with each. */
    Map<Part, String> said(final Natural of) {
        final Map<Part, String> all = new EnumMap<>(Part.class);
        layers.forEach((part, layer) -> all.put(part, of.offered().contains(part) ? layer.said() : "none here"));
        return all;
    }

    /** How it goes with the sea. */
    String sea() {
        return sea.said();
    }

    @Override
    public void close() {
        layers.values().forEach(Layer::close);
        sea.close();
        gallery.close();
        looks.close();
    }
}
