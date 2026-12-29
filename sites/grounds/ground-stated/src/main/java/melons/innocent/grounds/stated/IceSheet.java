package melons.innocent.grounds.stated;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Still;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** The ice of one lake as an umbrella object that is walked on: a solid in as many pieces as the lake's top has. */
final class IceSheet implements Umbrella {

    /** How far down it is solid, in centimetres: more than it is thick, so that nobody falls through between steps. */
    private static final double DOWN = 60;

    private final Iced ice;
    private final Map<String, Floe> floes = new TreeMap<>();
    private final Made made;

    /** That of {@code ice}, which lies level. */
    IceSheet(final Iced ice) {
        this.ice = ice;
        final Map<String, Fitted> parts = new TreeMap<>();
        for (final Still.Wet wet : ice.water().pieces()) {
            final Floe floe = new Floe(wet.corners(), DOWN);
            final String name = "piece " + (floes.size() + 1);
            floes.put(name, floe);
            parts.put(name, new Fitted(new Frame(new Spot(0, 0, 0)), new Plain(floe.bounds(), floe)));
        }
        this.made = new Made(parts);
    }

    /** Whether {@code spot} is in the water under it. */
    boolean over(final Spot spot) {
        final Bounds box = made.bounds();
        return spot.up() < box.most().up() && spot.across() >= box.least().across() && spot.across() <= box.most()
                .across() && spot.along() >= box.least().along() && spot.along() <= box.most().along() && floes.values()
                .stream().anyMatch(floe -> floe.holds(spot));
    }

    @Override
    public Bounds bounds() {
        return made.bounds();
    }

    @Override
    public Optional<Leaf<?>> space() {
        return Optional.empty();
    }

    @Override
    public Optional<Form> form() {
        return Optional.empty();
    }

    @Override
    public Optional<Node> madeOf(final Spot spot) {
        return Optional.of(ice.top());
    }

    @Override
    public List<String> parts(final Bounds where) {
        return made.parts(where);
    }

    @Override
    public Fitted part(final String name) {
        return made.part(name);
    }
}
