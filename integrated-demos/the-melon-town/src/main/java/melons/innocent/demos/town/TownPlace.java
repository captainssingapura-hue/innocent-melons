package melons.innocent.demos.town;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.demos.village.BuiltDrawn;

/**
 * Melon town as a map to look round: its roads drawn as the village draws a building, each street and each
 * part of the elevated road a thing of its own, and its housing drawn as copies of its few designs, which may be
 * drawn down-sampled.
 * No engine is attached: nothing is in anybody's way.
 */
public final class TownPlace implements Place {

    /**
     * How small a solid of a building is left out, in centimetres, unless {@code -Dtown.finest=} says: none. Leaving
     * out what is small takes a block of flats' walls between its windows before its floors, so it is drawn as a
     * stack of plates; whole, the town holds the screen's rate.
     */
    private static final double FINEST = 0;

    private final Town town;
    private BuiltDrawn roads;
    private HousingDrawn housing;

    /** Melon town, a kilometre across. */
    public TownPlace(final Card card, final Laid laid) {
        this(card, laid, new Town());
    }

    /** The town said. */
    public TownPlace(final Card card, final Laid laid, final Town town) {
        this.town = town;
        try {
            this.roads = new BuiltDrawn(card, laid, town.roadsBuilt());
            this.housing = new HousingDrawn(card, laid, town.designs(), town.housing(),
                    Double.parseDouble(System.getProperty("town.finest", String.valueOf(FINEST))));
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    @Override
    public Obstacles inTheWay() {
        return Obstacles.NONE;
    }

    @Override
    public String said() {
        return "Melon town: " + Math.round(town.cell() / 100) + " m across, " + town.housing().size()
                + " blocks of flats in " + town.designs().size() + " designs, " + town.roads().streets().size()
                + " stretches of street, and an elevated road across its middle; the housing drawn with "
                + housing.triangles() / 1_000 + " thousand triangles";
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        roads.drawn(pass, camera);
        housing.drawn(pass, camera);
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        roads.seenThrough(pass, camera);
        housing.seenThrough(pass, camera);
    }

    @Override
    public void close() {
        if (housing != null) {
            housing.close();
            housing = null;
        }
        if (roads != null) {
            roads.close();
            roads = null;
        }
    }
}
