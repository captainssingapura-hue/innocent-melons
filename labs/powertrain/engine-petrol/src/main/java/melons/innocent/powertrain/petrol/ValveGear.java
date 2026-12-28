package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.space.Mat4;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Part;

import java.util.List;

/**
 * What opens and shuts an engine's valves: camshafts over its heads ({@link Valvetrain}), or one in its block and
 * pushrods ({@link PushrodGear}). Its parts are kept, so it can say how far each has moved.
 */
interface ValveGear {
    /** How its parts are joined to {@code block} and its heads {@code heads}, in the order they are walked. */
    List<Connection> joined(Part block, List<Part> heads);

    /** How far {@code part} has moved, the crank turned {@code turned} degrees on from rest; or none, not its part. */
    Mat4 moved(Part part, double turned);
}
