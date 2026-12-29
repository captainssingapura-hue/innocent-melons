package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Springs of leaves, one along either side over a beam: each lowest at the beam, its ends up at what it carries.
 *
 * @param across how far to either side they are
 * @param at     how far ahead the beam is
 * @param low    how high it is
 * @param high   how high what they carry is
 * @param half   how far each reaches either way
 */
record Leaves(double across, double at, double low, double high, double half) {

    void drawn(final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> leaves = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (final int way : new int[] {-1, 1}) {
                for (int leaf = 0; leaf < 3; leaf++) {
                    final double share = 1 - 0.3 * leaf;
                    final double down = low + 6 - 2 * leaf;
                    leaves.add(forms.bar(new Vec3(side * across, down, at), new Vec3(side * across, down + (high - low
                            - 6) * share, at + way * half * share), 6, 1.6));
                }
            }
        }
        to.put(Shape.Sort.SPRING, "springs of leaves", leaves);
    }
}
