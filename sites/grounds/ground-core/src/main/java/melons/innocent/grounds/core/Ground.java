package melons.innocent.grounds.core;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;

/**
 * What a spot of a made piece of ground may hold: nothing, or one of the kinds of ground it is laid with. Grass is half
 * dry or dry by the time of the year, and litter is the floor of a wood with nothing green on it.
 */
public enum Ground {

    NOTHING, GRASS, ROOTZONE, DRAINAGE, SUBSOIL, SOIL, ROCK, SCREE, SNOW, FOREST, DOLOMITE, DOLOMITE_SCREE, ASPHALT,
    SAND, MUD, FADED_GRASS, DRY_GRASS, LITTER;

    /** What it is drawn as: a material of the lab's. */
    public Node material() {
        return switch (this) {
            case GRASS -> new Materials.Turf();
            case ROOTZONE -> new Materials.Sand();
            case DRAINAGE -> new Materials.Gravel();
            case SUBSOIL, SOIL -> new Materials.Topsoil();
            case ROCK -> new Materials.Bedrock();
            case SCREE -> new Materials.Gravel();
            case SNOW -> new Materials.Snow();
            case FOREST -> new Materials.Canopy();
            case DOLOMITE -> new Materials.Dolomite();
            case DOLOMITE_SCREE -> new Materials.DolomiteScree();
            case ASPHALT -> new Materials.Asphalt();
            case SAND -> new Materials.Sand();
            case MUD -> new Materials.Mud();
            case FADED_GRASS -> new Materials.FadedTurf();
            case DRY_GRASS -> new Materials.DryTurf();
            case LITTER -> new Materials.LeafLitter();
            case NOTHING -> throw new IllegalStateException("nothing is of no material");
        };
    }

    /**
     * What is under the feet of whoever stands on it: what it is drawn as, but for a wood, which is drawn as its trees'
     * tops and is stood on under them.
     */
    public Node trodden() {
        return this == FOREST ? new Materials.ForestFloor() : material();
    }

    /** What a face of it is covered with: its material. */
    public Cover cover() {
        return new Cover(material());
    }

    /**
     * What a face of it is covered with where all that grows on it is drawn standing there: what is trodden, so that a
     * wood is what lies under its trees, and not the tops of them.
     */
    public Cover floor() {
        return new Cover(trodden());
    }
}
