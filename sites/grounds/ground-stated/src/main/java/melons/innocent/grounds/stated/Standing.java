package melons.innocent.grounds.stated;

import com.example.fxsuite.vulkan.onfoot.InScene;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.walk.HousesInScene;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * What of a stated land stands in the scene that is walked in, besides its ground: its trees, its stand-in houses and
 * the ice on its lakes, each as it is to be seen and changed only when that is another.
 */
final class Standing {

    /** What a lake's ice is called in a scene, before which lake it is. */
    private static final String ICE = "the ice of lake ";

    private final InScene setting;
    private final Function<Stated, Map<String, Umbrella>> trees;
    /** What its trees in the scene are called: its terrain's, and each groundwork's. */
    private Set<String> rooted;
    /** What was stated when the trees in the scene were put there; nothing, where none are. */
    private Optional<Stated> planted = Optional.empty();
    /** The stand-in houses that are in the scene. */
    private List<Housed> housed = List.of();
    /** The lakes that bore when it was last told, the ice of each by its name, and which of it is in the scene. */
    private List<Iced> frozen = List.of();
    private Map<String, IceSheet> sheets = Map.of();
    private final Map<String, IceSheet> laid = new HashMap<>();

    /**
     * That of a land walked in {@code setting}, {@code trees} being its trees as anything is stated, and {@code rooted}
     * what those are called that are there already.
     */
    Standing(final InScene setting, final Set<String> rooted, final Function<Stated, Map<String, Umbrella>> trees) {
        this.setting = setting;
        this.trees = trees;
        this.rooted = rooted;
        planting(Map.of());
    }

    private void planting(final Map<String, Umbrella> all) {
        rooted.stream().filter(name -> !all.containsKey(name)).forEach(name -> put(name, Optional.empty()));
        all.forEach((name, some) -> put(name, Optional.of(some)));
        rooted = Set.copyOf(all.keySet());
    }

    /** Its trees as they were when {@code as} was stated; none, where nothing is. */
    void planted(final Optional<Stated> as) {
        if (!planted.equals(as)) {
            planted = as;
            planting(as.map(trees).orElse(Map.of()));
        }
    }

    /** {@code all} its houses. */
    void housed(final List<Housed> all) {
        if (!housed.equals(all)) {
            housed = all;
            put(HousesInScene.NAME, all.isEmpty() ? Optional.empty() : Optional.of(new HousesInScene(all)));
        }
    }

    /**
     * The ice of {@code all} the lakes that bear; but none over whoever is in the water, at {@code walker}, until that
     * one is out of it.
     */
    void iced(final List<Iced> all, final Optional<Spot> walker) {
        if (!frozen.equals(all)) {
            frozen = all;
            final Map<String, IceSheet> now = new HashMap<>();
            for (final Iced one : all) {
                now.put(ICE + (now.size() + 1), new IceSheet(one));
            }
            sheets = now;
            List.copyOf(laid.keySet()).forEach(name -> {
                laid.remove(name);
                put(name, Optional.empty());
            });
        }
        sheets.forEach((name, sheet) -> {
            if (!laid.containsKey(name) && walker.filter(sheet::over).isEmpty()) {
                laid.put(name, sheet);
                put(name, Optional.of(sheet));
            }
        });
    }

    /** {@code thing} in the scene by that name, in place of what was. */
    private void put(final String name, final Optional<? extends Umbrella> thing) {
        Changes changes = setting.scene().changes();
        if (setting.scene().things().containsKey(name)) {
            changes = changes.gone(name);
        }
        setting.become((thing.isPresent() ? changes.rooted(name, thing.get(), new Frame(new Spot(0, 0, 0))) : changes)
                .scene());
    }
}
