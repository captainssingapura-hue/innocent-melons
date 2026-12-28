package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.model.Channel;
import melons.innocent.frame.model.Places;
import melons.innocent.frame.model.Run;
import melons.innocent.frame.model.Section;
import melons.innocent.frame.truck.spec.BumperBar;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The crossmember across a truck's very front as it is made: an open channel lying across, its web ahead with slots
 * through it, the horns' ends between its flanges and bolted to them. Its own frame is down the frame's middle, halfway
 * up it, at its web's front. Its points: where each horn's end is, where a bonnet's hinges are bolted on, and
 * where a bumper's brackets and stays are.
 *
 * @param frame the frame it is of
 */
public record FrontBar(TruckFrame frame) {

    /** Its point on the right horn. */
    static final String HORN = "front horn, right";
    /** Its points for a bonnet's hinges, but for which side's. */
    public static final String BONNET = "bonnet hinge";
    /** Those for a bumper's brackets and for its stays, likewise. */
    public static final String BUMPER = "bumper bracket";
    public static final String STAY = "bumper stay";
    private static final int ROUND = 24;
    /** How far apart the places it is drawn between are, at most; and how far beside a horn's middle its bolts are. */
    private static final double APART = 12;
    private static final double BOLTS = 2.4;

    /** It. */
    public Part part() {
        final Vec3 right = horn();
        final List<Point> points = new ArrayList<>(List.of(new Point(HORN, right),
                new Point("front horn, left", new Vec3(-right.x(), right.y(), right.z()))));
        points.addAll(both(BONNET, frame.bumper().hinge()));
        points.addAll(both(BUMPER, frame.bumper().holds()));
        points.addAll(both(STAY, frame.bumper().stays()));
        return new Part(BumperBar.NAME, Group.FRAME, false, points, new Shapes(ROUND).joined(meshes()),
                new Made(Material.STEEL, false)).as(new FrameParts.BumperCrossmember());
    }

    /** On its web's front, {@code out} to either side. */
    private List<Point> both(final String name, final double out) {
        return List.of(new Point(name + ", right", new Vec3(out, 0, 0)), new Point(name + ", left",
                new Vec3(-out, 0, 0)));
    }

    /** It and its bolts' heads, each a closed form. */
    List<Mesh> meshes() {
        final BumperBar bar = frame.bumper();
        final double half = bar.size().high() / 2;
        final Section section = new Section(-bar.size().flange(), 0, -half, half);
        final Mesh channel = new Channel(new Run(along -> section, bar.out(), -bar.out()), new Places(-bar.out(),
                bar.out(), APART, bar.slots().stream().map(s -> new Places.Span(-s.along(), s.length())).toList())
                .all().reversed(), true, along -> bar.size().flange(), frame.thick()
                .of(new FrameParts.BumperCrossmember()), bar.size().bend(), bar.slots().stream()
                .map(s -> new Outlines(ROUND).slot(new Spot(-s.along(), s.up()), s.length(), s.high())).toList())
                .mesh();
        final List<Mesh> all = new ArrayList<>(List.of(new Across(channel, true).mesh()));
        for (final int side : List.of(1, -1)) {
            for (final int up : List.of(1, -1)) {
                for (final int beside : List.of(1, -1)) {
                    all.add(new BoltHead().on(new Vec3(side * (horn().x() + beside * BOLTS), up * half,
                            -bar.size().flange() / 2), new Vec3(0, up, 0)));
                }
            }
        }
        return all;
    }

    /** Where the right horn's end is. */
    private Vec3 horn() {
        final Vec3 tip = new FrontHorn(frame).tip();
        return new Vec3(tip.x(), tip.y(), tip.z() - frame.bumper().front());
    }
}
