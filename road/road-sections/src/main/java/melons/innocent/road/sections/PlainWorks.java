package melons.innocent.road.sections;

import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.stream.IntStream;

/** What can be told of a section with two ends. */
public final class PlainWorks implements Works {

    private static final double HAIR = 1e-3;

    private final PlainSection spec;
    private final Through through;
    private final End out;

    public PlainWorks(final PlainSection spec) {
        this.spec = spec;
        this.through = new Through(spec.from(), spec.run(), spec.along() == Side.LEFT ? Side.RIGHT : Side.LEFT);
        this.out = through.end(spec.lanes());
    }

    @Override
    public PlainSection spec() {
        return spec;
    }

    @Override
    public List<Gate> comes() {
        return List.of(new Gate(Way.MAIN, spec.from()));
    }

    @Override
    public List<Gate> goes() {
        return List.of(new Gate(Way.MAIN, out));
    }

    /** The end it goes out by. */
    public End out() {
        return out;
    }

    @Override
    public double length(final String comes, final String goes) {
        return length();
    }

    /** How far on it goes, along the edge it is told by. */
    public double length() {
        return spec.run().length();
    }

    @Override
    public OptionalDouble height(final double x, final double z) {
        final Spine.Told told = through.spine().told(x, z);
        return told.along() < -HAIR || told.along() > length() + HAIR || told.in() < -HAIR || told.in() > between(
                told.along(), spec.from().lanes().width(), spec.lanes().width()) + HAIR ? OptionalDouble.empty()
                : OptionalDouble.of(through.high(told.along(), told.in()));
    }

    @Override
    public List<Pose> outline(final double apart) {
        final List<List<Pose>> sides = sides(apart);
        final List<Pose> round = new ArrayList<>(sides.getFirst());
        round.addAll(sides.getLast().reversed());
        return List.copyOf(round);
    }

    @Override
    public List<List<Pose>> sides(final double apart) {
        final List<Pose> along = line(apart, 0, 0);
        final List<Pose> other = line(apart, spec.from().lanes().width(), spec.lanes().width());
        return spec.along() == Side.LEFT ? List.of(along, other) : List.of(other, along);
    }

    @Override
    public List<Way> ways() {
        return IntStream.rangeClosed(1, spec.lanes().count()).mapToObj(k -> new Way(Way.MAIN, k, Way.MAIN, k))
                .toList();
    }

    @Override
    public List<Pose> path(final Way way, final double apart) {
        return line(apart, in(spec.from().lanes(), way.in()), in(spec.lanes(), way.out()));
    }

    /** How far in from the edge it is told along the middle of a lane is. */
    private double in(final Lanes lanes, final int lane) {
        return spec.along() == Side.LEFT ? lanes.middle(lane) : lanes.width() - lanes.middle(lane);
    }

    private List<Pose> line(final double apart, final double first, final double last) {
        final int steps = (int) Math.max(1, Math.ceil(length() / apart));
        final List<Pose> line = new ArrayList<>();
        for (int k = 0; k <= steps; k++) {
            final double s = length() * k / steps;
            final double in = between(s, first, last);
            final Spine.Spot at = through.spine().at(s, in);
            line.add(new Pose(at.x(), at.z(), through.high(s, in), 0));
        }
        return line;
    }

    private double between(final double s, final double first, final double last) {
        return first + (last - first) * through.eased(s);
    }
}
