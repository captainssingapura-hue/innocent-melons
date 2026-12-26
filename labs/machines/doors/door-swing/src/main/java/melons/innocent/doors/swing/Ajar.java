package melons.innocent.doors.swing;

import melons.innocent.core.mechanism.Swung;
import melons.innocent.core.scene.State;

/**
 * How a door is otherwise than shut and still.
 *
 * @param swung how far its leaf has swung, and how fast it is turning
 * @param open  whether it is wanted open
 */
public record Ajar(Swung swung, boolean open) implements State {

    /** Standing as wide open as {@code door} opens. */
    public Ajar(final SwingDoor<?> door) {
        this(new Swung(door.swing().widest(), 0), true);
    }
}
