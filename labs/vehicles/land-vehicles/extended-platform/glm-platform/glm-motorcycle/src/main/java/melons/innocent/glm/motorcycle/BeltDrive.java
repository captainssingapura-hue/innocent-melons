package melons.innocent.glm.motorcycle;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.existences.Transmission;
import melons.innocent.powertrain.petrol.EngineFigures;
import melons.innocent.powertrain.petrol.OutputPulley;

import java.util.ArrayList;
import java.util.List;

/**
 * What drives the back wheel from the twin's gearbox, on the bike's right ({@link BeltParts}): the belt seated on the
 * engine's output pulley and on the rear pulley, which turns on the back axle. Made once, its parts kept, so it can
 * say how far each has turned, the engine's pulley too, and where the belt's teeth have run to when the bike has
 * rolled so far.
 */
public final class BeltDrive {

    private static final Vec3 ALONG = new Vec3(0, 0, 1);

    private final BeltFigures figures;
    private final BeltParts made;
    private final Platform engine;
    private final Part output;
    private final Part belt;
    private final Part rear;

    /** Its parts, made for the twin {@code figures} make, put together as {@code engine}. */
    public BeltDrive(final EngineFigures figures, final Platform engine) {
        this.figures = new BeltFigures(figures);
        this.made = new BeltParts(figures);
        this.engine = engine;
        this.output = engine.connections().stream().map(Connection::carried)
                .filter(p -> p.is(new Transmission.OutputPulley())).findFirst().orElseThrow();
        this.belt = made.belt();
        this.rear = made.rear();
    }

    /** The engine with the belt and the rear pulley on it. */
    public Platform platform() {
        final List<Connection> joined = new ArrayList<>(engine.connections());
        joined.add(new Connection(belt.name() + " on the output pulley", output, "belt", belt, "front",
                Joining.SEATED));
        joined.add(new Connection(rear.name() + " in the belt", belt, "rear", rear, "axle", Joining.SEATED));
        return new Platform(engine.name(), engine.root(), joined);
    }

    /** The pulley on the back axle. */
    Part rear() {
        return rear;
    }

    /** Whether {@code part} is its belt, which runs round its pulleys rather than moving whole. */
    public boolean belt(final Part part) {
        return part == belt;
    }

    /** Whether {@code part} is one that turns as the bike rolls: the belt, or either pulley. */
    public boolean has(final Part part) {
        return part == output || part == belt || part == rear;
    }

    /** Where its belt's teeth are, the bike having rolled {@code rolled}. */
    public List<Mat4> teeth(final double rolled) {
        return made.places(rolled);
    }

    /** One of its belt's teeth, in its own frame. */
    public Mesh tooth() {
        return made.tooth();
    }

    /**
     * How far {@code part} has turned, the bike having rolled {@code rolled} forward: the rear pulley with the back
     * wheel, the output pulley as many times as fast as its teeth are fewer, the same way; none if not a pulley.
     */
    public Mat4 moved(final Part part, final double rolled) {
        final double wheel = Math.toDegrees(figures.wheel(rolled));
        if (part == rear) {
            return about(figures.axle(), wheel);
        }
        if (part == output) {
            return about(figures.countershaft(), wheel * BeltFigures.REAR / OutputPulley.TEETH);
        }
        return new Mat4();
    }

    /** Turned {@code degrees} forward about the axis through {@code middle}, along the crank. */
    private Mat4 about(final Spot middle, final double degrees) {
        final Vec3 c = new Vec3(middle.u(), middle.v(), 0);
        return new Mat4(c).times(new Turned(ALONG, -degrees).matrix()).times(new Mat4(c.times(-1)));
    }
}
