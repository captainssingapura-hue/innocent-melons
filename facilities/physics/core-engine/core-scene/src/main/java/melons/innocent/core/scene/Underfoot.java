package melons.innocent.core.scene;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.Comparator;
import java.util.Optional;

/**
 * What of a scene is under someone's feet or a wheel, and what that is made of there. It is asked once it is wanted,
 * and only the one solid that is stood on is asked what it is made of.
 */
public record Underfoot(Scene scene) {

    /** How far over the feet a top may be and be stood on, and how far under them it is looked for, in centimetres. */
    private static final double OVER = 30;
    private static final double UNDER = 60;
    /** How far round the feet a solid is looked for. */
    private static final double ROUND = 1;

    /**
     * What is stood on.
     *
     * @param path the solid
     * @param spot where on it, in the world
     * @param of   what it is made of there; nothing, where it does not say
     */
    public record On(Path path, Spot spot, Optional<Node> of) {
    }

    /** What is under {@code feet}, a spot of the world; nothing, where they are over nothing near. */
    public Optional<On> at(final Spot feet) {
        final Bounds round = new Bounds(feet.minus(new Spot(ROUND, UNDER, ROUND)), feet.plus(new Spot(ROUND, OVER,
                ROUND)));
        return scene.solids(new Place(round), 0).stream().flatMap(path -> top(path, feet).stream()).max(Comparator
                .comparingDouble(on -> on.spot().up())).map(on -> new On(on.path(), on.spot(), scene.madeOf(on.path(),
                        on.spot())));
    }

    /** The top of one solid there, not yet asked what it is made of. */
    private Optional<On> top(final Path path, final Spot feet) {
        return scene.standing(path).top(feet.across(), feet.along(), feet.up() + OVER, OVER + UNDER).map(top -> new On(
                path, new Spot(feet.across(), top.high(), feet.along()), Optional.empty()));
    }
}
