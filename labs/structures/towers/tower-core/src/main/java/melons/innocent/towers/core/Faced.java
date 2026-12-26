package melons.innocent.towers.core;

import melons.innocent.core.faces.Panel;
import melons.innocent.core.faces.Sheet;

import java.util.List;

/** A part of a tower in the scene that says how its faces are laid out as it is now, in the tower's frame. */
public interface Faced {

    List<Panel> faces();

    /** Those of its faces that are neither flat nor square to the tower: none, of most. */
    default List<Sheet> sheets() {
        return List.of();
    }
}
