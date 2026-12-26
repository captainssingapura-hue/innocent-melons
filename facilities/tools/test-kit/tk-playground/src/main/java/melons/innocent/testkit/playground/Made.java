package melons.innocent.testkit.playground;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Materials;

/** What a piece is made of, which is how it is drawn and nothing to how it is walked over. */
public enum Made {
    CONCRETE(new Materials.Concrete()),
    ASPHALT(new Materials.Asphalt()),
    TIMBER(new Materials.Timber());

    private final Material material;

    Made(final Material material) {
        this.material = material;
    }

    /** The lab's material it is. */
    public Material material() {
        return material;
    }
}
