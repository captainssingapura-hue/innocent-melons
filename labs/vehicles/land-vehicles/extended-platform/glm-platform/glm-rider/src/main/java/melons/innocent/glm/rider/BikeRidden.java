package melons.innocent.glm.rider;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.motorcycle.BikeFigures;
import melons.innocent.glm.motorcycle.Motorcycle;
import melons.innocent.glm.motorcycle.Riding;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Platform;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * The GLM motorcycle as it is ridden: put together and stood on its wheels on the ground, its engine's frame lifted
 * as far as its crank stands off the ground; its front end, all that turns in its steering head, turned about the
 * steering axis as far as its bars are; leaned over about the line its tyres' crowns roll on. And where its rider
 * meets it ({@link Riding}), each point where its part now stands: the seat, the grips turning with the bars, the
 * pegs. Its frame the GLM bench's: ahead along the world's first way, up its second, its middle across at
 * {@link #centre}.
 */
public final class BikeRidden {

    /** What the point at a grip's inner end is called, where it meets the bar. */
    private static final String BAR = "bar";

    private final Motorcycle motorcycle = new Motorcycle();
    private final BikeFigures figures = motorcycle.figures();
    private final Platform platform = motorcycle.platform();
    private final Assembled built;
    private final Vec3 lift;
    private final Set<Part> front;

    /** The motorcycle, put together and stood on the ground. */
    public BikeRidden() {
        this.lift = new Vec3(0, -figures.ground(), 0);
        final Assembled made = new Assembly(platform).assembled();
        final Map<PartAt, Vec3> placed = new LinkedHashMap<>();
        made.placed().forEach((part, at) -> placed.put(part, at.plus(lift)));
        this.built = new Assembled(placed, made.gaps(), made.unreached());
        this.front = front();
    }

    /** It, put together, standing on the ground. */
    public Assembled built() {
        return built;
    }

    /** The names of every part its bars turn: its front end, all that turns in its steering head and all it carries. */
    public Set<String> turning() {
        final Set<String> names = new HashSet<>();
        front.forEach(part -> names.add(part.name()));
        return Set.copyOf(names);
    }

    /** Where its middle is across. */
    public double centre() {
        return figures.centre();
    }

    /** How far its bars turn each way, at most. */
    public double lock() {
        return BikeFigures.LOCK;
    }

    /** What turns its front end {@code degrees} about its steering axis, to its left as it is more. */
    public Mat4 steered(final double degrees) {
        return new Mat4(lift).times(figures.steered(degrees)).times(new Mat4(lift.times(-1)));
    }

    /**
     * What leans it {@code degrees} over, to its right as it is more: about the line along it its tyres' crowns roll
     * on, as high over the ground as its back tyre's tread is round across, so its tyres stay on the ground.
     */
    public Mat4 leaned(final double degrees) {
        return new Turned(new Vec3(1, 0, 0), degrees).matrix(new Vec3(0, BikeFigures.REAR.wide() / 2,
                figures.centre()));
    }

    /** How each of its parts is moved, its bars turned {@code degrees}: its front end's turned, the rest not. */
    public Function<PartAt, Mat4> each(final double degrees) {
        final Mat4 turned = steered(degrees);
        final Mat4 still = new Mat4();
        return part -> front.contains(part.part()) ? turned : still;
    }

    /**
     * Where its rider meets it, its bars turned {@code degrees}, before it is leaned: the seat, and the grip and the
     * peg on the rider's right and on the rider's left, each told by which side of its middle it stands; and each
     * grip's inner end, so the way along it is known.
     */
    public Places places(final double degrees) {
        final Mat4 turned = steered(degrees);
        final Vec3 a = moved(turned, point("grip, left", Riding.HOLDS));
        final Vec3 b = moved(turned, point("grip, right", Riding.HOLDS));
        final Vec3 aBar = moved(turned, point("grip, left", BAR));
        final Vec3 bBar = moved(turned, point("grip, right", BAR));
        final Vec3 c = point("footpeg, left", Riding.RESTS);
        final Vec3 d = point("footpeg, right", Riding.RESTS);
        final boolean aRight = right(a, b);
        final Vec3 rightPeg = right(c, d) ? c : d;
        return new Places(point("seat", Riding.SITS), aRight ? a : b, aRight ? b : a, rightPeg, rightPeg == c ? d : c,
                aRight ? aBar : bBar, aRight ? bBar : aBar);
    }

    /**
     * Whether {@code a} is the one of {@code a} and {@code b} on the rider's right: the rider facing along the bike,
     * ahead, its right is the side the world's third way falls away to, as the card sees it.
     */
    private boolean right(final Vec3 a, final Vec3 b) {
        return a.z() < b.z();
    }

    /** Where {@code m} puts the point {@code p}. */
    public Vec3 moved(final Mat4 m, final Vec3 p) {
        return new Vec3(m.at(0, 0) * p.x() + m.at(0, 1) * p.y() + m.at(0, 2) * p.z() + m.at(0, 3),
                m.at(1, 0) * p.x() + m.at(1, 1) * p.y() + m.at(1, 2) * p.z() + m.at(1, 3),
                m.at(2, 0) * p.x() + m.at(2, 1) * p.y() + m.at(2, 2) * p.z() + m.at(2, 3));
    }

    /** Where the point called {@code called} of the part called {@code name} stands, as it is put together. */
    private Vec3 point(final String name, final String called) {
        final PartAt part = built.placed().keySet().stream().filter(p -> p.part().name().equals(name)).findFirst()
                .orElseThrow(() -> new IllegalStateException("the motorcycle has no " + name));
        return built.at(part).plus(part.point(called).at());
    }

    /** Its front end: every part that turns in its steering head, and all that is carried on them. */
    private Set<Part> front() {
        final Set<Part> turning = new HashSet<>();
        for (final Connection c : platform.connections()) {
            if (c.carrier().name().equals("steering head") && c.joining() == Joining.HINGE) {
                turning.add(c.carried());
            }
        }
        boolean more = true;
        while (more) {
            more = false;
            for (final Connection c : platform.connections()) {
                if (turning.contains(c.carrier()) && turning.add(c.carried())) {
                    more = true;
                }
            }
        }
        return turning;
    }
}
