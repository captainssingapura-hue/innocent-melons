package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

/**
 * A weld all round a crossmember where it meets a side of a rail: a quarter round filling the corner between the two,
 * in the crossmember's own frame.
 *
 * @param round  the crossmember's outline there
 * @param face   how far out the rail's side is, at each place ahead of the crossmember's middle
 * @param toward which way it lies along the crossmember from that side: out (1), or in toward the frame's middle (-1)
 * @param leg    how far it reaches along each
 * @param side   on the right (1) or the left (-1)
 */
public record Fillet(Ring round, DoubleUnaryOperator face, int toward, double leg, int side) {

    private static final int STEPS = 4;

    /** It. */
    public Mesh mesh() {
        final Skin skin = new Skin();
        final List<Ring.On> spots = round.spots();
        for (int k = 0; k < spots.size(); k++) {
            final Ring.On a = spots.get(k);
            final Ring.On b = spots.get((k + 1) % spots.size());
            if (Math.hypot(a.u() - b.u(), a.v() - b.v()) < 1e-9) {
                continue;
            }
            final List<Skin.Corner> p = bead(a);
            final List<Skin.Corner> q = bead(b);
            for (int j = 1; j <= STEPS; j++) {
                skin.round(p.get(j - 1), p.get(j), q.get(j), q.get(j - 1));
            }
            skin.round(in(a, p.getFirst()), in(b, q.getFirst()), in(b, corner(b)), in(a, corner(a)));
            skin.flat(new Vec3(-toward * side, 0, 0), corner(a).at(), corner(b).at(), q.getLast().at(),
                    p.getLast().at());
        }
        return skin.formed();
    }

    /** Its round at {@code on}, from the crossmember across to the rail. */
    private List<Skin.Corner> bead(final Ring.On on) {
        final List<Skin.Corner> all = new ArrayList<>();
        for (int j = 0; j <= STEPS; j++) {
            final double turn = Math.PI / 2 * j / STEPS;
            final double c = Math.cos(turn);
            final double s = Math.sin(turn);
            final double u = on.u() + on.outU() * leg * s;
            all.add(new Skin.Corner(new Vec3(side * (face.applyAsDouble(u) + toward * leg * c),
                    on.v() + on.outV() * leg * s, u), new Vec3(side * toward * c, on.outV() * s, on.outU() * s)));
        }
        return all;
    }

    /** The corner it fills. */
    private Skin.Corner corner(final Ring.On on) {
        return new Skin.Corner(new Vec3(side * face.applyAsDouble(on.u()), on.v(), on.u()),
                new Vec3(0, -on.outV(), -on.outU()));
    }

    /** {@code at}, facing the crossmember it lies on. */
    private Skin.Corner in(final Ring.On on, final Skin.Corner at) {
        return new Skin.Corner(at.at(), new Vec3(0, -on.outV(), -on.outU()));
    }
}
