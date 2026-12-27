package com.example.fxsuite.vulkan.render;

import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * How far a thing reaches wherever it is copied, and so whether a picture shows any of it: the box round its points in
 * its own frame, taken to where each copy stands. What the copies come to together is worked out once, and again only
 * when they are filled again.
 */
final class Reaches {

    /** The box round all of some copies, and which filling of them it is of. */
    private record Known(List<Filling> of, Bounds box) {
    }

    private final Laid laid;
    private final Bounds own;
    private final Map<Copies, Known> known = new WeakHashMap<>();

    /** Of a thing within {@code own} in its own frame, its copies laid out as {@code laid} has them. */
    Reaches(final Laid laid, final Bounds own) {
        this.laid = laid;
        this.own = own;
    }

    /** The box round every one of {@code copies}, of which there is one at least, in the frame they are placed in. */
    Bounds of(final Copies copies) {
        final List<Filling> each = copies.each();
        Known now = known.get(copies);
        if (now == null || now.of() != each) {
            now = new Known(each, round(each));
            known.put(copies, now);
        }
        return now.box();
    }

    /** The box round every one of {@code copies}, each said as a copy is. */
    Bounds round(final List<Filling> copies) {
        return copies.stream().map(copy -> placed(own, laid.placed(copy))).reduce(Bounds::and).orElseThrow();
    }

    /**
     * Whether any of {@code copies}, placed from where {@code stands} says, has to be drawn by {@code pass}. Cards
     * turned to the eye, and points that slide, are not where the mesh has them, and are always drawn.
     */
    boolean seen(final Pass pass, final Camera camera, final Copies copies, final Mat4 stands) {
        if (laid.turns() || laid.slides()) {
            return true;
        }
        return copies.count() > 0 && new Seeing(pass, camera).has(placed(of(copies), stands));
    }

    /** The box, upright, round {@code box} once {@code by} has moved and turned it. */
    private Bounds placed(final Bounds box, final Mat4 by) {
        final Spot middle = box.middle();
        final Spot half = box.most().minus(box.least()).times(0.5);
        final Spot reach = new Spot(across(by, 0, half), across(by, 1, half), across(by, 2, half));
        final Spot at = new Spot(along(by, 0, middle), along(by, 1, middle), along(by, 2, middle));
        return new Bounds(at.minus(reach), at.plus(reach));
    }

    private double along(final Mat4 by, final int row, final Spot at) {
        return by.at(row, 0) * at.across() + by.at(row, 1) * at.up() + by.at(row, 2) * at.along() + by.at(row, 3);
    }

    private double across(final Mat4 by, final int row, final Spot half) {
        return Math.abs(by.at(row, 0)) * half.across() + Math.abs(by.at(row, 1)) * half.up()
                + Math.abs(by.at(row, 2)) * half.along();
    }
}
