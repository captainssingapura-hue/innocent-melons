package melons.innocent.extended.seats;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * A car's rear bench said as figures, for two or three: a cushion as wide as the car lets it be, on the pan and down
 * over its front edge, and a back over the wall behind. How high it is and how it leans is chosen.
 *
 * @param hip  where the hips are of who sits in it, on the car's middle line
 * @param room what it is in
 * @param wide how wide its cushion is
 * @param back its back, as wide at its top as at its foot
 */
public record BenchLines(Vec3 hip, BenchRoom room, double wide, SeatLines.Back back) {

    /** How far over the pan the cushion's underside is, wire being under it. */
    static final double OVER = 0.9;
    private static final double LEAN = 22;
    /** How far under the hips the back's foot is, and how far ahead of the wall's top it passes. */
    private static final double UNDER = 12.5;
    private static final double CLEAR = 1.1;

    /** That for hips so high, {@code wide} its cushion, {@code back} its back. */
    public BenchLines(final Vec3 hip, final BenchRoom room, final double wide, final double back) {
        this(hip, room, wide, new SeatLines.Back(57, back, back, 57, 9, LEAN, hip.z() - room.wall() - CLEAR
                - (room.top() - hip.y() + UNDER) * Math.tan(Math.toRadians(LEAN)), UNDER));
    }

    /** What its cushion is drawn as from its side, along and up, round to the left. */
    List<Spot> cushion() {
        final double under = room.pan() + OVER;
        final double behind = hip.z() - back.behind() + 2.4;
        return List.of(new Spot(behind, under), new Spot(room.heel() + 1.2, under),
                new Spot(room.heel() + 6, room.pan() - 4.5), new Spot(hip.z() + 29, room.pan() - 2.5),
                new Spot(hip.z() + 31, hip.y() - 4.5), new Spot(hip.z() + 28, hip.y() - 2),
                new Spot(hip.z(), hip.y() - 7.3), new Spot(behind, hip.y() - 10));
    }

    /** A place on the back's hind face, {@code up} along it from its foot, {@code ahead} of it. */
    public Vec3 leant(final double up, final double ahead) {
        return back.at(hip, up, ahead);
    }
}
