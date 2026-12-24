package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;

/** How far a box is from the eye along each of the world's ways, at its nearest: nothing, where the eye is abreast. */
record Near(Bounds box, Vec3 eye) {

    double across() {
        return off(box.least().across(), box.most().across(), eye.x());
    }

    double up() {
        return off(box.least().up(), box.most().up(), eye.y());
    }

    double along() {
        return off(box.least().along(), box.most().along(), eye.z());
    }

    private double off(final double least, final double most, final double at) {
        return Math.max(0, Math.max(least - at, at - most));
    }
}
