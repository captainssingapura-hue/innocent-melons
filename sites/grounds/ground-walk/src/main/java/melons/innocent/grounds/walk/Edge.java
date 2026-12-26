package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.onfoot.InScene;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The edge of a land, stiff or open: stiff, four walls nobody sees stand in the scene along the land's four sides,
 * from far under it to far over it, so whoever walks or flies is stopped there and slides along, by the same rule
 * that stops them at anything else; open, they are not there, and beyond the land there is nothing. The walls are
 * things of the scene and nothing else knows of them. A list in the walk's window says which, stiff unless
 * {@code -Dland.edge=open}; the walls are put into whatever scene the setting has at the time, or taken out of it.
 */
public final class Edge {

    /** How thick a wall is, and how far over and under the land it reaches, centimetres. */
    private static final double THICK = 2_000;
    private static final double REACH = 3_000_000;

    private final InScene setting;
    private final Map<String, Bounds> walls = new LinkedHashMap<>();
    private final Dial dial = new Dial("The land's edge", List.of("stiff", "open"),
            "open".equals(System.getProperty("land.edge", "stiff")) ? 1 : 0);

    /** The edge of {@code land}, for whoever goes about in {@code setting}. */
    public Edge(final Stacked land, final InScene setting) {
        this.setting = setting;
        final Bounds all = land.umbrella().bounds();
        final Spot least = all.least();
        final Spot most = all.most();
        final double low = least.up() - REACH;
        final double high = most.up() + REACH;
        final double west = least.across() - THICK;
        final double east = most.across() + THICK;
        walls.put("the land's west edge", new Bounds(new Spot(west, low, least.along() - THICK), new Spot(
                least.across(), high, most.along() + THICK)));
        walls.put("the land's east edge", new Bounds(new Spot(most.across(), low, least.along() - THICK), new Spot(
                east, high, most.along() + THICK)));
        walls.put("the land's south edge", new Bounds(new Spot(west, low, least.along() - THICK), new Spot(east,
                high, least.along())));
        walls.put("the land's north edge", new Bounds(new Spot(west, low, most.along()), new Spot(east, high,
                most.along() + THICK)));
    }

    /** The list that says whether the edge is stiff. */
    public Dial dial() {
        return dial;
    }

    /** Whether the edge is stiff now. */
    public boolean stiff() {
        return dial.step() == 0;
    }

    /** The names of its walls, as they are in a scene. */
    public List<String> names() {
        return List.copyOf(walls.keySet());
    }

    /**
     * Has the setting's scene as the list says: the walls in it where the edge is stiff and they are not there,
     * out of it where it is open and they are. To be called before each picture, after anything else that changes
     * the scene for another.
     */
    public void told() {
        final Scene scene = setting.scene();
        final boolean there = scene.things().containsKey(names().getFirst());
        if (there == stiff()) {
            return;
        }
        Changes changes = scene.changes();
        for (final Map.Entry<String, Bounds> wall : walls.entrySet()) {
            changes = stiff() ? changes.rooted(wall.getKey(), new Plain(wall.getValue()), new Frame(new Spot(0, 0,
                    0))) : changes.gone(wall.getKey());
        }
        setting.become(changes.scene());
    }
}
