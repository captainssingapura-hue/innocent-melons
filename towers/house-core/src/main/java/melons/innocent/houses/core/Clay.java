package melons.innocent.houses.core;

import com.example.fxsuite.texture.materials.Materials;
import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.faces.Cover;

/** The colour a house's tiles came out of the kiln: so much red, green and blue. */
public record Clay(double red, double green, double blue) implements Scalar {

    /** The blue-grey of a tile fired with its kiln sealed. */
    public Clay() {
        this(0.36, 0.39, 0.42);
    }

    public Cover cover() {
        return new Cover(new Materials.ClayTile(), red, green, blue, false);
    }
}
