package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.ArrayList;
import java.util.List;

/**
 * Two who fly an aircraft side by side, their seats and what is before them, in centimetres.
 *
 * @param cockpit where they sit
 * @param high    how high their seats are
 * @param out     how far out to either side
 */
record Seated(Room cockpit, double high, double out) {

    void drawn(final Shapes to) {
        final double at = cockpit.back();
        final Forms forms = new Forms();
        final List<Mesh> seats = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            final double middle = side * out;
            seats.add(forms.box(new Vec3(middle - 25, high - 12, at + 22), new Vec3(middle + 25, high, at + 72)));
            seats.add(forms.box(new Vec3(middle - 25, high - 2, at + 12), new Vec3(middle + 25, high + 68, at + 23)));
        }
        to.put(Shape.Sort.SEAT, "seats", seats);
        for (final int side : new int[] {-1, 1}) {
            new Crew(new Vec3(side * out, high, at + 41)).drawn(to);
        }
        to.put(Shape.Sort.CABIN, "instruments", forms.pane(10, new Vec3(-78, high + 16, at + 122), new Vec3(78, high
                + 16, at + 122), new Vec3(72, high + 50, at + 136), new Vec3(-72, high + 50, at + 136)));
    }
}
