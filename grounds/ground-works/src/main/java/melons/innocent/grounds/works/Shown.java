package melons.innocent.grounds.works;

import melons.innocent.core.scene.Scene;

import java.util.List;

/**
 * The ways a sited building's groundwork may be had, chosen while it is walked: as piers, as its solid block, or not
 * shown, which leaves it out of the picture and out of the scene alike. Each is made once.
 */
public record Shown(List<String> names, List<Sited> sited, List<Scene> scenes, List<Boolean> works) {

    public Shown(final Sited piers) {
        this(piers, piers.filled(new Filled.Solid()));
    }

    private Shown(final Sited piers, final Sited block) {
        this(List.of("piers to the solid layer", "a solid block", "not shown"), List.of(piers, block, piers),
                List.of(piers.scene(), block.scene(), piers.scene(false)), List.of(true, true, false));
    }

    /** Which is begun with: {@code -Dworks.shown=} piers, block or none. */
    public int first() {
        final String asked = System.getProperty("works.shown", "piers");
        return asked.startsWith("b") ? 1 : asked.startsWith("n") ? 2 : 0;
    }
}
