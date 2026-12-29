package melons.innocent.demos.roads.ride;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.vulkan.bench.Dial;
import java.util.List;
import java.util.Locale;
import melons.innocent.physics.existences.Conditions;

/**
 * What state all the ground of a place is in, as the weather has left it: one of the states of the table of touches,
 * set in the place's console while it is driven over. What the ground is made of is told apart from it, and
 * stays as it is. To begin with it is dry, or as {@code -Dride.ground=} says: {@code wet}, {@code icy}.
 */
final class GroundIs {

    private static final String DRY = "dry";

    private final List<Node> states = List.of(new Conditions.Dry(), new Conditions.Wet(), new Conditions.Icy());
    private final Dial dial;

    GroundIs() {
        this(System.getProperty("ride.ground", DRY));
    }

    /** As {@code first} calls it to begin with. */
    GroundIs(final String first) {
        final List<String> names = states.stream().map(Node::name).toList();
        final int step = names.indexOf(first.trim().toLowerCase(Locale.ROOT));
        if (step < 0) {
            throw new IllegalArgumentException("the ground is one of " + names + ", not " + first);
        }
        this.dial = new Dial("The ground is", names, step);
    }

    /** What it is set by. */
    Dial dial() {
        return dial;
    }

    /** It now, as the table of touches knows it. From any thread. */
    Node now() {
        return states.get(dial.step());
    }
}
