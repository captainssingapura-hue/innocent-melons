package melons.innocent.extended.seats;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.SeatParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.parts.core.Pieced;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A car's rear bench as pieces: a cushion of foam, hollowed a little where two sit, on wire hooked to the pan; and a
 * back like it, on wire hooked over the wall behind.
 *
 * @param name  what it is called, as every piece's name begins
 * @param lines its figures
 */
public record BenchMade(String name, BenchLines lines) {

    /** What the places are called that its cushion's wire and its back's are hooked on at. */
    public static final String PAN = "pan";
    public static final String WALL = "wall";
    private static final int ROUND = 16;
    /** How far round the wire is, how far in from the foam's sides. */
    private static final double WIRE = 0.3;
    private static final double IN = 5;
    /** How deep it is hollowed, how far off the middle those places are, and how wide each way. */
    private static final double HOLLOW = 1.8;
    private static final double PLACE = 33;
    private static final double REACH = 29;
    /** How far off the tunnel's sides the cushion goes down beside it, its next rib at the latest. */
    private static final double CLEAR = 4;
    /** How round its corners are; how far apart its ribs. */
    private static final double SOFT = 1.8;
    private static final int RIBS = 36;

    /** Its pieces. */
    public List<Piece> pieces() {
        return List.of(piece(" frame", new SeatParts.BenchFrame(), Material.STEEL, wire(under())),
                piece(" cushion", new SeatParts.SeatCushion(), Material.FOAM, cushion()),
                piece(" back frame", new SeatParts.BenchFrame(), Material.STEEL, wire(behind())),
                piece(" back cushion", new SeatParts.BackCushion(), Material.FOAM, back()));
    }

    /** How they are joined. */
    public List<Joint> joints() {
        final Vec3 under = under().getFirst();
        final double up = lines.back().high() / 2;
        return List.of(new Joint(name + " frame", name + " cushion", new Vec3(0, lines.room().pan()
                        + BenchLines.OVER, under.z()), Joining.SEATED),
                new Joint(name + " back frame", name + " back cushion", lines.leant(up, 0), Joining.SEATED));
    }

    /** Where its wire is hooked on: to the pan, and to the wall's top. */
    public List<Pieced.Held> held() {
        return List.of(new Pieced.Held(name + " frame", PAN, new Vec3(0, lines.room().pan(), under().getFirst().z())),
                new Pieced.Held(name + " back frame", WALL, new Vec3(0, lines.room().top(), lines.room().wall())));
    }

    /** The wire's corners under the cushion, and behind the back. */
    private List<Vec3> under() {
        final double half = lines.wide() / 2 - IN;
        final double up = lines.room().pan() + BenchLines.OVER - WIRE - 0.05;
        final double back = lines.cushion().getFirst().u() + 3;
        final double front = lines.room().heel() - 1.5;
        return List.of(new Vec3(-half, up, back), new Vec3(half, up, back), new Vec3(half, up, front),
                new Vec3(-half, up, front));
    }

    private List<Vec3> behind() {
        final Vec3 half = new Vec3(lines.back().wide() / 2 - IN, 0, 0);
        final Vec3 low = lines.leant(4, -WIRE - 0.05);
        final Vec3 high = lines.leant(lines.back().high() - 4, -WIRE - 0.05);
        return List.of(low.minus(half), low.plus(half), high.plus(half), high.minus(half));
    }

    /** Wire round by these four corners, and three between. */
    private Mesh wire(final List<Vec3> corners) {
        final Shapes shapes = new Shapes(ROUND);
        final List<Mesh> all = new ArrayList<>();
        for (int k = 0; k < corners.size(); k++) {
            all.add(shapes.drum(corners.get(k), corners.get((k + 1) % corners.size()), WIRE));
        }
        for (final double share : List.of(0.25, 0.5, 0.75)) {
            all.add(shapes.drum(between(corners.get(0), corners.get(1), share), between(corners.get(3), corners.get(2),
                    share), WIRE));
        }
        return new Blocks().joined(all);
    }

    private Vec3 between(final Vec3 from, final Vec3 to, final double share) {
        return from.plus(to.minus(from).times(share));
    }

    private Mesh cushion() {
        final List<Spot> drawn = new Outlines(ROUND).rounded(lines.cushion(), SOFT);
        final double low = lines.room().pan() + BenchLines.OVER;
        final double high = lines.hip().y() - 2;
        final List<List<Vec3>> ribs = new ArrayList<>();
        for (final double off : ribs(lines.wide() / 2)) {
            ribs.add(ended(drawn, lines.wide() / 2 - Math.abs(off)).stream().map(s -> {
                final double share = Math.clamp((s.v() - low) / (high - low), 0, 1);
                return new Vec3(off, Math.max(s.v() - hollow(off) * share, floor(off, s.u())), s.u());
            }).toList());
        }
        return new Padded(ribs).mesh();
    }

    /** How high what is under the cushion is there: the tunnel, near the middle and ahead of the pan, or just on it. */
    private double floor(final double off, final double along) {
        final BenchRoom room = lines.room();
        return Math.abs(off) < room.half() + CLEAR && along > room.heel() - SOFT ? room.over() + BenchLines.OVER : 0;
    }

    private Mesh back() {
        final double high = lines.back().high();
        final double thick = lines.back().thick();
        final List<Spot> drawn = new Outlines(ROUND).rounded(List.of(new Spot(1.5, 0), new Spot(1.5, 0.8 * thick),
                new Spot(12, 1.1 * thick), new Spot(high - 14, thick), new Spot(high, 0.7 * thick),
                new Spot(high, 0)), SOFT);
        final List<List<Vec3>> ribs = new ArrayList<>();
        for (final double off : ribs(lines.back().wide() / 2)) {
            ribs.add(ended(drawn, lines.back().wide() / 2 - Math.abs(off)).stream().map(s -> lines.leant(s.u(),
                    s.v() - hollow(off) * Math.clamp(s.v() / thick, 0, 1)).plus(new Vec3(off, 0, 0))).toList());
        }
        return new Padded(ribs).mesh();
    }

    /** How far off the middle the ribs are, closer together at either end. */
    private List<Double> ribs(final double half) {
        final List<Double> all = new ArrayList<>(List.of(-half, -half + 0.3, -half + 0.9, -half + 1.8));
        final double from = half - 3;
        for (int k = 0; k <= RIBS; k++) {
            all.add(-from + 2 * from * k / RIBS);
        }
        all.addAll(List.of(half - 1.8, half - 0.9, half - 0.3, half));
        return all;
    }

    /** {@code drawn} smaller about its middle, the more so the nearer {@code left} from the pad's end is to nought. */
    private List<Spot> ended(final List<Spot> drawn, final double left) {
        final double in = Math.max(0, 1 - left / 3);
        final double size = 1 - 0.16 * (1 - Math.sqrt(1 - in * in));
        final double u = drawn.stream().mapToDouble(Spot::u).average().orElseThrow();
        final double v = drawn.stream().mapToDouble(Spot::v).average().orElseThrow();
        return drawn.stream().map(s -> new Spot(u + size * (s.u() - u), v + size * (s.v() - v))).toList();
    }

    /** How far hollowed it is so far off the middle. */
    private double hollow(final double off) {
        final double from = Math.min(1, Math.abs(Math.abs(off) - PLACE) / REACH);
        final double in = Math.cos(from * Math.PI / 2);
        return HOLLOW * in * in;
    }

    private Piece piece(final String what, final Leaf<?> kind, final Material of, final Mesh form) {
        return new Piece(name + what, Group.SEATS, kind, false, of, form);
    }
}
