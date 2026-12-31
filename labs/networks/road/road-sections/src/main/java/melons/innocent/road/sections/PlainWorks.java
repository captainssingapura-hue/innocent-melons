package melons.innocent.road.sections;

import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** What can be told of a section with two ends. */
public final class PlainWorks implements Lengthwise {

    private static final double METRE = 100;

    private final PlainSection spec;
    private final Surfaced top;

    public PlainWorks(final PlainSection spec) {
        this.spec = spec;
        this.top = new Surfaced(spec);
    }

    @Override
    public PlainSection spec() {
        return spec;
    }

    @Override
    public List<Gate> comes() {
        return spec.both().map(both -> List.of(new Gate(Way.MAIN, both.ahead(spec.from())), new Gate(Way.AGAINST, both
                .against(top.out())))).orElse(List.of(new Gate(Way.MAIN, spec.from())));
    }

    @Override
    public List<Gate> goes() {
        return spec.both().map(both -> List.of(new Gate(Way.MAIN, both.ahead(top.out())), new Gate(Way.AGAINST, both
                .against(spec.from())))).orElse(List.of(new Gate(Way.MAIN, top.out())));
    }

    /** The end it goes out by: of a road for both ways, all of it. */
    public End out() {
        return top.out();
    }

    @Override
    public double length(final String comes, final String goes) {
        return length();
    }

    /** How far on it goes, along the edge it is told by. */
    @Override
    public double length() {
        return top.length();
    }

    /**
     * How long the leaning over is that it is a part of, from where that begins to where it has come to rest: as long
     * as itself, unless it begins or ends in the middle of one. Of one that changes the one way from end to end.
     */
    double leaning() {
        final Run run = new Going(spec.from(), spec.line(), spec.along()).run(0, length());
        if (run.going() == 0 && run.ending() == 0) {
            return length();
        }
        // how fast its fall changes is a square of how far along it is, and nothing where the leaning begins and ends
        final double more = 6 * (run.fall().percent() - spec.from().fall().percent()) / length();
        final double square = 3 * (run.going() + run.ending()) - more;
        final double single = more - 4 * run.going() - 2 * run.ending();
        final double under = single * single - 4 * square * run.going();
        return square == 0 || under < 0 ? length() : Math.max(length(), length() * Math.sqrt(under) / Math.abs(square));
    }

    /** Whether it goes round so far that it may come over itself. */
    boolean round() {
        return top.round();
    }

    @Override
    public List<Double> heights(final double x, final double z) {
        return top.heights(x, z);
    }

    /**
     * How its top lies at a place on the map, about so far along it: exactly, and as if it went on beyond its edges
     * and its ends as it does at them. Nothing, too far off for any of it to be abreast.
     */
    public Optional<Lies> lies(final double x, final double z, final double about) {
        return top.lies(x, z, about);
    }

    /**
     * It as sections that each change the one way from end to end, as it is worked out: what a standard has to say of
     * how fast a road may bend or climb otherwise, it says of each of them.
     */
    public List<PlainSection> singly() {
        final List<PlainSection> all = new ArrayList<>();
        End at = spec.from();
        double s = 0;
        for (final Run run : new Going(spec.from(), spec.line(), spec.along()).runs()) {
            final PlainSection one = new PlainSection(spec.name() + ", " + Math.round(s / METRE) + " m along", at, run,
                    spec.along(), spec.lanes());
            all.add(one);
            at = one.works().out(Way.MAIN);
            s += run.length();
        }
        return all;
    }

    /** The highest of its surface there, where it goes over itself. */
    @Override
    public OptionalDouble height(final double x, final double z) {
        return heights(x, z).stream().mapToDouble(Double::doubleValue).max();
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

    /**
     * Its left edge and its right from so far along it to so far, in centimetres, each as high as it is there: at as
     * many places the one as the other, no further apart than {@code apart}.
     */
    public List<List<Pose>> sides(final double apart, final double from, final double to) {
        final List<Pose> along = line(apart, 0, 0, from, to);
        final List<Pose> other = line(apart, spec.from().lanes().width(), spec.lanes().width(), from, to);
        return spec.along() == Side.LEFT ? List.of(along, other) : List.of(other, along);
    }

    /** Its two edges: it is straight across between them. */
    @Override
    public List<List<Pose>> lines(final double apart, final double from, final double to) {
        return sides(apart, from, to);
    }

    @Override
    public List<Way> ways() {
        return spec.both().map(both -> Stream.concat(ways(Way.MAIN, both.ahead()), ways(Way.AGAINST, both.against())))
                .orElseGet(() -> ways(Way.MAIN, spec.lanes())).toList();
    }

    private Stream<Way> ways(final String road, final Lanes lanes) {
        return IntStream.rangeClosed(1, lanes.count()).mapToObj(k -> new Way(road, k, road, k));
    }

    @Override
    public List<Pose> path(final Way way, final double apart) {
        if (spec.both().isEmpty()) {
            return line(apart, in(spec.from().lanes(), way.in()), in(spec.lanes(), way.out()));
        }
        final BothWays both = spec.both().get();
        final boolean back = way.comes().equals(Way.AGAINST);
        final double wide = spec.lanes().width();
        final double first = both.middle(back, back ? way.out() : way.in());
        final double last = both.middle(back, back ? way.in() : way.out());
        final boolean left = spec.along() == Side.LEFT;
        final List<Pose> path = line(apart, left ? first : wide - first, left ? last : wide - last);
        return back ? new Headed(path.reversed()).poses() : path;
    }

    /** How far in from the edge it is told along the middle of a lane is. */
    private double in(final Lanes lanes, final int lane) {
        return spec.along() == Side.LEFT ? lanes.middle(lane) : lanes.width() - lanes.middle(lane);
    }

    private List<Pose> line(final double apart, final double first, final double last) {
        return line(apart, first, last, 0, length());
    }

    private List<Pose> line(final double apart, final double first, final double last, final double from,
                            final double to) {
        final int steps = (int) Math.max(1, Math.ceil((to - from) / apart));
        final List<Pose> line = new ArrayList<>();
        for (int k = 0; k <= steps; k++) {
            final double s = from + (to - from) * k / steps;
            final double in = top.between(s, first, last);
            final Spine.Spot at = top.spot(s, in);
            line.add(new Pose(at.x(), at.z(), top.high(s, in), 0));
        }
        return new Headed(line).poses();
    }
}
