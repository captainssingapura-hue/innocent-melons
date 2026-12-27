package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * What an engine drives round wheels: its timing chains, turning its cams from its crank ({@link TimingDrive}); and a
 * twin's output pulley, which whatever it drives is driven from ({@link OutputPulley}). A chain runs round its wheels
 * rather than moving whole, so it is drawn as its links, each where it has run to as far as the crank has turned.
 */
public final class Drives {

    private final TimingDrive timing;
    private final Optional<Part> output;

    /** Its parts, made to {@code figures}. */
    Drives(final EngineFigures figures) {
        this.timing = new TimingDrive(figures);
        this.output = figures.twin() ? Optional.of(new OutputPulley(figures).part()) : Optional.empty();
    }

    /** How its parts are joined to {@code block} and {@code crank}, in the order they are walked. */
    List<Connection> joined(final Part block, final Part crank) {
        final List<Connection> joined = new ArrayList<>(timing.joined(block, crank));
        output.ifPresent(pulley -> joined.add(new Connection(pulley.name() + " in its bearing", block,
                "countershaft, right", pulley, "countershaft", Joining.HINGE)));
        return joined;
    }

    /** Whether {@code part} runs round its wheels: a timing chain. */
    public boolean wrapped(final Part part) {
        return timing.chain(part);
    }

    /** Where {@code part}'s links are, the crank turned {@code turned} degrees on from rest; none if it has none. */
    public List<Mat4> links(final Part part, final double turned) {
        return timing.chain(part) ? timing.links(part, turned) : List.of();
    }

    /** One of {@code part}'s links, in its own frame. */
    public Mesh link(final Part part) {
        return timing.link(part);
    }

    /** How many parts it has. */
    int count() {
        return timing.count() + (output.isPresent() ? 1 : 0);
    }
}
