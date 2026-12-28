package melons.innocent.vehiclelab.drawn;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.parts.forms.Coat;

/** What the material lab has for each kind of finish: the one place a finish and its material are put together. */
public record CoatMaterials() {

    /** The material a finish of {@code kind} is drawn in. */
    public Material of(final Coat.Kind kind) {
        return switch (kind) {
            case GLOSS_PAINT -> new Materials.GlossPaint();
            case METALLIC_PAINT -> new Materials.MetallicPaint();
            case ENAMEL -> new Materials.Enamel();
            case TITANIUM -> new Materials.Titanium();
            case GUN_METAL -> new Materials.Gunmetal();
            case STEEL -> new Materials.Steel();
            case ALUMINIUM -> new Materials.Aluminium();
            case BRONZE -> new Materials.Bronze();
            case GOLD -> new Materials.Gold();
            case RUBBER -> new Materials.Rubber();
            case GLASS -> new Materials.Glass();
            case LAMP -> new Materials.LitPaper();
        };
    }
}
