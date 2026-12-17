package melons.innocent.building.bench;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Seen;

import java.util.Collections;

/**
 * Colour that a mesh has in its points. A mesh says of each point where on the surface it is, which is what a pattern
 * is laid out by; a plain paint has no pattern and no use for it, so there the same three numbers are its red, green and
 * blue. Things of any number of colours are so one mesh in one look.
 */
record InItsPoints() {

    /** The colour at whatever point is being drawn. */
    Colour colour() {
        return new Colour(new Seen().at().node());
    }

    /** {@code mesh}, {@code colour} all over: for a surface that takes its colour from the points. */
    Mesh mesh(final Mesh mesh, final Vec3 colour) {
        return new Mesh(mesh.points(), mesh.facings(), mesh.corners(), Collections.nCopies(mesh.points().size(),
                colour));
    }
}
