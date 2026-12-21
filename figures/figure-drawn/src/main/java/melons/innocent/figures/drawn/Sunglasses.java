package melons.innocent.figures.drawn;

import com.example.fxsuite.life.body.Paint;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.vulkan.lineup.Avatar;
import com.example.fxsuite.life.body.vulkan.lineup.Paintwork;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Sunglasses for a Life robot, worn in place of its lit eye bar: two lenses and a thin bridge between them, flat to
 * the face. Each lens is a thin sheet a few millimetres proud of the head's own front, following its curve
 * ({@link HeadFront}), with a thin edge all round so it has some thickness seen from the side; the bridge lies a
 * little lower than the lenses so the two never fight where they meet. They are centred on the bar they replace, a
 * little higher than its middle: each lens 6.2 cm wide and 4.3 cm tall, its corners rounded as a superellipse
 * rounds them, the bridge 1.6 cm, the pair reaching a little further toward the temples than the bar did. All of it
 * worked out from the figure itself when it is made, in its body's frame as it is bound; nothing is stored. Glossy
 * and near black, they mirror faintly square on and strongly at a glancing angle, and do not glow.
 *
 * @param front    the head's front over where they lie
 * @param middle   where the middle of the pair is: across, up and ahead, the bar's middle
 */
public record Sunglasses(HeadFront front, Vec3 middle) {

    /** Each lens's width and height, the bridge's, and how far the lenses' middles are up from the bar's. */
    static final double WIDE = 6.2;
    static final double TALL = 4.3;
    static final double BRIDGE = 1.6;
    static final double RAISED = 0.3;
    /** How far out from the head's front the lenses lie, the bridge, and the foot of each one's edge. */
    static final double LENS = 0.38;
    static final double SPAN = 0.28;
    static final double FOOT = 0.16;
    /** How round their corners are: a superellipse's power, two being an ellipse. */
    private static final double ROUND = 4;
    private static final int RINGS = 6;
    private static final int ROUNDS = 64;
    /** How fine the head's front is looked at, and how far round the bar it is looked at. */
    private static final double FINE = 0.1;
    private static final double ROUNDABOUT = 6;
    /** Their colour: a near black. */
    private static final double RED = 0.043;
    private static final double GREEN = 0.051;
    private static final double BLUE = 0.063;

    /** Sunglasses for {@code avatar}, laid on its head about {@code middle}, where its eye bar is. */
    public Sunglasses(final Avatar avatar, final Vec3 middle) {
        this(new HeadFront(avatar.pieces().stream().filter(p -> p.part() == Part.HEAD && p.paint() != Paint.VISOR)
                .map(Avatar.Piece::mesh).toList(), new Vec3(-WIDE - BRIDGE, middle.y() - ROUNDABOUT, 0),
                new Vec3(WIDE + BRIDGE, middle.y() + ROUNDABOUT, 0), FINE), middle);
    }

    /** What is worn: the lenses and the bridge, moving with the head, glossy near black whatever the paintwork. */
    public Worn worn() {
        return new Worn(Part.HEAD, mesh(), work -> new Paintwork.Coat(new Materials.GlossPaint(),
                new Vec3(RED, GREEN, BLUE)));
    }

    /** The lenses and the bridge as one form. */
    public Mesh mesh() {
        final Laying laying = new Laying(front, new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        final double apart = (BRIDGE + WIDE) / 2;
        final double up = middle.y() + RAISED;
        laying.laid(-apart, up, WIDE / 2, TALL / 2, LENS);
        laying.laid(apart, up, WIDE / 2, TALL / 2, LENS);
        laying.laid(0, up + TALL / 2 - 0.9, BRIDGE / 2 + 0.15, 0.4, SPAN);
        return new Mesh(laying.points(), laying.facings(), laying.corners());
    }

    /**
     * Sheets laid on the head's front: points, the ways they face, and triangles, each wound to face out.
     *
     * @param front    the head's front
     * @param points   the points so far
     * @param facings  the ways they face
     * @param corners  the triangles so far
     */
    private record Laying(HeadFront front, List<Vec3> points, List<Vec3> facings, List<Integer> corners) {

        /** A rounded oblong {@code a} by {@code b} about {@code x}, {@code y}, laid {@code out} from the front. */
        void laid(final double x, final double y, final double a, final double b, final double out) {
            final int middle = point(front.out(x, y, out), front.facing(x, y));
            final int[][] ring = new int[RINGS + 1][ROUNDS];
            for (int k = 1; k <= RINGS; k++) {
                for (int r = 0; r < ROUNDS; r++) {
                    final Vec3 at = edge(a, b, 2 * Math.PI * r / ROUNDS).times((double) k / RINGS);
                    ring[k][r] = point(front.out(x + at.x(), y + at.y(), out), front.facing(x + at.x(), y + at.y()));
                }
            }
            for (int r = 0; r < ROUNDS; r++) {
                final int next = (r + 1) % ROUNDS;
                faced(middle, ring[1][r], ring[1][next], facings.get(middle));
                for (int k = 1; k < RINGS; k++) {
                    faced(ring[k][r], ring[k + 1][r], ring[k + 1][next], facings.get(ring[k][r]));
                    faced(ring[k][r], ring[k + 1][next], ring[k][next], facings.get(ring[k][r]));
                }
            }
            edged(x, y, ring[RINGS], out);
        }

        /** Where the edge of a rounded oblong {@code a} by {@code b} from its middle is, {@code turn} radians round. */
        Vec3 edge(final double a, final double b, final double turn) {
            final double c = Math.cos(turn);
            final double s = Math.sin(turn);
            return new Vec3(a * Math.signum(c) * Math.pow(Math.abs(c), 2 / ROUND),
                    b * Math.signum(s) * Math.pow(Math.abs(s), 2 / ROUND), 0);
        }

        /** The edge all round: from the rim of the sheet down to just over the front, facing out from its middle. */
        private void edged(final double x, final double y, final int[] rim, final double out) {
            final int[][] wall = new int[2][rim.length];
            for (int r = 0; r < rim.length; r++) {
                final Vec3 top = points.get(rim[r]);
                final Vec3 away = new Vec3(top.x() - x, top.y() - y, 0).unit();
                wall[0][r] = point(top, away);
                wall[1][r] = point(front.out(top.x(), top.y(), FOOT), away);
            }
            for (int r = 0; r < rim.length; r++) {
                final int next = (r + 1) % rim.length;
                final Vec3 away = facings.get(wall[0][r]);
                faced(wall[0][r], wall[1][r], wall[1][next], away);
                faced(wall[0][r], wall[1][next], wall[0][next], away);
            }
        }

        private int point(final Vec3 at, final Vec3 facing) {
            points.add(at);
            facings.add(facing);
            return points.size() - 1;
        }

        /** A triangle of {@code a}, {@code b}, {@code c}, wound to face as {@code out} says. */
        private void faced(final int a, final int b, final int c, final Vec3 out) {
            final Vec3 pa = points.get(a);
            final boolean right = points.get(b).minus(pa).cross(points.get(c).minus(pa)).dot(out) >= 0;
            corners.addAll(right ? List.of(a, b, c) : List.of(a, c, b));
        }
    }

}
