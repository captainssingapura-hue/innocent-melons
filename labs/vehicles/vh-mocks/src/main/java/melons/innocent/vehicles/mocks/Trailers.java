package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Sheet;

/** A trailer drawn by its front: a box on a frame, three axles under its back, and legs to stand on by itself. */
record Trailers() implements Look {

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room frame = new Room(sheet, "frame");
        final Room box = new Room(sheet, "box");
        final Room legs = new Room(sheet, "legs");
        final Rolling rolling = new Rolling(sheet);
        final Loads loads = new Loads();
        loads.frame(frame, to);
        loads.box(box, to);
        loads.guards(rolling, 0, to);
        loads.tail(box, frame.low() - 62, to);
        loads.sideRails(box.half() - 3, legs.up(0.35), rolling.along(0) + rolling.radius(0) + 25, legs.back() - 30, to);
        final Forms forms = new Forms();
        final Mesh[] standing = new Mesh[5];
        for (int side = 0; side < 2; side++) {
            final double across = (side == 0 ? -1 : 1) * (legs.half() - 12);
            standing[side] = forms.box(new Vec3(across - 7, legs.low() + 4, legs.along(0.15)), new Vec3(across + 7,
                    legs.high(), legs.along(0.85)));
            standing[2 + side] = forms.box(new Vec3(across - 12, legs.low(), legs.back() - 4), new Vec3(across + 12,
                    legs.low() + 4, legs.front() + 4));
        }
        standing[4] = forms.bar(new Vec3(12 - legs.half(), legs.up(0.6), legs.along(0.5)), new Vec3(legs.half() - 12,
                legs.up(0.6), legs.along(0.5)), 6);
        to.put(Shape.Sort.METAL, "legs", standing);
        rolling.across(to, 0, 16);
        rolling.drawn(to);
    }
}
