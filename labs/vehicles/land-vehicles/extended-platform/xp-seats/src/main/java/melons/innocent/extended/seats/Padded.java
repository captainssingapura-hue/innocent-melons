package melons.innocent.extended.seats;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A long pad of foam: skin over ribs from one end of it to the other, each drawn with as many points, round the same
 * way as the ribs go on; closed at either end from the middle of the last.
 *
 * @param ribs the ribs
 */
record Padded(List<List<Vec3>> ribs) {

    Mesh mesh() {
        final Forming forming = new Forming(ribs.get(ribs.size() / 2).getFirst());
        final List<int[]> made = new ArrayList<>();
        for (int r = 0; r < ribs.size(); r++) {
            final int[] at = new int[ribs.get(r).size()];
            for (int k = 0; k < at.length; k++) {
                at[k] = forming.point(ribs.get(r).get(k), facing(r, k));
            }
            made.add(at);
        }
        for (int r = 0; r + 1 < made.size(); r++) {
            final int[] a = made.get(r);
            final int[] b = made.get(r + 1);
            for (int k = 0; k < a.length; k++) {
                final int next = (k + 1) % a.length;
                forming.faced(a[k], b[k], b[next]);
                forming.faced(a[k], b[next], a[next]);
            }
        }
        end(forming, ribs.getFirst(), ribs.getFirst().getFirst().minus(ribs.get(1).getFirst()));
        end(forming, ribs.getLast(), ribs.getLast().getFirst().minus(ribs.get(ribs.size() - 2).getFirst()));
        return forming.formed();
    }

    /** Which way the skin faces at a rib's point: square to the rib and to the way to the next ones. */
    private Vec3 facing(final int r, final int k) {
        final List<Vec3> rib = ribs.get(r);
        final Vec3 round = rib.get((k + 1) % rib.size()).minus(rib.get(Math.floorMod(k - 1, rib.size())));
        final Vec3 on = ribs.get(Math.min(r + 1, ribs.size() - 1)).get(k).minus(ribs.get(Math.max(r - 1, 0)).get(k));
        final Vec3 square = round.cross(on).unit();
        return square.dot(rib.get(k).minus(middle(rib))) < 0 ? square.times(-1) : square;
    }

    private void end(final Forming forming, final List<Vec3> rib, final Vec3 out) {
        final Vec3 facing = new Vec3(Math.signum(out.x()), 0, 0);
        final int middle = forming.point(middle(rib), facing);
        final List<Integer> at = rib.stream().map(p -> forming.point(p, facing)).toList();
        for (int k = 0; k < at.size(); k++) {
            forming.faced(middle, at.get(k), at.get((k + 1) % at.size()));
        }
    }

    private Vec3 middle(final List<Vec3> rib) {
        Vec3 sum = new Vec3(0, 0, 0);
        for (final Vec3 p : rib) {
            sum = sum.plus(p);
        }
        return sum.times(1.0 / rib.size());
    }
}
