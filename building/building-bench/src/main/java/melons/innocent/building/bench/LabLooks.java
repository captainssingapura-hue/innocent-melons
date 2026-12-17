package melons.innocent.building.bench;

import com.example.fxsuite.avatar.build.Material;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;
import javafx.scene.paint.Color;
import melons.innocent.forms.Facets;
import melons.innocent.forms.Tint;
import melons.innocent.forms.fx.Hues;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * What each material a building's solids are of is drawn in when looked into closely: the texture lab's look for it,
 * where the lab has one, concrete as concrete, glass as glass, metal as steel, titanium and gun metal as themselves,
 * paint as gloss paint, brick, stone, earth; else a plain surface in the colour JavaFX draws it in. Painted, a plain
 * surface in its paint, what is under it hidden; glass tinted, the glass's look in its tint. The one place the solids'
 * materials meet the lab's, so when those give way to the lab's taxonomy of materials, only this changes.
 */
public final class LabLooks {

    private final Shades shades = new Shades();
    private final Hues hues = new Hues();
    /** The one paint and the one tinted glass there are, each told its colour with whatever is drawn in it. */
    private final Surface paint = plain(new com.example.fxsuite.vulkan.term.Tint().colour());
    private final Surface glass = tinted(shades.of(new Materials.Glass()),
            new com.example.fxsuite.vulkan.term.Tint().colour());
    private final Map<Material, Surface> bare = new EnumMap<>(Material.class);

    /** The lab's material {@code material} is, if it has one. */
    public Optional<com.example.fxsuite.texture.materials.Material> lab(final Material material) {
        return Optional.ofNullable(switch (material) {
            case CONCRETE, PRECAST -> new Materials.Concrete();
            case GLASS -> new Materials.Glass();
            case METAL -> new Materials.Steel();
            case TITANIUM -> new Materials.Titanium();
            case GUN_METAL -> new Materials.Gunmetal();
            case PAINTED, LACQUER -> new Materials.GlossPaint();
            case BRICK -> new Materials.CommonRedBrick();
            case STONE, SANDSTONE, LIMESTONE -> new Materials.DressedStone();
            case MUD, PALE_CLAY, RAMMED_EARTH, RED_EARTH -> new Materials.Adobe();
            case GRAVEL -> new Materials.Gravel();
            case GRASS, TURF, SOD -> new Materials.Turf();
            case WATER -> new Materials.Water();
            case EARTH -> new Materials.Topsoil();
            default -> null;
        });
    }

    /**
     * A surface, and the colour it is to be told.
     *
     * @param surface the surface: the very same for all that differ in colour only
     * @param tint    the colour
     */
    public record Told(Surface surface, Vec3 tint) {
    }

    /**
     * What {@code coat} is drawn in, as {@link #surface} has it, but with its colour told and not written into it. A
     * look is slow to make ready, and so however many colours there are there is one for all paint and one for glass.
     */
    public Told told(final Facets.Coat coat) {
        if (coat.tint().isPresent()) {
            final Tint tint = coat.tint().get();
            return new Told(coat.material() == Material.GLASS ? glass : paint, new Vec3(tint.red(), tint.green(),
                    tint.blue()));
        }
        if (lab(coat.material()).isEmpty()) {
            final Color hue = hues.of(coat.material());
            return new Told(paint, new Vec3(hue.getRed(), hue.getGreen(), hue.getBlue()));
        }
        return new Told(bare.computeIfAbsent(coat.material(), this::surface), new Vec3(1, 1, 1));
    }

    /** The surface {@code coat} is drawn in: painted, a plain one in its paint; glass tinted, glass in its tint. */
    public Surface surface(final Facets.Coat coat) {
        return coat.tint().map(t -> coat.material() == Material.GLASS ? tinted(surface(coat.material()), t)
                : plain(Color.color(t.red(), t.green(), t.blue()))).orElseGet(() -> surface(coat.material()));
    }

    /** {@code glass}, or a paint, its own colour {@code tint}: as much let through, mirrored and glancing as it is. */
    private Surface tinted(final Surface glass, final Tint tint) {
        return tinted(glass, new Colour(tint.red(), tint.green(), tint.blue()));
    }

    private Surface tinted(final Surface glass, final Colour colour) {
        final Surface tinted = new Surface(colour, glass.terms(),
                glass.shine(), glass.tightness()).mirroring(glass.mirror()).clear(glass.through());
        return glass.glance().map(tinted::glancing).orElse(tinted);
    }

    /**
     * The surface {@code material} is drawn in: the lab's look, or a plain one in its colour; paint and lacquer, which
     * the lab leaves to the thing to colour, the lab's in the material's own colour.
     */
    public Surface surface(final Material material) {
        if (material == Material.PAINTED || material == Material.LACQUER) {
            final Color colour = hues.of(material);
            return tinted(shades.of(new Materials.GlossPaint()), new Tint(colour.getRed(), colour.getGreen(),
                    colour.getBlue()));
        }
        return lab(material).map(shades::of).orElseGet(() -> plain(hues.of(material)));
    }

    /** {@code colour} as a plain surface, a little shine. */
    private Surface plain(final Color colour) {
        return plain(new Colour(colour.getRed(), colour.getGreen(), colour.getBlue()));
    }

    private Surface plain(final Colour colour) {
        return new Surface(colour, List.of(),
                new Colour(0.05, 0.05, 0.05), 8);
    }
}
