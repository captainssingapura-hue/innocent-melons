package melons.innocent.vehicles.mocks;

import java.util.List;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Fan;

/**
 * A jet hung under a wing, in centimetres: its cowl, open before and behind, the fan that is seen in it, and what is
 * left of its core behind that.
 *
 * @param fan    its fan
 * @param called what it is called
 * @param back   how far behind the fan its cowl ends
 * @param front  and how far before it begins
 */
record FannedJet(Fan fan, String called, double back, double front) {

    private static final double CM = 100;

    void drawn(final Shapes to) {
        final Vec3 at = new Vec3(fan.at().across(), fan.at().up(), fan.at().along()).times(CM);
        final double wide = fan.reach() * CM;
        final Forms forms = new Forms();
        to.put(Shape.Sort.BODY, called + "'s cowl", forms.moved(ring(new double[] {1.02 * wide, -back}, new double[] {
            1.08 * wide, -back}, new double[] {1.3 * wide, -0.45 * back}, new double[] {1.34 * wide, 0.1 * front},
                new double[] {1.27 * wide, 0.7 * front}), at));
        to.put(Shape.Sort.METAL, called + "'s lip", forms.moved(ring(new double[] {1.27 * wide, 0.7 * front},
                new double[] {1.18 * wide, 0.95 * front}, new double[] {1.09 * wide, front}, new double[] {1.02 * wide,
                    0.92 * front}, new double[] {1.03 * wide, 0.6 * front}), at));
        final Mesh throat = ring(new double[] {1.03 * wide, 0.6 * front}, new double[] {1.03 * wide, -30}, new double[]
                {
            0, -30});
        final Mesh hind = ring(new double[] {0, -0.6 * back}, new double[] {1.02 * wide, -0.6 * back}, new double[]
                {1.02 * wide, -back});
        to.put(Shape.Sort.UNDER, called + "'s ducts", forms.moved(throat, at), forms.moved(hind, at));
        to.put(Shape.Sort.METAL, called + "'s core", forms.moved(ring(new double[] {0, -back - 85}, new double[] {0.14
                * wide, -back - 50}, new double[] {0.36 * wide, -back - 42}, new double[] {0.62 * wide, -0.9 * back},
                new double[] {0.66 * wide, -0.6 * back}), at));
        new Propelling(fan, called + "'s fan", 0.3 * wide, 0.45 * wide).drawn(to);
    }

    private Mesh ring(final double[]... outline) {
        return new Turned(Turned.About.ALONG, outline).mesh();
    }

    /** What it hangs from: from over its cowl to under the wing, {@code wing} high there. */
    Mesh pylon(final double wing) {
        final double out = fan.at().across() * CM;
        final double low = fan.at().up() * CM + 0.9 * fan.reach() * CM;
        final double along = fan.at().along() * CM;
        return new Loft(out, List.of(new Rib(along - back - 170, wing - 12, wing + 4, 6), new Rib(along - back + 20, low
                + 5, wing + 8, 15), new Rib(along - 0.5 * back, low, wing + 6, 17), new Rib(along + 0.25 * front, low,
                        low + 46, 8))).mesh();
    }
}
