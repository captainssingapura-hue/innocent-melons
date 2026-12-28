package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fxsuite.vulkan.space.Vec3;
import java.util.List;
import java.util.stream.Stream;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Axle;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/**
 * Each finished car, truck and saloon keeps to its sheet: its tyres where the sheet has wheels and as big, and it as
 * long, as wide and as high as that says.
 */
class TheSheetIsKeptToTest {

    private static final double CM = 100;
    /** How far out a wheel may be, and how far out the size of the whole, in centimetres. */
    private static final double WHEEL = 3;
    private static final double WHOLE = 12;

    @TestFactory
    Stream<DynamicTest> eachKeepsToItsSheet() {
        return Stream.of("the SUV", "the saloon", "the tractor").map(name -> DynamicTest.dynamicTest(name, () -> kept(
                switch (name) {
                    case "the SUV" -> new GlmCar(false);
                    case "the saloon" -> new GlmCar(true);
                    default -> new Tractor();
                })));
    }

    private void kept(final CarOnRoad car) {
        final Sheet sheet = car.sheet();
        final List<Axle> axles = ((Carried.OnWheels) sheet.carried()).axles();
        final List<List<Vec3>> tyres = car.built().placed().entrySet().stream().filter(part -> part.getKey().part()
                .name().endsWith("tyre")).map(part -> points(part.getKey(), part.getValue())).toList();
        assertEquals(axles.stream().mapToInt(axle -> axle.across().size()).sum(), tyres.size(), "as many wheels");
        for (final Axle axle : axles) {
            for (final double across : axle.across()) {
                final Vec3 wanted = new Vec3(across, axle.tyre().radius(), -axle.behind()).times(CM);
                final double near = tyres.stream().mapToDouble(tyre -> middle(tyre).minus(wanted).length()).min()
                        .orElseThrow();
                assertTrue(near < WHEEL, "a wheel at " + wanted + ", the nearest " + near + " cm off; they are at "
                        + tyres.stream().map(this::middle).toList());
            }
        }
        // a mirror folds, and is not counted in how wide a vehicle is
        final List<Vec3> all = car.built().placed().entrySet().stream().filter(part -> !part.getKey().part().name()
                .contains("mirror")).flatMap(part -> points(part.getKey(), part
                .getValue()).stream()).toList();
        final Spot least = sheet.least().times(CM);
        final Spot most = sheet.most().times(CM);
        final Vec3 low = least(all);
        final Vec3 high = most(all);
        final String said = "from " + low + " to " + high + ", and its sheet from " + least + " to " + most;
        assertEquals(least.along(), low.z(), WHOLE, said);
        assertEquals(most.along(), high.z(), WHOLE, said);
        assertEquals(most.across(), high.x(), WHOLE, said);
        assertEquals(most.up(), high.y(), WHOLE, said);
    }

    private List<Vec3> points(final PartAt part, final Vec3 at) {
        final Part shape = part.shape();
        return shape.form().points().stream().map(at::plus).toList();
    }

    private Vec3 middle(final List<Vec3> points) {
        return least(points).plus(most(points)).times(0.5);
    }

    private Vec3 least(final List<Vec3> points) {
        return points.stream().reduce((a, b) -> new Vec3(Math.min(a.x(), b.x()), Math.min(a.y(), b.y()),
                Math.min(a.z(), b.z()))).orElseThrow();
    }

    private Vec3 most(final List<Vec3> points) {
        return points.stream().reduce((a, b) -> new Vec3(Math.max(a.x(), b.x()), Math.max(a.y(), b.y()),
                Math.max(a.z(), b.z()))).orElseThrow();
    }
}
