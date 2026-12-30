package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A turbine on either side of a hull, breathing in ahead and out behind, each on an arm, in centimetres.
 *
 * @param right the room of the one on the right
 * @param from  how far out its arm begins
 * @param thick how thick that is
 * @param along and how long, the way the hull goes
 */
record Nacelles(Room right, double from, double thick, double along) {

    void drawn(final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> cowls = new ArrayList<>();
        final List<Mesh> dark = new ArrayList<>();
        final List<Mesh> arms = new ArrayList<>();
        final double radius = right.tall() / 2;
        final double reach = right.front() - right.back();
        for (final int side : new int[] {-1, 1}) {
            final Vec3 back = new Vec3(side * right.middle(), right.up(0.5), right.back());
            cowls.add(forms.moved(new Turned(Turned.About.ALONG, new double[] {0, 30}, new double[] {0.72 * radius, 30},
                    new double[] {radius, 0.4 * reach}, new double[] {radius, 0.8 * reach}, new double[] {0.8 * radius,
                        reach - 14}, new double[] {0, reach - 14}).mesh(), back));
            dark.add(forms.moved(new Turned(Turned.About.ALONG, new double[] {0, 0}, new double[] {0.6 * radius, 0},
                    new double[] {0.66 * radius, 34}, new double[] {0, 34}).mesh(), back));
            dark.add(forms.moved(new Turned(Turned.About.ALONG, new double[] {0, reach - 16}, new double[] {0.7
                    * radius, reach - 16}, new double[] {0.42 * radius, reach}, new double[] {0, reach}).mesh(), back));
            arms.add(forms.bar(new Vec3(side * from, right.up(0.5), right.along(0.62)), new Vec3(side * (right.middle()
                    - 20), right.up(0.5), right.along(0.62)), thick, along));
        }
        to.put(Shape.Sort.CABIN, "engines' cowls", cowls);
        to.put(Shape.Sort.UNDER, "intakes and exhausts", dark);
        to.put(Shape.Sort.BODY, "engines' arms", arms);
    }
}
