package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.visibility.Around;
import melons.innocent.core.visibility.Squares;

import java.util.List;

/**
 * Which of many things that stay where they are cast a shadow, and show in mirrors: those round the eye, within a
 * kilometre each way of it unless a run says {@code -Dland.shadows.within=} so many metres, and none further off,
 * whose shadows would be too small to tell. What stands for rays is gathered afresh for every picture, each thing by
 * itself, so thousands far away are dear for nothing. Only shadows go by this: what is drawn does not.
 */
public final class Casting {

    private final Squares<Integer> things = new Squares<>();
    private final double within;

    /** Of things each within its own of {@code boxes}, in their order, as the run says. */
    public Casting(final List<Bounds> boxes) {
        this(boxes, Double.parseDouble(System.getProperty("land.shadows.within", "1000")) * 100);
    }

    /** The same, those {@code within} so many centimetres each way of the eye casting. */
    Casting(final List<Bounds> boxes, final double within) {
        this.within = within;
        for (int one = 0; one < boxes.size(); one++) {
            things.entered(one, boxes.get(one));
        }
    }

    /** Those that cast while the eye is at {@code eye}, each by its place in the order they were given. */
    public List<Integer> near(final Vec3 eye) {
        return things.within(new Around(new Spot(eye.x(), eye.y(), eye.z()), within));
    }
}
