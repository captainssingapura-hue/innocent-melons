package melons.innocent.extended.seats;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.SeatParts;
import melons.innocent.vehiclelab.forms.Blocks;

/**
 * How high and how far along what a seat stands on is, as the seat is moved; and boxes there, said from its middle.
 *
 * @param seat  the seat's figures
 * @param room  what it stands in
 * @param walls how thick it all is
 */
record TruckStandLevels(TruckSeatLines seat, TruckSeatRoom room, SeatWalls walls) {

    /** How far along the hips are at rest, and as the frame has been carried. */
    double hips() {
        return seat.hip().z();
    }

    double carried() {
        return seat.carried().z();
    }

    /** How high the base's plate's top is, the pins in its cheeks, those in the frame, and that plate's underside. */
    double deck() {
        return room.floor() + walls.of(new SeatParts.SeatBase());
    }

    double low() {
        return room.heel() + is().arm().low();
    }

    double high() {
        return seat.carried().y() - is().arm().high();
    }

    double under() {
        return seat.carried().y() - is().frame();
    }

    /** How far behind its foot an arm's top is. */
    double reach() {
        return is().back(seat.risen());
    }

    /** A plate from {@code low} up, as far each way of the hips, at {@code along}, as both are. */
    Mesh plate(final double low, final double thick, final double along) {
        final TruckSeatStand.Sides plate = is().plate();
        return box(-plate.half(), 2 * plate.half(), low, low + thick, along + plate.back(), along + plate.front());
    }

    Mesh box(final double from, final double wide, final double low, final double high, final double back,
             final double front) {
        return new Blocks().box(middle() + from, middle() + from + wide, low, high, back, front);
    }

    /** How far out the seat's middle is. */
    double middle() {
        return seat.hip().x();
    }

    TruckSeatStand is() {
        return seat.stand();
    }

    /** The place so far {@code off} the seat's middle. */
    Vec3 at(final double off, final double up, final double along) {
        return new Vec3(middle() + off, up, along);
    }
}
