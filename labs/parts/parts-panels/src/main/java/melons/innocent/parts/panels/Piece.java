package melons.innocent.parts.panels;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * A piece of a panel's mock.
 *
 * @param of     what it is a piece of; nothing, of the plate
 * @param moves  how it goes with what that is wired to
 * @param colour its colour, as a page says one
 * @param facets its faces, those furthest from whoever is before it first
 * @param at     where its own middle is on the panel, in centimetres
 */
public record Piece(Optional<Fitting> of, Moves moves, String colour, List<Facet> facets, Vec3 at) {

    /** What a piece does. */
    public enum Moves {
        STAYS,
        /** Turned about its middle, the way a clock's hands go, the further the more there is. */
        TURNS,
        /** Thrown up where what it is wired to is on, and down where it is off. */
        THROWN,
        /** Slid down its slot, the further the more there is. */
        SLIDES,
        /** Alight where that is on. */
        LIGHTS
    }

    public Piece {
        facets = List.copyOf(facets);
    }

    /** All its faces as one, its middle at nothing. */
    public Mesh mesh() {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        facets.forEach(facet -> facet.formed(forming));
        return forming.formed();
    }

    /** One of its faces so. */
    public Mesh mesh(final Facet facet) {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        facet.formed(forming);
        return forming.formed();
    }
}
