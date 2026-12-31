package melons.innocent.road.tracing;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;
import java.util.stream.IntStream;

/**
 * A road that comes round to where it began, told by how sharply it bends at so many places along it: from each to the
 * next its bend changes evenly. So a straight is two places with no bend, an arc two that bend alike, and what goes
 * from the one to the other is eased. In centimetres, and one over centimetres to the right.
 *
 * @param x       where it begins, across the map
 * @param z       and along it
 * @param heading which way it heads there, in radians
 * @param anchors the places, the first where it begins; after the last it comes to that again
 */
public record Loop(double x, double z, double heading, List<Anchor> anchors) implements Scalar {

    /**
     * A place along it.
     *
     * @param bend   how sharply it bends there
     * @param length how far it is from there to the next
     */
    public record Anchor(double bend, double length) implements Scalar {
    }

    public Loop {
        anchors = List.copyOf(anchors);
        if (anchors.size() < 2 || anchors.stream().anyMatch(one -> !(one.length() > 0))) {
            throw new IllegalArgumentException("a road round has places some way apart: " + anchors);
        }
    }

    /** How long it is, all the way round. */
    public double length() {
        return anchors.stream().mapToDouble(Anchor::length).sum();
    }

    /** Where it is at so many places evenly along it, the first where it begins. */
    public List<At> places(final int many) {
        final Walked walked = new Walked(this);
        return IntStream.range(0, many).mapToObj(k -> walked.at(k * length() / many)).toList();
    }

    /** Where it has come to after going all the way round: where it began, or as near that as it comes. */
    public At round() {
        final Walked walked = new Walked(this);
        return walked.at(walked.steps());
    }

    double bend(final int k) {
        return anchors.get(k % anchors.size()).bend();
    }

    /** A place on it, for each so far along: how far, where, which way, and how sharply it bends. */
    public record At(double along, double x, double z, double heading, double bend) implements Scalar {

        /** How far {@code x} and {@code z} are to the right of the road here. */
        double aside(final double other, final double further) {
            return (other - x) * Math.cos(heading) - (further - z) * Math.sin(heading);
        }

        /** And how far on. */
        double on(final double other, final double further) {
            return (other - x) * Math.sin(heading) + (further - z) * Math.cos(heading);
        }
    }
}
