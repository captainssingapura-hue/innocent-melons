package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Sheet;

/**
 * An aircraft's wheel, as large as the box its sheet has it run into by, in centimetres.
 *
 * @param called what the box is called
 * @param room   the box
 */
record Wheeled(String called, Room room) {

    Wheeled(final Sheet sheet, final String called) {
        this(called, new Room(sheet, called));
    }

    /** Where its middle is. */
    Vec3 hub() {
        return new Vec3(room.middle(), room.up(0.5), room.along(0.5));
    }

    /** It, turning as the aircraft rolls. */
    void drawn(final Shapes to) {
        final double radius = room.tall() / 2;
        final Shape.Turns turns = new Shape.Turns(radius, false);
        to.turning(Shape.Sort.TYRE, called + "'s tyre", new Turned(Turned.About.ACROSS, radius, 2 * room.half()).mesh(),
                hub(), turns);
        to.turning(Shape.Sort.WHEEL, called, new Turned(Turned.About.ACROSS, 0.5 * radius, 2 * room.half() + 2).mesh(),
                hub(), turns);
    }
}
