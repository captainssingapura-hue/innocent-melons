package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/**
 * A closed form over ribs, from the hindmost to the foremost, flat from each to the next: a car's body, a hull, a wing.
 * Two ribs at one place make a step there, up or down or in.
 *
 * @param middle how far to the right the middle of all its ribs is
 * @param ribs   its ribs
 */
record Loft(double middle, List<Rib> ribs) {

    Loft {
        ribs = List.copyOf(ribs);
    }

    /** One down the middle of the vehicle. */
    Loft(final Rib... ribs) {
        this(0, List.of(ribs));
    }

    Mesh mesh() {
        final Faces faces = new Faces();
        for (int rib = 0; rib + 1 < ribs.size(); rib++) {
            final Rib one = ribs.get(rib);
            final Rib next = ribs.get(rib + 1);
            faces.four(low(one, 1), high(one, 1), high(next, 1), low(next, 1));
            faces.four(low(one, -1), low(next, -1), high(next, -1), high(one, -1));
            faces.four(high(one, -1), high(next, -1), high(next, 1), high(one, 1));
            faces.four(low(one, -1), low(one, 1), low(next, 1), low(next, -1));
        }
        final Rib back = ribs.getFirst();
        final Rib front = ribs.getLast();
        faces.four(low(back, -1), high(back, -1), high(back, 1), low(back, 1));
        return faces.four(low(front, -1), low(front, 1), high(front, 1), high(front, -1)).formed();
    }

    private Vec3 low(final Rib rib, final int side) {
        return new Vec3(middle + side * rib.lowHalf(), rib.low(), rib.along());
    }

    private Vec3 high(final Rib rib, final int side) {
        return new Vec3(middle + side * rib.highHalf(), rib.high(), rib.along());
    }
}
