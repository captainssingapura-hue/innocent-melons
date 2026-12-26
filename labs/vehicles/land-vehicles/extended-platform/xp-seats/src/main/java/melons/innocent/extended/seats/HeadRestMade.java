package melons.innocent.extended.seats;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;
import melons.innocent.vehiclelab.forms.Stuffed;

import java.util.ArrayList;
import java.util.List;

/**
 * A head rest: a pad of foam on two posts, those one rod bent twice inside it, that slide in two sockets in front of
 * the back's frame.
 *
 * @param seat the seat, its back as it leans
 * @param is   its figures
 */
record HeadRestMade(SeatLines seat, CarSeatLines.Rest is) {

    private static final int ROUND = 20;
    /** The posts: how far round, how far down from the frame's top they go, how far up into the pad. */
    private static final double POST = 0.6;
    private static final double DOWN = 8;
    private static final double INTO = 8;
    /** A socket: how far round outside and in, how far down from the frame's top its middle is, how long it is. */
    private static final double SOCKET = 1.1;
    private static final double BORE = 0.65;
    private static final double SET = 4;
    private static final double LONG = 5;
    private static final Vec3 OUT = new Vec3(1, 0, 0);

    /** {@code frame} with the two sockets on, each on a block. */
    Mesh sockets(final Mesh frame) {
        final List<Mesh> all = new ArrayList<>(List.of(frame));
        final double up = seat.back().high() - SET;
        final double deep = is.post() - SOCKET + 0.1;
        for (final int side : List.of(-1, 1)) {
            final Vec3 off = OUT.times(side * is.apart() / 2);
            all.add(new Sleeve(seat.leant(up, is.post()).plus(off), seat.up(), LONG, SOCKET, BORE, ROUND).mesh());
            all.add(new Plate(List.of(new Spot(-0.5, 0), new Spot(0.5, 0), new Spot(0.5, deep), new Spot(-0.5, deep)),
                    List.of(), seat.leant(up, 0).plus(off), OUT, seat.ahead(), LONG).mesh());
        }
        return new Blocks().joined(all);
    }

    /** The rod. */
    Mesh posts() {
        final double low = seat.back().high() - DOWN;
        final double high = is.low() + INTO;
        final Vec3 half = OUT.times(is.apart() / 2);
        return new Shapes(ROUND).pipe(List.of(seat.leant(low, is.post()).minus(half),
                seat.leant(high, is.post()).minus(half), seat.leant(high, is.post()).plus(half),
                seat.leant(low, is.post()).plus(half)), POST);
    }

    /** The foam. */
    Mesh pad() {
        final double wide = is.wide() / 2;
        final double deep = is.deep() / 2;
        final List<Stuffed.Stop> all = List.of(
                stop(is.low(), 0.78 * wide, 0.7 * deep), stop(is.low() + 0.6, 0.9 * wide, 0.86 * deep),
                stop(is.low() + 2, wide, deep), stop(is.high() - 5, 0.98 * wide, deep),
                stop(is.high() - 2, 0.93 * wide, 0.9 * deep), stop(is.high() - 0.6, 0.83 * wide, 0.72 * deep),
                stop(is.high(), 0.7 * wide, 0.5 * deep));
        return new Stuffed(OUT, seat.ahead(), all).mesh();
    }

    /** Where the outer post is in its socket, and where the pad is on the rod. */
    Vec3 socket() {
        return seat.leant(seat.back().high() - SET, is.post()).plus(OUT.times(is.apart() / 2 + POST));
    }

    Vec3 bonded() {
        return seat.leant(is.low(), is.post()).plus(OUT.times(is.apart() / 2));
    }

    private Stuffed.Stop stop(final double up, final double wide, final double deep) {
        return new Stuffed.Stop(seat.leant(up, is.ahead()), wide, deep);
    }
}
