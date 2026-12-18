package melons.innocent.grounds.core;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Materials;

/** What a spot of a made piece of ground may hold: nothing, or one of the kinds of ground it is laid with. */
public enum Ground {

    NOTHING, GRASS, ROOTZONE, DRAINAGE, SUBSOIL, SOIL, ROCK;

    /** What it is drawn as: a material of the lab's. */
    public Node material() {
        return switch (this) {
            case GRASS -> new Materials.Turf();
            case ROOTZONE -> new Materials.Sand();
            case DRAINAGE -> new Materials.Gravel();
            case SUBSOIL, SOIL -> new Materials.Topsoil();
            case ROCK -> new Materials.Bedrock();
            case NOTHING -> throw new IllegalStateException("nothing is of no material");
        };
    }
}
