package melons.innocent.doors.swing;

import com.example.fxsuite.existence.Things;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.interaction.Action;
import melons.innocent.core.mechanism.Swung;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.State;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.core.working.Operated;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * A swing door as an umbrella object: its jambs and its head, where it has them, and its leaf, each a box, in the
 * door's own frame, the middle of its doorway's floor where nothing is. As designed it is shut. In a state ({@link
 * Ajar}) its leaf has swung so far, and it opens, shuts and goes on swinging by its own hinge. Its bounds take in all
 * that the leaf goes through, shut to as wide as it opens, so that it is looked for wherever its leaf may be.
 *
 * @param door   the door
 * @param ajar   how it stands
 * @param bounds the box round it however it stands
 * @param parts  its parts that do not move, by their names
 * @param leaf   its leaf, where it is when shut
 */
public record DoorInScene(SwingDoor<?> door, Ajar ajar, Bounds bounds, SortedMap<String, Umbrella> parts,
                          Umbrella leaf) implements Operated {

    /** What its leaf is called. */
    private static final String LEAF = "leaf";
    /** How much more the box round it holds than the leaf was found to go through, in centimetres. */
    private static final double MORE = 0.05;

    /** {@code door} as it is designed: shut. */
    public DoorInScene(final SwingDoor<?> door) {
        this(door, new Ajar(new Swung(), false), new Swept(door).bounds(), new Swept(door).still(),
                new Plain(new Swept(door).leaf()));
    }

    /** What there is of a door before it is one of these, and the box its leaf goes through. */
    private record Swept(SwingDoor<?> door) {

        Bounds box(final double across, final double up, final double through, final double wide, final double high,
                   final double deep) {
            final Spot half = new Spot(wide / 2, high / 2, deep / 2);
            final Spot middle = new Spot(across, up, through);
            return new Bounds(middle.minus(half), middle.plus(half));
        }

        Bounds leaf() {
            final Vec3 middle = door.hanging().at(door.size().wide() / 2, door.size().high() / 2, 0);
            return box(middle.x(), middle.y(), middle.z(), door.size().wide(), door.size().high(),
                    door.size().thick());
        }

        SortedMap<String, Umbrella> still() {
            final SortedMap<String, Umbrella> still = new TreeMap<>();
            if (door.design().framed()) {
                final Framing framing = new Framing(door.hanging());
                for (final int side : new int[] {-1, 1}) {
                    still.put(side < 0 ? "left jamb" : "right jamb", new Plain(box(side * framing.aside(),
                            framing.head() / 2, framing.back(), framing.jamb(), framing.head(), framing.deep())));
                }
                still.put("head", new Plain(box(0, framing.head() + framing.jamb() / 2, framing.back(),
                        2 * framing.aside() + framing.jamb(), framing.jamb(), framing.deep())));
            }
            return still;
        }

        Bounds bounds() {
            Bounds all = still().values().stream().map(Umbrella::bounds).reduce(leaf(), Bounds::and);
            for (double degrees = 0; degrees < door.swing().widest(); degrees++) {
                all = all.and(new Turning(door.hanging(), degrees).frame().outward(leaf()));
            }
            all = all.and(new Turning(door.hanging(), door.swing().widest()).frame().outward(leaf()));
            final Spot more = new Spot(MORE, MORE, MORE);
            return new Bounds(all.least().minus(more), all.most().plus(more));
        }
    }

    @Override
    public Node kind() {
        return new Things.Door();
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
    public Umbrella as(final State state) {
        return state instanceof Ajar other ? new DoorInScene(door, other, bounds, parts, leaf) : this;
    }

    @Override
    public List<String> parts(final Bounds where) {
        if (!bounds.overlaps(where)) {
            return List.of();
        }
        final List<String> names = new ArrayList<>(parts.keySet());
        names.add(LEAF);
        return names.stream().sorted().toList();
    }

    @Override
    public Fitted part(final String name) {
        if (name.equals(LEAF)) {
            return new Fitted(new Turning(door.hanging(), ajar.swung().degrees()).frame(), leaf);
        }
        return new Fitted(new Frame(), Optional.ofNullable(parts.get(name)).orElseThrow(
                () -> new NoSuchElementException("a door has no part called " + name)));
    }

    /** {@code next}, unless that is as it was designed: shut, still, and wanted so. */
    private Optional<State> otherwise(final Ajar next) {
        return next.equals(new Ajar(new Swung(), false)) ? Optional.empty() : Optional.of(next);
    }

    @Override
    public Optional<State> worked(final Action action) {
        return otherwise(action == Action.OPEN ? new Ajar(ajar.swung(), !ajar.open()) : ajar);
    }

    @Override
    public Optional<State> ticked(final double seconds) {
        return otherwise(new Ajar(door.hinged().stepped(ajar.swung(), ajar.open(), false, seconds), ajar.open()));
    }

    @Override
    public Optional<State> held(final double seconds) {
        return otherwise(new Ajar(door.hinged().stepped(ajar.swung(), ajar.open(), true, seconds), ajar.open()));
    }
}
