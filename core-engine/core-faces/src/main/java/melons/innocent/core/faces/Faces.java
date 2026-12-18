package melons.innocent.core.faces;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * How a thing's faces are laid out and what each piece is of, in its own frame: what a mesh of it is made from. Flat
 * pieces square to the thing, and sheets for whatever of it is neither flat nor square. It says
 * nothing of any mesh, card or picture, and two things laid out alike have equal ones.
 */
public record Faces(List<Panel> panels, List<Sheet> sheets) implements Scalar {

    public Faces {
        panels = List.copyOf(panels);
        sheets = List.copyOf(sheets);
    }

    /** Flat pieces alone. */
    public Faces(final List<Panel> panels) {
        this(panels, List.of());
    }
}
