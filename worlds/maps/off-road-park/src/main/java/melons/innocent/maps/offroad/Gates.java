package melons.innocent.maps.offroad;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.works.Course;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.spec.Pose;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;
import java.util.stream.IntStream;

/**
 * The gates of one of the park's tracks as a course: across it, as far from each other all the way round, the first of
 * them where a lap of it begins and ends.
 *
 * @param section the whole track, that comes back to where it began
 * @param datum   what is added to a height of the land to say how high it is over the field, in centimetres
 * @param line    how far along it the first is, in metres
 * @param many    how many there are
 * @param left    how far beyond its left edge each reaches, in metres
 * @param right   and beyond its right one
 */
record Gates(PlainSection section, double datum, double line, int many, double left, double right) implements Scalar {

    private static final double METRE = 100;

    Course course() {
        final PlainWorks works = new PlainWorks(section);
        return new Course(section.name(), IntStream.range(0, many).mapToObj(one -> {
            final double at = line * METRE + one * works.length() / many;
            final List<List<Pose>> lines = works.lines(METRE, at, at + METRE);
            final Spot from = spot(lines.getFirst().getFirst());
            final Spot to = spot(lines.getLast().getFirst());
            final Spot out = to.minus(from).unit().times(METRE);
            return new Course.Gate(from.minus(out.times(left)), to.plus(out.times(right)));
        }).toList());
    }

    private Spot spot(final Pose at) {
        return new Spot(at.x(), at.up() - datum, at.z());
    }
}
