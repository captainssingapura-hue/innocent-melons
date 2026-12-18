package melons.innocent.grounds.core;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;

/** What a spot of a made piece of ground may hold: nothing, or one of the kinds of ground it is laid with. */
public enum Ground {

    NOTHING, GRASS, ROOTZONE, DRAINAGE, SUBSOIL, SOIL, ROCK, SCREE, SNOW, FOREST;

    /** What it is drawn as: a material of the lab's. */
    public Node material() {
        return switch (this) {
            case GRASS -> new Materials.Turf();
            case ROOTZONE -> new Materials.Sand();
            case DRAINAGE -> new Materials.Gravel();
            case SUBSOIL, SOIL -> new Materials.Topsoil();
            case ROCK -> new Materials.Bedrock();
            case SCREE -> new Materials.Gravel();
            // the lab has no snow yet: white gloss paint stands in for it
            case SNOW, FOREST -> new Materials.GlossPaint();
            case NOTHING -> throw new IllegalStateException("nothing is of no material");
        };
    }

    /** What a face of it is covered with: its material, and for snow its white. */
    public Cover cover() {
        return switch (this) {
            case SNOW -> new Cover(material(), 0.93, 0.95, 0.98, false);
            // the lab has no forest seen from afar either: a dark green paint stands in for it
            case FOREST -> new Cover(material(), 0.12, 0.26, 0.11, false);
            default -> new Cover(material());
        };
    }
}
