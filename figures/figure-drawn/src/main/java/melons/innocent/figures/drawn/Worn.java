package melons.innocent.figures.drawn;

import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.vulkan.lineup.Paintwork;
import com.example.fxsuite.vulkan.form.Mesh;

import java.util.function.Function;

/**
 * Something worn on a figure, not of its own pieces: an emblem on its back, say. Its surface in the body's frame as
 * the figure is bound, moving with its part as the figure's own pieces do; drawn in whatever coat the figure's
 * paintwork, as it is at the moment, gives it, so it may be told to stand out from the shell it is on.
 *
 * @param part   what it moves with
 * @param mesh   its surface, in centimetres, up the way {@code y} grows
 * @param coated what it is drawn in, given the figure's paintwork
 */
public record Worn(Part part, Mesh mesh, Function<Paintwork, Paintwork.Coat> coated) {
}
