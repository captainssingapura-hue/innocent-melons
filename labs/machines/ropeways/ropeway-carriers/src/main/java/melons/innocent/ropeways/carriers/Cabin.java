package melons.innocent.ropeways.carriers;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.core.Point;
import melons.innocent.ropeways.existences.RopewayParts;
import melons.innocent.ropeways.existences.Ropeways;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.List;

/**
 * A cabin, built part by part as a car's platform is: its grip on the rope, the arm down, the pivot, and hung from
 * that its shell, roof, posts and the walls below its windows; under the shell its floor frame; in it a bench across
 * each end; its windows; and on its right, toward a station's platform, two doors that slide apart, with a rack for
 * skis outside each. Drawn with its doors shut. Its frame is {@link Hung}'s.
 *
 * @param spec its sizes
 */
public record Cabin(CabinSpec spec) implements Carrier {

    private static final int ROUND = 10;
    /** How thick its walls, roof and floor are, how high the walls under its windows, and how broad its doorway. */
    private static final double WALL = 4;
    private static final double SILL = 95;
    private static final double DOORWAY = 120;
    /** How high over its floor its benches' tops are. */
    private static final double SEATED = 44;

    /** The usual cabin. */
    public Cabin() {
        this(new CabinSpec());
    }

    @Override
    public Leaf<?> kind() {
        return new Ropeways.Cabin();
    }

    private Hung hung() {
        return new Hung(spec.drop(), 46);
    }

    /** How high its roof's top is, and its floor's. */
    private double roof() {
        return -spec.drop() - 4;
    }

    private double ground() {
        return roof() - spec.high();
    }

    @Override
    public Vec3 floor() {
        return new Vec3(0, ground(), 0);
    }

    /** Its floor, its roof, its two benches, and its walls on three sides: its right, where its doors are, is left open. */
    @Override
    public List<Vec3[]> solids() {
        final double x = spec.across() / 2;
        final double z = spec.along() / 2;
        return List.of(new Vec3[] {new Vec3(-x, ground() - 10, -z), new Vec3(x, ground(), z)},
                new Vec3[] {new Vec3(-x, roof() - WALL * 2, -z), new Vec3(x, roof(), z)},
                new Vec3[] {new Vec3(-x, ground(), -z), new Vec3(-x + WALL, roof(), z)},
                new Vec3[] {new Vec3(-x, ground(), z - WALL), new Vec3(x, roof(), z)},
                new Vec3[] {new Vec3(-x, ground(), -z), new Vec3(x, roof(), -z + WALL)},
                // and its two benches, which nobody walks through
                new Vec3[] {new Vec3(-x + 15, ground(), z - 43), new Vec3(x - 15, ground() + SEATED, z - 5)},
                new Vec3[] {new Vec3(-x + 15, ground(), -z + 5), new Vec3(x - 15, ground() + SEATED, -z + 43)});
    }

    /**
     * Its places to sit: side by side on the bench across each end, facing the other bench, so half its riders face
     * the way it goes and half look back down the line.
     */
    @Override
    public List<Seat> seats() {
        final int abreast = Math.max(1, spec.places() / 2);
        final double room = spec.across() - 2 * WALL - 10;
        final List<Seat> all = new ArrayList<>();
        for (final int end : new int[] {1, -1}) {
            for (int place = 0; place < abreast; place++) {
                final double across = -room / 2 + room * (place + 0.5) / abreast;
                all.add(new Seat((end > 0 ? "the fore bench, place " : "the aft bench, place ") + (place + 1),
                        new Vec3(across, ground() + SEATED, end * (spec.along() / 2 - 28)), end > 0 ? 180 : 0));
            }
        }
        return all;
    }

    /** Its doorway closed, from its floor to its roof along its whole right side. */
    @Override
    public List<Vec3[]> doors() {
        final double x = spec.across() / 2;
        final double z = spec.along() / 2;
        return List.<Vec3[]>of(new Vec3[] {new Vec3(x - WALL, ground(), -z), new Vec3(x, roof(), z)});
    }

    /** How far a door leaf slides to open. */
    public double slides() {
        return DOORWAY / 2;
    }

    /** The shell: its roof, a post at each corner and beside the doorway, and the walls below the windows. */
    Part shell() {
        final Shapes shapes = new Shapes(ROUND);
        final double x = spec.across() / 2;
        final double z = spec.along() / 2;
        final double sill = ground() + SILL / 2;
        final List<Mesh> made = new ArrayList<>(List.of(shapes.box(new Vec3(0, roof() - WALL, 0), spec.across(),
                WALL * 2, spec.along()), shapes.box(new Vec3(-x + WALL / 2, sill, 0), WALL, SILL, spec.along()),
                shapes.box(new Vec3(0, sill, z - WALL / 2), spec.across(), SILL, WALL), shapes.box(new Vec3(0, sill,
                        -z + WALL / 2), spec.across(), SILL, WALL)));
        for (final double end : new double[] {-1, 1}) {
            final double side = (spec.along() - DOORWAY) / 2;
            made.add(shapes.box(new Vec3(x - WALL / 2, sill, end * (z - side / 2)), WALL, SILL, side));
            for (final double[] post : new double[][] {{-x + WALL, end * (z - WALL)}, {x - WALL, end * (z - WALL)},
                    {x - WALL, end * (DOORWAY / 2 + WALL)}}) {
                made.add(shapes.box(new Vec3(post[0], ground() + spec.high() / 2, post[1]), WALL * 2, spec.high(),
                        WALL * 2));
            }
        }
        return new Part("shell", Group.BODYWORK, false, List.of(new Point("pivot", new Vec3(0, roof(), 0)),
                new Point("floor", new Vec3(0, ground(), 0)), new Point("panes", new Vec3(0, ground() + SILL, 0)),
                new Point("door, fore", new Vec3(x, ground(), DOORWAY / 4)), new Point("door, aft", new Vec3(x,
                        ground(), -DOORWAY / 4)), new Point("rack, fore", new Vec3(x, sill, z - 20)), new Point(
                                "rack, aft", new Vec3(x, sill, -z + 20))), shapes.joined(made), new Made(
                                        Material.ALUMINIUM, false)).as(new RopewayParts.Shell());
    }

