package melons.innocent.vehiclelab.forms;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A casing like a snail's round a wheel: a round passage wound about its line, touching all round what is inside it and
 * growing smaller as it goes, what it passes taken from it evenly on the way; and at its large end a straight run out
 * past its side to its mouth.
 *
 * @param inner how far from its line its outside comes
 * @param large how far round its passage is at its large end
 * @param small how far round it is at its small one
 * @param wall  how thick its wall is
 * @param turn  how far round it is wound, in degrees
 * @param lead  how long its straight run is
 * @param mouth its passage at its mouth: how wide out from its line, and how long along it
 * @param steps in how many steps it is wound
 * @param round how many points round its passage is drawn in
 */
public record Volute(double inner, double large, double small, double wall, double turn, double lead, Section mouth,
                     int steps, int round) {

    public Volute {
        if (small <= 0 || large < small || turn <= 0 || turn >= 360) {
            throw new IllegalArgumentException("a passage from " + large + " to " + small + " in " + turn);
        }
    }

    /**
     * It, its line through {@code middle}, its large end {@code start} from there, wound on from there the way
     * {@code on} runs: so its mouth is back the other way.
     */
    public Mesh mesh(final Vec3 middle, final Vec3 start, final Vec3 on) {
        final Vec3 line = start.cross(on).unit();
        final List<Duct.Station> stations = new ArrayList<>();
        stations.add(new Duct.Station(mouth(middle, start, on), start, line.times(-1), mouth, wall));
        for (int i = 0; i <= steps; i++) {
            final double share = (double) i / steps;
            final double a = Math.toRadians(turn) * share;
            final Vec3 out = start.times(Math.cos(a)).plus(on.times(Math.sin(a)));
            stations.add(new Duct.Station(middle.plus(out.times(out(share))), out, line.times(-1),
                    new Section(2 * passage(share)), wall));
        }
        return new Duct(stations, round).mesh();
    }

    /** The middle of its mouth, so placed. */
    public Vec3 mouth(final Vec3 middle, final Vec3 start, final Vec3 on) {
        return middle.plus(start.times(out(0))).minus(on.times(lead));
    }

    /** How far from its line the middle of its passage is, {@code share} of the way round. */
    public double out(final double share) {
        return inner + wall + passage(share);
    }

    /** How far round its passage is there: as large as lets through what is left. */
    private double passage(final double share) {
        return Math.sqrt(large * large + (small * small - large * large) * share);
    }
}
