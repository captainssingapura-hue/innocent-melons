package melons.innocent.building.mocks;

import com.example.fxsuite.existence.Buildings;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Every house that may stand where a land knows only that houses are thereabouts: a house more is one more here, and
 * its sheet. Their figures are about the middle of what such houses are, and no one house's.
 */
public enum Housing {

    /** One storey, rendered, under grey tiles. */
    COTTAGE("Cottage", "A home of one storey under a roof of grey tiles.", new HouseSheet(700, 1_000, 300, 480,
            new Vec3(0.86, 0.82, 0.70), new Vec3(0.26, 0.27, 0.29))),

    /** Two storeys, white. */
    TWO_STOREYS("House of two storeys", "A white home of two storeys under a roof of grey tiles.", new HouseSheet(800,
            1_200, 580, 780, new Vec3(0.90, 0.90, 0.87), new Vec3(0.26, 0.27, 0.29))),

    /** Small and low, of grey walls. */
    HUT("Hut", "A small, low house of grey walls under a roof of grey tiles.", new HouseSheet(600, 900, 280, 430,
            new Vec3(0.62, 0.62, 0.60), new Vec3(0.26, 0.27, 0.29))),

    /** One storey, long, its roof red. */
    LONG_HOUSE("Long house", "A long house of one storey, of earth-coloured walls under a roof of red tiles.",
            new HouseSheet(900, 1_400, 320, 520, new Vec3(0.80, 0.68, 0.50), new Vec3(0.50, 0.27, 0.20)));

    private final String title;
    private final String said;
    private final HouseSheet sheet;

    Housing(final String title, final String said, final HouseSheet sheet) {
        this.title = title;
        this.said = said;
        this.sheet = sheet;
    }

    /** The kind of building it is. */
    public Leaf<?> kind() {
        return new Buildings.LowBuilding();
    }

    /** What it is called. */
    public String title() {
        return title;
    }

    /** What there is to say of it. */
    public String said() {
        return said;
    }

    /** What it is, in figures. */
    public HouseSheet sheet() {
        return sheet;
    }
}
