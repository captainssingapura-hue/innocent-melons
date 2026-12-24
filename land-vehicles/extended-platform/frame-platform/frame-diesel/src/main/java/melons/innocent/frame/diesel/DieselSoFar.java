package melons.innocent.frame.diesel;

import com.example.fxsuite.vulkan.space.Mat4;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Platform;

import java.util.ArrayList;
import java.util.List;

/**
 * As much of a truck's diesel as is made, put together: its bottom end, and its head on that, all of it moving as one
 * as its crank turns.
 *
 * @param bottom its block and what turns and slides in it
 * @param top    its head and what works its valves
 */
public record DieselSoFar(BottomEnd bottom, TopEnd top) {

    /** It, made to {@code figures} and {@code head}. */
    public DieselSoFar(final DieselFigures figures, final TopFigures head) {
        this(new BottomEnd(figures), new TopEnd(figures, head));
    }

    /** It, its block the root. */
    public Platform platform() {
        final Platform under = bottom.platform();
        final Platform over = top.platform();
        final List<Connection> all = new ArrayList<>(under.connections());
        all.add(new Connection(over.root().name() + " on " + under.root().name(), under.root(), "top", over.root(),
                "foot", Joining.SEATED));
        all.addAll(over.connections());
        return new Platform("the diesel, so far", under.root(), all);
    }

    /** How far {@code part} has gone from where it was made, the crank turned {@code turned} degrees on from rest. */
    public Mat4 moved(final Part part, final double turned) {
        return bottom.moves(part) ? bottom.moved(part, turned) : top.moved(part, turned);
    }

    /** Whether {@code part} moves when the crank turns. */
    public boolean moves(final Part part) {
        return bottom.moves(part) || top.moves(part);
    }
}
