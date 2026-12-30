package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.bench.subject.Astride;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * The walks' bot as one of a crew, sat in a seat with its hands before it on what the aircraft is flown by, and its
 * feet on the pedals.
 *
 * @param seat where it sits, on top of the seat
 * @param called whose its parts are
 * @param lean how far it leans, back where that is less than nothing, in degrees
 * @param tall how tall it is, in centimetres
 */
record Crew(Vec3 seat, String called, double lean, double tall) {

    /** Sat upright, as tall as most who fly are. */
    Crew(final Vec3 seat) {
        this(seat, seat.x() < 0 ? "left pilot's" : "right pilot's", -5, 180);
    }

    void drawn(final Shapes to) {
        final Bot usual = new Bot();
        final double size = tall / usual.tall();
        new Rider(seat, new Astride(lean, new Vec3(15, 27, 37).times(size), new Vec3(13, -34, 70).times(size), 7), new
                Bot(usual.build(), tall, usual.finish()), called).drawn(to);
    }
}
