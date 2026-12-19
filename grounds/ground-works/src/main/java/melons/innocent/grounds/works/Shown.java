package melons.innocent.grounds.works;

import melons.innocent.core.scene.Scene;

import java.util.List;

/**
 * The ways a sited building's groundwork may be had, chosen while it is walked: as piers, as its solid block, or not
 * shown, which leaves it out of the picture and out of the scene alike. Each is made once.
 */
public record Shown(List<String> names, List<Sited> sited, List<Scene> scenes, List<Boolean> works) {

    public Shown(final Sited piers) {
        this(piers, piers.filled(new Filled.Solid()), piers.filled(new Filled.Earth(20, 150)));
    }

    private Shown(final Sited piers, final Sited block, final Sited earth) {
        this(List.of("piers to the solid layer", "a solid block", "not shown", "earth in a stone wall, piers within"),
                List.of(piers, block, piers, earth), List.of(piers.scene(), block.scene(), piers.scene(false),
                        earth.scene()), List.of(true, true, false, true));
    }

    /** Which is begun with: {@code -Dworks.shown=} piers, block or none. */
    public int first() {
        final String asked = System.getProperty("works.shown", "piers");
        return asked.startsWith("b") ? 1 : asked.startsWith("n") ? 2 : asked.startsWith("e") ? 3 : 0;
    }
}
