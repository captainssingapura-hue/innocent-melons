package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

import java.util.ArrayList;
import java.util.List;

/**
 * A piece of a film flown by what carries its camera, from its first moment to its last: sent where it is to be, and
 * getting there as what has weight does. It leans before it goes, goes wide where it is turned hard, and is left behind
 * by what is faster than it. It begins where it is to be and as fast as it can be going there. Worked out once; the
 * same each time for the same run.
 */
public final class Flight {

    private static final double METRE = 100;
    private static final double OVER = 100;
    /** How much of its pull goes up and down. */
    private static final double UPWARD = 0.7;

    private final Shot shot;
    private final Operator operator;
    private final List<Vec3> places = new ArrayList<>();
    private final List<Vec3> speeds = new ArrayList<>();
    private final double raised;
    private double behind;
    private double when;

    /** {@code shot} flown until {@code until} seconds, what it is of going as {@code trace} says over the land. */
    Flight(final Shot shot, final double until, final Trace trace, final Lie land) {
        this.shot = shot;
        final Weight weight = shot.weight();
        this.operator = new Operator(shot, trace, weight);
        final Course course = new Course(shot, until, trace, land, weight);
        this.raised = course.raised();
        final double floor = weight.over() * METRE / 2;
        Vec3 at = course.at(0);
        Vec3 speed = held(course.speed(0), weight.fastest() * METRE, weight.climbs() * METRE);
        Vec3 pull = new Vec3(0, 0, 0);
        for (int step = 0; step < course.steps(); step++) {
            places.add(at);
            speeds.add(speed);
            final Vec3 off = course.at(step).minus(at);
            if (off.length() > behind) {
                behind = off.length();
                when = shot.start() + step * Course.APART;
            }
            pull = pull.plus(pulled(weight, off, course.speed(step), speed).minus(pull).times(Course.APART / weight
                    .leans()));
            speed = held(speed.plus(pull.times(Course.APART)), weight.fastest() * METRE, weight.climbs() * METRE);
            at = at.plus(speed.times(Course.APART));
            final double least = land.tops().applyAsDouble(at.plus(new Vec3(0, OVER, 0))) + floor;
            if (at.y() < least) {
                at = new Vec3(at.x(), least, at.z());
                speed = new Vec3(speed.x(), Math.max(0, speed.y()), speed.z());
            }
        }
    }

    /** How it is pulled where it is {@code off} from where it is to be, which goes at {@code wanted}. */
    private Vec3 pulled(final Weight weight, final Vec3 off, final Vec3 wanted, final Vec3 speed) {
        final double pulls = weight.pulls() * METRE;
        final double far = off.length();
        // no faster towards it than it can stop from
        final double nearing = Math.min(far * weight.minds() / 2, Math.sqrt(pulls * far));
        final Vec3 asked = held(far > 0 ? wanted.plus(off.times(nearing / far)) : wanted, weight.fastest() * METRE,
                weight.climbs() * METRE);
        return held(asked.minus(speed).times(2 * weight.minds()), pulls, pulls * UPWARD);
    }

    /** {@code way} no more than {@code level} over the ground, and than {@code upward} up or down. */
    private Vec3 held(final Vec3 way, final double level, final double upward) {
        final double over = Math.hypot(way.x(), way.z());
        final double share = over > level ? level / over : 1;
        return new Vec3(way.x() * share, Math.clamp(way.y(), -upward, upward), way.z() * share);
    }

    /** Where it is {@code at} seconds of the film on, in centimetres. */
    public Vec3 eye(final double at) {
        final double on = Math.clamp((at - shot.start()) / Course.APART, 0, places.size() - 1.0);
        final int from = Math.min((int) on, places.size() - 2);
        return new Bend(places.get(from), speeds.get(from), places.get(from + 1), speeds.get(from + 1), Course.APART)
                .at(on - from);
    }

    /** What it sees then, what the film is of being {@code middle}. */
    Camera camera(final double at, final Vec3 middle) {
        return operator.camera(at, eye(at), middle);
    }

    /** How far from where it is to be it ever is, in metres. */
    public double behind() {
        return behind / METRE;
    }

    /** How much higher than it was put it goes to be clear of the land and its trees, at the most, in metres. */
    public double raised() {
        return raised / METRE;
    }

    /** When it is furthest from where it is to be, in seconds of the film. */
    public double when() {
        return when;
    }
}
