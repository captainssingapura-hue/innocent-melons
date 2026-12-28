package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.model.Skin;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleFunction;

/**
 * A weld along a lap: a quarter round filling the corner one sheet's edge makes with the sheet it lies on, in the rail's
 * own frame.
 *
 * @param corner where that corner is at each place along
 * @param across how far it reaches over the sheet it lies on, and which way: less than nought to the left
 * @param up     how high it is up the edge at each place along; less than nought if it hangs below
 * @param cuts   the places along it is drawn between, from the front back
 */
record Bead(DoubleFunction<Vec3> corner, double across, DoubleFunction<Double> up, List<Double> cuts) {

    private static final int ROUND = 6;

    /** It. */
    Mesh mesh() {
        final Skin skin = new Skin();
        for (int k = 1; k < cuts.size(); k++) {
            final List<Skin.Corner> a = at(cuts.get(k - 1));
            final List<Skin.Corner> b = at(cuts.get(k));
            for (int j = 1; j <= ROUND; j++) {
                skin.round(a.get(j - 1), a.get(j), b.get(j), b.get(j - 1));
            }
            final Vec3 p = corner.apply(cuts.get(k - 1));
            final Vec3 q = corner.apply(cuts.get(k));
            skin.flat(new Vec3(0, -Math.signum(up.apply(cuts.get(k))), 0), p, a.getFirst().at(), b.getFirst().at(), q);
            skin.flat(new Vec3(-Math.signum(across), 0, 0), p, a.getLast().at(), b.getLast().at(), q);
        }
        end(skin, cuts.getFirst(), 1);
        end(skin, cuts.getLast(), -1);
        return skin.formed();
    }

    /** Its round at {@code along}, from the sheet it lies on up to the edge it is against. */
    private List<Skin.Corner> at(final double along) {
        final List<Skin.Corner> round = new ArrayList<>();
        final double high = up.apply(along);
        for (int k = 0; k <= ROUND; k++) {
            final double turn = Math.PI / 2 * k / ROUND;
            round.add(new Skin.Corner(corner.apply(along).plus(new Vec3(across * Math.cos(turn), high * Math.sin(turn),
                    0)), new Vec3(Math.cos(turn) / across, Math.sin(turn) / high, 0)));
        }
        return round;
    }

    private void end(final Skin skin, final double along, final int ahead) {
        final List<Skin.Corner> round = at(along);
        final Vec3 out = new Vec3(0, 0, ahead);
        final Skin.Corner middle = new Skin.Corner(corner.apply(along), out);
        for (int k = 1; k <= ROUND; k++) {
            skin.three(middle, new Skin.Corner(round.get(k - 1).at(), out), new Skin.Corner(round.get(k).at(), out));
        }
    }
}
