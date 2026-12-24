package melons.innocent.extended.pipes;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Swept;

import java.util.ArrayList;
import java.util.List;

/**
 * A closed vessel, hollow: a tank or a silencer. Its outside changes along its course as its sections say; its wall is
 * as thick all round.
 *
 * @param course   the line its middle follows
 * @param sections its outside's section at each point of its course
 * @param wall     how thick its wall is
 * @param round    how many points round it is drawn in
 */
public record Vessel(Course course, List<Section> sections, double wall, int round) {

    /** It: its outside, and its inside facing in. */
    public Mesh mesh() {
        final Mesh outside = new Swept(course, sections, round).mesh();
        final Mesh inside = inside();
        final List<Vec3> points = new ArrayList<>(outside.points());
        final List<Vec3> facings = new ArrayList<>(outside.facings());
        final List<Integer> corners = new ArrayList<>(outside.corners());
        final int from = points.size();
        points.addAll(inside.points());
        inside.facings().forEach(f -> facings.add(f.times(-1)));
        inside.corners().reversed().forEach(c -> corners.add(from + c));
        return new Mesh(points, facings, corners);
    }

    /** What it holds, as a body. */
    public Mesh inside() {
        final List<Vec3> through = new ArrayList<>(course.through());
        final Vec3 first = through.get(1).minus(through.getFirst()).unit();
        final Vec3 last = through.getLast().minus(through.get(through.size() - 2)).unit();
        through.set(0, through.getFirst().plus(first.times(wall)));
        through.set(through.size() - 1, through.getLast().minus(last.times(wall)));
        return new Swept(new Course(through, course.steps()), sections.stream().map(s -> new Section(
                s.wide() - 2 * wall, s.high() - 2 * wall, s.round())).toList(), round).mesh();
    }
}
