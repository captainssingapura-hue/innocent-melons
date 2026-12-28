package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.Spot;

import java.util.List;

/**
 * Something turned on a lathe, about an axis across the vehicle: half its section, drawn round to the left, each spot
 * so far out along the axis from {@code middle} and so far off it. One closed form, with a hole through it where its
 * section stays off the axis.
 *
 * @param section its section
 * @param middle  where on the axis its section's nought is
 * @param round   how many flat sides it is round in
 */
public record Turned(List<Spot> section, Vec3 middle, int round) {

    public Turned {
        section = List.copyOf(section);
        if (section.size() < 3 || section.stream().anyMatch(s -> s.v() < 0)) {
            throw new IllegalArgumentException("a section, all of it on one side of its axis");
        }
    }

    /** It. */
    public Mesh mesh() {
        final Forming forming = new Forming(middle);
        for (int k = 0; k < section.size(); k++) {
            final Spot a = section.get(k);
            final Spot b = section.get((k + 1) % section.size());
            if (a.v() > 0 || b.v() > 0) {
                band(forming, a, b);
            }
        }
        return forming.formed();
    }

    /** What the edge from {@code a} to {@code b} sweeps. */
    private void band(final Forming forming, final Spot a, final Spot b) {
        final Spot way = a.to(b);
        for (int k = 0; k < round; k++) {
            final Vec3 here = out(k);
            final Vec3 there = out((k + 1) % round);
            final int p = point(forming, a, here, way);
            final int q = point(forming, b, here, way);
            if (b.v() > 0) {
                forming.faced(p, q, point(forming, b, there, way));
            }
            if (a.v() > 0) {
                forming.faced(p, b.v() > 0 ? point(forming, b, there, way) : q, point(forming, a, there, way));
            }
        }
    }

    private int point(final Forming forming, final Spot spot, final Vec3 out, final Spot way) {
        return forming.point(middle.plus(new Vec3(spot.u(), 0, 0)).plus(out.times(spot.v())),
                new Vec3(way.v(), 0, 0).minus(out.times(way.u())));
    }

    private Vec3 out(final int k) {
        final double turn = 2 * Math.PI * k / round;
        return new Vec3(0, Math.sin(turn), Math.cos(turn));
    }
}
