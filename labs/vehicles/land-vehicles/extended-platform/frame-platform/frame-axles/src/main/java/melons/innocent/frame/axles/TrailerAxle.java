package melons.innocent.frame.axles;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.frame.spec.SlideHanger;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Profiled;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One of a trailer's axles, driven by nothing: a round tube right across, the seats its springs are clamped on welded
 * on it, with ears for its radius rods; the springs; what clamps them, two bolts bent round under the tube and up
 * through a plate; and the rods that push and pull it along.
 *
 * @param points where all of it is
 * @param which  which axle it is, the first nought
 */
record TrailerAxle(TrailerPoints points, int which) {

    static final String TUBE = "tube";
    static final String SPRING = "leaf spring";
    static final String CLAMPS = "spring U-bolts";
    static final String ROD = "radius rod";
    static final String SEAT = "seat";
    static final String EAR = "rod";
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final int ROUND = 32;
    /** Its tube: how thick, and how far out it reaches, where what the hubs turn on begins. */
    private static final double WALL = 1.5;
    private static final double REACH = 66;
    /** A seat: its top plate, how long each way; its cheeks, how far each way of its middle they begin, how thick. */
    private static final double TOP = 1.5;
    private static final double LONG = 7.9;
    private static final double IN = 2.5;
    private static final double CHEEK = 1;
    private static final double BOLT = 1.3;
    /** The clamps' wire, how much room it has round the tube, the plate it goes through, and its nuts. */
    private static final double WIRE = 0.95;
    private static final double ROOM = 0.03;
    private static final double PLATE = 2;
    private static final double NUT = 1.6;
    /** A rod's eyes and its tube. */
    private static final double EYE = 3;
    private static final double EYE_LONG = 4.8;
    private static final double ROD_ROUND = 2.2;
    private static final double ROD_WALL = 0.7;

    /** What the name of each of its parts begins with. */
    String called() {
        return which == 0 ? "first trailer axle " : "second trailer axle ";
    }

    /** What is at its ends. */
    TrailerEnds ends() {
        return new TrailerEnds(points, which, called());
    }

