package melons.innocent.extended.controls;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Mirrored;
import melons.innocent.parts.core.Piece;

/** What is said as if the driver sat on the right, where they sit on the left. */
public record OnTheLeft() {

    public Piece of(final Piece right) {
        return new Piece(right.name(), right.group(), right.kind(), false, right.of(),
                new Mirrored(right.form()).mesh());
    }

    public Joint of(final Joint right) {
        return new Joint(right.carrier(), right.carried(), of(right.at()), right.joining());
    }

    public Vec3 of(final Vec3 right) {
        return new Vec3(-right.x(), right.y(), right.z());
    }
}
