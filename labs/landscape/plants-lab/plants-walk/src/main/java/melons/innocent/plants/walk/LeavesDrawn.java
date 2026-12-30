package melons.innocent.plants.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.plants.leaf.Blade;
import melons.innocent.plants.leaf.LeafDesign;
import melons.innocent.plants.leaf.LeafProxy;

import java.util.ArrayList;
import java.util.List;

/**
 * Leaves by themselves on the card, to be judged by the eye: a row to each design, standing on their stalks and
 * leaning a little back. Along a row, the leaf as made showing its upper side, the same turned to show its
 * underside, the leaf made plainer, and its proxy. Each in the lab's leaf blade, told its own green.
 */
public final class LeavesDrawn implements AutoCloseable {

    /** How finely a leaf is made as made, and plainer. */
    private static final int FINE = 96;
    private static final int PLAIN = 40;
    /** How far the leaves lean back, degrees. */
    private static final double LEANS = 12;
    private static final double ROOM = 1.35;

    private final List<LeafDesign> designs;
    private final Looked look;
    private final List<List<Shaped>> forms = new ArrayList<>();

    /** {@code designs}, on {@code card}. */
    public LeavesDrawn(final Card card, final Laid laid, final List<LeafDesign> designs) {
        this.designs = List.copyOf(designs);
        this.look = new Looked(card, new Look(laid, new Shades().of(new Materials.LeafBlade())));
        for (final LeafDesign design : designs) {
            final Shaped made = new Shaped(card, laid, new Blade(design).formed(FINE));
            forms.add(List.of(made, made, new Shaped(card, laid, new Blade(design).formed(PLAIN)),
                    new Shaped(card, laid, new LeafProxy(design.sheet()).formed())));
        }
    }

    /** How far across the rows reach, and how high: for whoever looks at them to stand back by. */
    public Vec3 reach() {
        double wide = 0;
        double high = 0;
        for (final LeafDesign design : designs) {
            wide = Math.max(wide, 4 * design.sheet().wide() * ROOM);
            high += (design.sheet().tall() + design.sheet().stalk()) * ROOM;
        }
        return new Vec3(wide, high, 0);
    }

    /** Where the leaf of the row {@code row} and the place {@code place} along it stands. */
    Mat4 stands(final int row, final int place) {
        double up = 0;
        for (int before = 0; before < row; before++) {
            up += (designs.get(before).sheet().tall() + designs.get(before).sheet().stalk()) * ROOM;
        }
        final double apart = designs.get(row).sheet().wide() * ROOM;
        final Mat4 leant = new Turned(new Vec3(1, 0, 0), -LEANS).matrix();
        final Mat4 turned = place == 1 ? new Turned(new Vec3(0, 1, 0), 180).matrix() : new Mat4();
        return new Mat4(new Vec3((place - 1.5) * apart, up, 0)).times(leant).times(turned);
    }

    /** All of them, drawn on {@code pass}. */
    public void drawn(final Pass pass, final Camera camera) {
        drawn(pass, camera, new Mat4());
    }

    /** The same, the whole of them moved as {@code moved} says. */
    public void drawn(final Pass pass, final Camera camera, final Mat4 moved) {
        for (int row = 0; row < designs.size(); row++) {
            for (int place = 0; place < forms.get(row).size(); place++) {
                look.drawn(pass, forms.get(row).get(place), moved.times(stands(row, place)), camera, 1,
                        designs.get(row).sheet().tint());
            }
        }
    }

    @Override
    public void close() {
        forms.forEach(row -> row.stream().distinct().forEach(Shaped::close));
        look.close();
    }
}
