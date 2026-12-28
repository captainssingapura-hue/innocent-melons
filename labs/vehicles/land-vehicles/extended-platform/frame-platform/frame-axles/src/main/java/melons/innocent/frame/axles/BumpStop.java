package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;

import java.util.List;

/**
 * A rubber stop at the end of an axle's travel, round a rod or a bolt: stout where it stands and slimmer at its end,
 * and shorter once what it stops has come up against it.
 *
 * @param length how long it is, left alone
 * @param out    how far round it is where it stands
 * @param bore   how far round its bore is
 */
public record BumpStop(double length, double out, double bore) {

    private static final int ROUND = 24;
    private static final double STOUT = 0.45;
    private static final double SLIM = 0.82;

    /** It, standing at {@code from} and reaching {@code way}, {@code room} left for it. */
    public Mesh mesh(final Vec3 from, final Vec3 way, final double room) {
        final double now = Math.min(length, room);
        final double stout = now * STOUT;
        return new Shapes(ROUND).joined(List.of(
                new Sleeve(from.plus(way.times(stout / 2)), way, stout, out, bore, ROUND).mesh(),
                new Sleeve(from.plus(way.times((stout + now) / 2)), way, now - stout, out * SLIM, bore, ROUND).mesh()));
    }

    /** How much of its length is squeezed out of it with {@code room} left: nought where nothing touches it. */
    public double squeezed(final double room) {
        return Math.max(0, 1 - room / length);
    }
}
