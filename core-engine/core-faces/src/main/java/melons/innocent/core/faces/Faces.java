package melons.innocent.core.faces;

import com.example.fxsuite.taxonomy.Node;
import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;
import java.util.function.Predicate;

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

    /**
     * What of these faces gives light of its own, as oblongs in the thing's own frame: whatever is of a material
     * {@code glows} says glows. Asked of any thing's faces alike, so whatever is built that glows lights what is near
     * it with nothing more said of it.
     */
    public List<Shining> shining(final Predicate<Node> glows) {
        return new Shone(this, glows).shining();
    }
}
