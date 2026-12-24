package melons.innocent.extended.driveline;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * A form turned about a line, as on a lathe: its outline drawn once, along the line and out from it, and swept all the
 * way round. Its outline goes round what is solid, so a hollow casing is drawn outside and in.
 *
 * @param from    where along the line is nought
 * @param way     the way it runs
 * @param outline its outline, each place so far along and so far out, more than nought; either way round
 * @param round   how many flat sides it is round in
 */
public record Lathed(Vec3 from, Vec3 way, List<Spot> outline, int round) {

    public Lathed {
        way = way.unit();
        outline = List.copyOf(outline);
        if (outline.size() < 3 || outline.stream().anyMatch(s -> s.v() <= 0)) {
            throw new IllegalArgumentException("an outline off the line it is turned about: " + outline);
        }
    }

    /** It. */
    public Mesh mesh() {
        final Forming forming = new Forming(from);
        final Vec3 any = Math.abs(way.y()) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0);
        final Vec3 a = way.cross(any).unit();
        final Vec3 b = way.cross(a).unit();
        final double out = Math.signum(area());
        for (int i = 0; i < outline.size(); i++) {
            final Spot here = outline.get(i);
            final Spot next = outline.get((i + 1) % outline.size());
            final double long1 = Math.hypot(next.u() - here.u(), next.v() - here.v());
            final double along = out * (next.v() - here.v()) / long1;
            final double off = -out * (next.u() - here.u()) / long1;
            for (int k = 0; k < round; k++) {
                final Vec3 p = turned(a, b, k);
                final Vec3 q = turned(a, b, k + 1);
                final int one = forming.point(at(here, p), way.times(along).plus(p.times(off)));
                final int two = forming.point(at(here, q), way.times(along).plus(q.times(off)));
                final int three = forming.point(at(next, q), way.times(along).plus(q.times(off)));
                final int four = forming.point(at(next, p), way.times(along).plus(p.times(off)));
                forming.faced(one, two, three);
                forming.faced(one, three, four);
            }
        }
        return forming.formed();
    }

    private Vec3 at(final Spot spot, final Vec3 out) {
        return from.plus(way.times(spot.u())).plus(out.times(spot.v()));
    }

    private Vec3 turned(final Vec3 a, final Vec3 b, final int k) {
        final double turn = 2 * Math.PI * (k % round) / round;
        return a.times(Math.cos(turn)).plus(b.times(Math.sin(turn)));
    }

    /** Twice what its outline goes round: more than nought drawn one way, less the other. */
    private double area() {
        double sum = 0;
        for (int i = 0; i < outline.size(); i++) {
            final Spot p = outline.get(i);
            final Spot q = outline.get((i + 1) % outline.size());
            sum += p.u() * q.v() - q.u() * p.v();
        }
        return sum;
    }
}