    /** Its tube with its seats, and what its hubs turn on at its ends. */
    Part tube() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        both(named, SEAT, points.seat(which));
        both(named, EAR, points.rodFoot(which));
        final List<Mesh> made = new ArrayList<>(List.of(new Sleeve(points.axle(which), ACROSS, 2 * REACH,
                TrailerPoints.TUBE, TrailerPoints.TUBE - WALL, 48).mesh()));
        for (final int side : List.of(1, -1)) {
            made.addAll(seat(side));
        }
        made.addAll(ends().onTube(REACH, TrailerPoints.TUBE, TrailerPoints.TUBE - WALL));
        ends().tubed().forEach((name, at) -> both(named, name, at));
        return part(TUBE, Group.LINKS, false, named, new Shapes(ROUND).joined(made), new AxleParts.AxleBeam());
    }

    /** One of its seats: the plate the spring is on, two cheeks from that to the tube, and the bolt in their ears. */
    private List<Mesh> seat(final int side) {
        final Vec3 middle = points.axle(which).plus(ACROSS.times(side * points.frame().out()));
        final double top = TrailerPoints.TUBE + TrailerPoints.SEAT;
        final List<Spot> cheek = new ArrayList<>(List.of(new Spot(LONG - 0.4, top - TOP), new Spot(0.4 - LONG,
                top - TOP), new Spot(0.4 - LONG, 9)));
        for (int k = 0; k <= 10; k++) {
            final double turn = Math.toRadians(140 - 10 * k);
            cheek.add(new Spot((TrailerPoints.TUBE + 0.01) * Math.cos(turn), (TrailerPoints.TUBE + 0.01)
                    * Math.sin(turn)));
        }
        final double z = TrailerPoints.ROD_AHEAD;
        final double y = TrailerPoints.ROD_UP;
        cheek.addAll(List.of(new Spot(z - 2, y - 2.7), new Spot(z + 1, y - 2.7), new Spot(z + 2.8, y - 0.8),
                new Spot(z + 2.4, y + 2), new Spot(LONG - 0.4, 12)));
        final Vec3 ear = middle.plus(UP.times(y)).plus(AHEAD.times(z));
        final Shapes shapes = new Shapes(ROUND);
        final List<Mesh> made = new ArrayList<>(List.of(shapes.box(middle.plus(UP.times(top - TOP / 2)),
                points.spring().wide(), TOP, 2 * LONG), shapes.drum(ear.minus(ACROSS.times(IN)),
                ear.plus(ACROSS.times(IN)), BOLT)));
        for (final int at : List.of(1, -1)) {
            made.add(new Plate(cheek, List.of(), middle.plus(ACROSS.times(at * (IN + CHEEK / 2))), AHEAD, UP, CHEEK)
                    .mesh());
            made.add(new Shapes(6).drum(ear.plus(ACROSS.times(at * (IN + CHEEK))), ear.plus(ACROSS.times(at
                    * (IN + CHEEK + 0.9))), 1.7 * BOLT));
        }
        return made;
    }

    /** Its spring, its points where the shoes it slides under have their middles. */
    Part spring() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(SEAT, points.seat(which));
        named.put(TrailerLever.AHEAD, points.shoeAhead(which));
        named.put(TrailerLever.BEHIND, points.shoeBehind(which));
        return part(SPRING, Group.SPRINGS, true, named, points.spring().mesh(points.lying(which)),
                new AxleParts.LeafSpring());
    }

    Part clamps() {
        final Vec3 seat = points.seat(which);
        final double on = points.spring().high();
        final double leg = points.spring().wide() / 2 + WIRE + 0.1;
        final double bend = TrailerPoints.TUBE + WIRE + ROOM;
        final List<List<Spot>> holes = new ArrayList<>();
        final List<Mesh> made = new ArrayList<>();
        final Shapes shapes = new Shapes(ROUND);
        final Vec3 top = seat.plus(UP.times(on + PLATE));
        for (final int side : List.of(1, -1)) {
            made.add(bent(points.axle(which).plus(ACROSS.times(points.frame().out() + side * leg)), bend, top.y()));
            for (final int along : List.of(1, -1)) {
                holes.add(new Outlines(ROUND).circle(new Spot(side * leg, along * bend), WIRE + ROOM));
                final Vec3 foot = top.plus(ACROSS.times(side * leg)).plus(AHEAD.times(along * bend));
                made.add(new Shapes(6).drum(foot, foot.plus(UP.times(NUT)), 1.7));
                made.add(shapes.drum(foot.plus(UP.times(NUT)), foot.plus(UP.times(NUT + 0.8)), WIRE));
            }
        }
        final double wide = leg + 2;
        final double far = bend + 2;
        made.add(new Plate(List.of(new Spot(-wide, -far), new Spot(wide, -far), new Spot(wide, far),
                new Spot(-wide, far)), holes, top.minus(UP.times(PLATE / 2)), ACROSS, AHEAD, PLATE).mesh());
        return part(CLAMPS, Group.SPRINGS, true, Collections.singletonMap(SEAT, seat), shapes.joined(made),
                new AxleParts.SpringClamps());
    }

    /** One bolt: down behind the tube whose middle is {@code at}, round under it {@code bend} off, and up ahead. */
    private Mesh bent(final Vec3 at, final double bend, final double top) {
        final List<Vec3> line = new ArrayList<>(List.of(new Vec3(at.x(), top, at.z() - bend)));
        for (int k = 0; k <= ROUND; k++) {
            final double turn = Math.PI * (1 + (double) k / ROUND);
            line.add(at.plus(new Vec3(0, bend * Math.sin(turn), bend * Math.cos(turn))));
        }
        line.add(new Vec3(at.x(), top, at.z() + bend));
        final List<Spot> wire = new Outlines(16).circle(new Spot(0, 0), WIRE);
        return new Profiled(new Course(line, 1), line.stream().map(p -> wire).toList(), ACROSS).mesh();
    }

    /** The rod from its hanger back to its seat's ears, a bushed eye at each end. */
    Part rod() {
        final Vec3 held = points.held(which, SlideHanger.ROD);
        final Vec3 foot = points.rodFoot(which);
        final Vec3 way = foot.minus(held).unit();
        final double length = foot.minus(held).length() - 2 * (EYE - 0.3);
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(TrailerLever.AHEAD, held);
        named.put(TrailerLever.BEHIND, foot);
        return part(ROD, Group.LINKS, true, named, new Shapes(ROUND).joined(List.of(new Sleeve(held.plus(foot)
                .times(0.5), way, length, ROD_ROUND, ROD_ROUND - ROD_WALL, ROUND).mesh(), eye(held), eye(foot))),
                new AxleParts.RadiusArm());
    }

    private Mesh eye(final Vec3 at) {
        return new Sleeve(at, ACROSS, EYE_LONG, EYE, BOLT + ROOM, ROUND).mesh();
    }

    private Part part(final String name, final Group group, final boolean paired, final Map<String, Vec3> named,
                      final Mesh form, final Leaf<?> kind) {
        return new Making(new Made(Material.STEEL, false)).part(called() + name, group, paired, named, form).as(kind);
    }

    private void both(final Map<String, Vec3> named, final String name, final Vec3 right) {
        named.put(name + ", right", right);
        named.put(name + ", left", new Vec3(-right.x(), right.y(), right.z()));
    }
}