    /** The frame under the floor, and the floor on it. */
    Part frame() {
        return new Part("floor frame", Group.FRAME, false, List.of(new Point("shell", new Vec3(0, ground(), 0)),
                new Point("bench, fore", new Vec3(0, ground(), spec.along() / 2 - 24)), new Point("bench, aft",
                        new Vec3(0, ground(), -spec.along() / 2 + 24))), new Shapes(ROUND).box(new Vec3(0, ground()
                                - 5, 0), spec.across(), 10, spec.along()), new Made(Material.STEEL, false)).as(
                                        new RopewayParts.FloorFrame());
    }

    /** A bench across one end, {@code end} 1 the fore one. */
    Part bench(final double end) {
        final double z = end * (spec.along() / 2 - 24);
        return new Part("bench, " + (end > 0 ? "fore" : "aft"), Group.TRIM, false, List.of(new Point("frame",
                new Vec3(0, ground(), z))), new Shapes(ROUND).box(new Vec3(0, ground() + 22, z), spec.across() - 30,
                        44, 38), new Made(Material.PLASTIC, false)).as(new RopewayParts.Bench());
    }

    /** The windows all round, over the walls and over the doors, as one part. */
    Part panes() {
        final Shapes shapes = new Shapes(ROUND);
        final double x = spec.across() / 2 - 1;
        final double z = spec.along() / 2 - 1;
        final double tall = spec.high() - SILL - WALL * 2;
        final double at = ground() + SILL + tall / 2;
        return new Part("panes", Group.GLASS, false, List.of(new Point("shell", new Vec3(0, ground() + SILL, 0))),
                shapes.joined(List.of(shapes.box(new Vec3(-x, at, 0), 1.2, tall, spec.along() - WALL * 4),
                        shapes.box(new Vec3(x, at, 0), 1.2, tall, spec.along() - WALL * 4), shapes.box(new Vec3(0, at,
                                z), spec.across() - WALL * 4, tall, 1.2), shapes.box(new Vec3(0, at, -z),
                                        spec.across() - WALL * 4, tall, 1.2))), new Made(Material.GLASS, true)).as(
                                                new RopewayParts.Pane());
    }

    /** A door leaf, shut: the half of the doorway toward {@code end}, 1 the fore one; it slides that way to open. */
    Part door(final double end) {
        final double x = spec.across() / 2;
        return new Part("door, " + (end > 0 ? "fore" : "aft"), Group.BODYWORK, false, List.of(new Point("shell",
                new Vec3(x, ground(), end * DOORWAY / 4))), new Shapes(ROUND).box(new Vec3(x - 1, ground() + SILL / 2,
                        end * DOORWAY / 4), 3, SILL, DOORWAY / 2 - 1), new Made(Material.ALUMINIUM, false)).as(
                                new RopewayParts.Door());
    }

    /** A rack for skis outside the wall beside a door, toward {@code end}. */
    Part rack(final double end) {
        final double x = spec.across() / 2;
        final double z = end * (spec.along() / 2 - 20);
        return new Part("ski rack, " + (end > 0 ? "fore" : "aft"), Group.TRIM, false, List.of(new Point("shell",
                new Vec3(x, ground() + SILL / 2, z))), new Shapes(ROUND).box(new Vec3(x + 5, ground() + SILL / 2, z),
                        10, 60, 26), new Made(Material.PLASTIC, false)).as(new RopewayParts.SkiRack());
    }

    @Override
    public Platform platform() {
        final Hung hung = hung();
        final Part grip = hung.grip();
        final Part arm = hung.arm();
        final Part pin = hung.pin();
        final Part shell = shell();
        final Part frame = frame();
        final List<Connection> joined = new ArrayList<>(hung.joined(grip, arm, pin));
        joined.add(new Connection("shell on the pivot", pin, "carrier", shell, "pivot", Joining.BUSHED));
        joined.add(new Connection("floor frame under the shell", shell, "floor", frame, "shell", Joining.BOLTED));
        joined.add(new Connection("panes in the shell", shell, "panes", panes(), "shell", Joining.SEATED));
        for (final double end : new double[] {1, -1}) {
            final String which = end > 0 ? "fore" : "aft";
            joined.add(new Connection(which + " bench on the frame", frame, "bench, " + which, bench(end), "frame",
                    Joining.BOLTED));
            joined.add(new Connection(which + " door in the shell", shell, "door, " + which, door(end), "shell",
                    Joining.SLIDING));
            joined.add(new Connection(which + " rack on the shell", shell, "rack, " + which, rack(end), "shell",
                    Joining.BOLTED));
        }
        return new Platform("a cabin for " + spec.places(), grip, joined);
    }
}
