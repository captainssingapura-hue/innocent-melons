package melons.innocent.extended.exhaust;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.engine.BandJoint;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.extended.rear.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Weighing;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;
import melons.innocent.vehiclelab.forms.Vessel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The one box beside a truck's frame that a diesel's burnt gas is cleaned in, and quieted: its casing, a cover over
 * each end, its own pipes in and out, and an ear on each end that it hangs by. What cleans it, a filter for the soot
 * and what turns the rest to nitrogen and water, is inside and not drawn.
 *
 * @param name   what it is called
 * @param middle where its middle is, its length along the vehicle
 * @param size   how big it is
 * @param pipe   its pipe in: how far round outside, its wall, and what it is joined by
 * @param tail   its pipe out, likewise
 */
public record GasCleaner(String name, Vec3 middle, CleanerSize size, Joined pipe, Joined tail) {

    /** Its points: where its gas comes in and goes out, and its ears' faces. */
    public static final String IN = "in";
    public static final String OUT = "out";
    public static final String FRONT = "front ear";
    public static final String REAR = "rear ear";
    private static final int ROUND = 64;
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final Vec3 RIGHT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    /** How far its ends are drawn in, over how much of its length; how thick its ears are, let in a little. */
    private static final double DRAWN = 3;
    private static final double OVER = 2.5;
    private static final double EAR = 1;
    private static final double LET_IN = 0.1;
    /** What is pressed out of its side to stiffen it: how many along and up, and how big each is. */
    private static final int ALONG = 5;
    private static final int ROWS = 3;
    private static final Spot PRESSED = new Spot(5, 2.4);

    /**
     * A pipe of its own.
     *
     * @param out   how far round it is outside
     * @param wall  how thick its wall is
     * @param bent  how round it bends
     * @param joint what it is joined by
     */
    public record Joined(double out, double wall, double bent, BandJoint joint) {
    }

    /** Where the pipe to it ends, and which way its gas goes in there. */
    public Flange inlet() {
        return new Flange(at(size.in().getFirst()), size.in().get(1).minus(size.in().getFirst()).unit());
    }

    /** Where the pipe from it begins, and which way its gas goes out there. */
    public Flange outlet() {
        final Vec3 last = size.out().getLast();
        return new Flange(at(last), last.minus(size.out().get(size.out().size() - 2)).unit());
    }

    /** It. */
    public Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(FRONT, ear(1));
        named.put(REAR, ear(-1));
        named.put(IN, inlet().at());
        named.put(OUT, outlet().at());
        return new Making(new Made(Material.STEEL, true)).part(name, Group.EXHAUST, false, named,
                new Shapes(ROUND).joined(meshes())).as(new ServiceParts.GasCleaner());
    }

    /** How much room there is in it, in cubic centimetres. */
    public double room() {
        return new Weighing().volume(casing().inside());
    }

    /** All of it, each a closed form. */
    List<Mesh> meshes() {
        final List<Mesh> all = new ArrayList<>(List.of(casing().mesh(), eared(1), eared(-1)));
        all.addAll(own("in", size.in(), pipe, true));
        all.addAll(own("out", size.out(), tail, false));
        final Shapes shapes = new Shapes(ROUND);
        final double plain = size.half() - size.cover().u();
        for (int k = 0; k < ALONG; k++) {
            for (int row = 0; row < ROWS; row++) {
                all.add(shapes.box(middle.plus(new Vec3(size.wide() / 2 - size.cover().v(), (row - (ROWS - 1) / 2.0)
                        * size.high() / 6, plain * 0.8 * (2.0 * k / (ALONG - 1) - 1))), 1, PRESSED.v(), PRESSED.u()));
            }
        }
        return all;
    }

    /** One of its own pipes, and the rim on its outer end. */
    private List<Mesh> own(final String called, final List<Vec3> corners, final Joined is, final boolean inward) {
        final List<Vec3> placed = corners.stream().map(this::at).toList();
        final List<Vec3> run = inward ? placed : placed.reversed();
        return new ExhaustPipe(called, run, is.out(), is.wall(), is.bent(), is.joint(), true).meshes();
    }

    private Vessel casing() {
        final double half = size.half();
        final double plain = half - size.cover().u();
        final Section cover = new Section(size.wide(), size.high(), size.square());
        final Section body = smaller(size.cover().v());
        return new Vessel(new Course(List.of(along(half), along(half - OVER), along(plain + 0.5), along(plain),
                along(-plain), along(-plain - 0.5), along(OVER - half), along(-half)), 1),
                List.of(smaller(DRAWN), cover, cover, body, body, cover, cover, smaller(DRAWN)), size.wall(), ROUND);
    }

    private Section smaller(final double by) {
        return new Section(size.wide() - 2 * by, size.high() - 2 * by, size.square());
    }

    private Mesh eared(final int end) {
        final double wide = size.ears().u() / 2;
        final double high = size.ears().v() / 2;
        final double thick = EAR + LET_IN;
        return new Plate(List.of(new Spot(-wide, -high), new Spot(wide, -high), new Spot(wide, high / 2),
                new Spot(wide - high / 2, high), new Spot(high / 2 - wide, high), new Spot(-wide, high / 2)), List.of(),
                ear(end).minus(AHEAD.times(end * thick / 2)), RIGHT, UP, thick).mesh();
    }

    /** The middle of an ear's outer face: the front one's, or the rear one's. */
    private Vec3 ear(final int end) {
        return along(end * (size.half() + EAR)).plus(UP.times(size.eared()));
    }

    private Vec3 along(final double ahead) {
        return middle.plus(AHEAD.times(ahead));
    }

    private Vec3 at(final Vec3 off) {
        return middle.plus(off);
    }
}
