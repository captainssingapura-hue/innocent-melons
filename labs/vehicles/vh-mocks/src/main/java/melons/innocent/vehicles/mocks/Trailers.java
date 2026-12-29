package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/**
 * A trailer drawn by its front: a box or a load behind curtains on a frame, two axles or three under its back, and legs
 * to stand on by itself.
 */
record Trailers() implements Look {

    private static final String CURTAINS = "curtains";
    /** How far apart the straps that hold a curtain down are, about. */
    private static final double STRAPS = 68;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room frame = new Room(sheet, "frame");
        final boolean soft = sheet.blocks().stream().anyMatch(block -> block.name().equals(CURTAINS));
        final Room box = new Room(sheet, soft ? CURTAINS : "box");
        final Room legs = new Room(sheet, "legs");
        final Rolling rolling = new Rolling(sheet);
        final Loads loads = new Loads();
        loads.frame(frame, to);
        if (soft) {
            curtains(box, to);
        } else {
            loads.box(box, to);
        }
        loads.guards(rolling, 0, to);
        loads.tail(box, Math.min(rolling.radius(0), frame.low() - 40), to);
        loads.sideRails(box.half() - 3, legs.up(0.2), rolling.along(0) + rolling.radius(0) + 25, legs.back() - 30, to);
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

    /** A floor and a roof, stiff ends, and a curtain down either side with its straps. */
    private void curtains(final Room box, final Shapes to) {
        final Forms forms = new Forms();
        final double all = box.half();
        to.box(Shape.Sort.LOAD, "curtains", new Vec3(2.5 - all, box.low() + 12, box.back() + 8), new Vec3(all - 2.5, box
                .high() - 14, box.front() - 8));
        final List<Mesh> stiff = new ArrayList<>();
        stiff.add(forms.box(new Vec3(-all, box.low(), box.back()), new Vec3(all, box.low() + 13, box.front())));
        stiff.add(forms.box(new Vec3(-all, box.high() - 15, box.back()), new Vec3(all, box.high(), box.front())));
        stiff.add(forms.box(new Vec3(-all, box.low(), box.front() - 9), new Vec3(all, box.high(), box.front())));
        stiff.add(forms.box(new Vec3(-all, box.low(), box.back()), new Vec3(all, box.high(), box.back() + 9)));
        to.put(Shape.Sort.WING, "floor, roof and ends", stiff);
        final List<Mesh> straps = new ArrayList<>();
        final int many = (int) ((box.front() - box.back()) / STRAPS);
        for (final int side : new int[] {-1, 1}) {
            for (int strap = 1; strap < many; strap++) {
                final double at = box.along((double) strap / many);
                straps.add(forms.box(new Vec3(side * (all - 3), box.low() + 8, at - 2), new Vec3(side * (all - 1),
                        box.high() - 14, at + 2)));
            }
        }
        to.put(Shape.Sort.CABIN, "straps", straps);
        to.put(Shape.Sort.UNDER, "doors' bars", forms.box(new Vec3(-0.5 * all, box.low() + 8, box.back() - 2), new
                Vec3(-0.46 * all, box.high() - 12, box.back() + 1)), forms.box(new Vec3(0.46 * all, box.low() + 8,
                        box.back() - 2), new Vec3(0.5 * all, box.high() - 12, box.back() + 1)), forms.box(new
                                Vec3(-0.6, box.low() + 2, box .back() - 1), new Vec3(0.6, box.high() - 2, box.back() +
                                        1)));
    }
}
