package melons.innocent.vehicles.mocks;

import java.util.ArrayList;
import java.util.List;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Folds;
import melons.innocent.core.vehicles.Leg;

/**
 * A leg that folds away, in centimetres, with two wheels side by side at its foot. The leg turns about its hinge, and
 * its wheels with it, about their own axle besides.
 *
 * @param leg    it
 * @param called what it is called
 * @param wide   how wide each of its tyres is
 * @param apart  how far each is from the middle of the axle
 */
record Folding(Leg leg, String called, double wide, double apart) {

    private static final double CM = 100;

    void drawn(final Shapes to) {
        final Folds folds = leg.folds().orElseThrow();
        final Vec3 hinge = vec(folds.hinge());
        final Vec3 hub = vec(leg.at());
        final Vec3 foot = hub.minus(hinge);
        final Forms forms = new Forms();
        final double thick = 0.3 * leg.radius() * CM;
        // its stay goes the way it folds from: across, or along
        final Vec3 aside = new Vec3(folds.about().along(), 0, -folds.about().across()).times(-0.42 * foot.length());
        to.spinning(Shape.Sort.METAL, called + " leg", List.of(forms.bar(new Vec3(0, 0, 0), foot.times(0.62), 1.35
                * thick), forms.bar(foot.times(0.6), foot, thick), forms.bar(foot.plus(new Vec3(-apart, 0, 0)), foot
                        .plus(new Vec3(apart, 0, 0)), 0.7 * thick), forms.bar(aside.plus(new Vec3(0, -8, 0)),
                                foot.times( 0.6), 0.6 * thick)), hinge, Shape.Spins.SHAFT);
        final double radius = leg.radius() * CM;
        final List<Mesh> tyres = new ArrayList<>();
        final List<Mesh> wheels = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            final Vec3 there = new Vec3(side * apart, 0, 0);
            tyres.add(forms.moved(new Turned(Turned.About.ACROSS, radius, wide).mesh(), there));
            wheels.add(forms.moved(new Turned(Turned.About.ACROSS, 0.52 * radius, wide + 2).mesh(), there));
        }
        to.spinning(Shape.Sort.TYRE, called + " wheels' tyres", tyres, hub, Shape.Spins.SHAFT);
        to.spinning(Shape.Sort.WHEEL, called + " wheels", wheels, hub, Shape.Spins.SHAFT);
    }

    private Vec3 vec(final Spot spot) {
        return new Vec3(spot.across(), spot.up(), spot.along()).times(CM);
    }
}
