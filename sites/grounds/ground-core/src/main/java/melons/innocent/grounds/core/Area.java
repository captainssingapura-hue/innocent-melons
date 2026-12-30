package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A piece of surface of any outline, where nothing goes along it one way: a place where roads meet, a square. It is
 * told by its edge all the way round, each corner as high as it is there, and is flat from corner to corner between.
 *
 * @param round its corners, one after another, the last not the first again
 */
public record Area(List<Spot> round) implements Scalar, Begun {

    /** A corner nearer than this to the line between those beside it is none, in centimetres. */
    private static final double HAIR = 1e-3;

    public Area {
        final double twice = new Clip().twice(round);
        if (round.size() < 3 || !new Clip().any(round)) {
            throw new IllegalArgumentException("an area that takes up nothing: " + round);
        }
        // all go round the one way, so that which side of an edge is out need not be asked
        round = List.copyOf(twice > 0 ? round : round.reversed());
    }

    @Override
    public Spot begins() {
        return round.getFirst();
    }

    /** The same with as few corners as it can have and be nowhere further than {@code near} from what it was. */
    public Area simpler(final double near) {
        // from a corner that is surely one: the furthest from the first
        int far = 0;
        for (int k = 1; k < round.size(); k++) {
            far = level(round.get(k), round.getFirst()) > level(round.get(far), round.getFirst()) ? k : far;
        }
        final List<Spot> turned = new ArrayList<>(round.subList(far, round.size()));
        turned.addAll(round.subList(0, far));
        int across = 0;
        for (int k = 1; k < turned.size(); k++) {
            across = level(turned.get(k), turned.getFirst()) > level(turned.get(across), turned.getFirst()) ? k
                    : across;
        }
        turned.add(turned.getFirst());
        final List<Spot> kept = new ArrayList<>();
        kept(turned.subList(0, across + 1), near, kept);
        kept(turned.subList(across, turned.size()), near, kept);
        return new Area(kept);
    }

    /** Of a line all but its last place, where that is needed for it to be so near to what it was. */
    private void kept(final List<Spot> line, final double near, final List<Spot> kept) {
        int worst = 0;
        double most = near;
        for (int k = 1; k + 1 < line.size(); k++) {
            final double off = off(line.get(k), line.getFirst(), line.getLast());
            if (off > most) {
                most = off;
                worst = k;
            }
        }
        if (worst == 0) {
            kept.add(line.getFirst());
            return;
        }
        kept(line.subList(0, worst + 1), near, kept);
        kept(line.subList(worst, line.size()), near, kept);
    }

    private double level(final Spot one, final Spot other) {
        return Math.hypot(one.across() - other.across(), one.along() - other.along());
    }

    /** How far a spot is from the line between two others. */
    private double off(final Spot spot, final Spot from, final Spot to) {
        final Spot way = to.minus(from);
        final double share = way.dot(way) == 0 ? 0 : Math.clamp(spot.minus(from).dot(way) / way.dot(way), 0, 1);
        return spot.minus(from.plus(way.times(share))).length();
    }

    /** It as flat pieces of three corners each, beside each other. */
    public List<Flat> flats() {
        final List<Spot> left = new ArrayList<>(round);
        final List<Flat> flats = new ArrayList<>();
        while (left.size() > 3) {
            int best = -1;
            double least = Double.POSITIVE_INFINITY;
            for (int k = 0; k < left.size(); k++) {
                final double apart = level(left.get(before(left, k)), left.get(after(left, k)));
                if (apart < least && ear(left, k)) {
                    best = k;
                    least = apart;
                }
            }
            if (best < 0) {
                throw crossed();
            }
            final List<Spot> ear = List.of(left.get(before(left, best)), left.get(best), left.get(after(left, best)));
            if (turns(ear.get(0), ear.get(1), ear.get(2)) > HAIR) {
                flats.add(new Flat(ear));
            }
            left.remove(best);
        }
        if (turns(left.get(0), left.get(1), left.get(2)) < -HAIR) {
            throw crossed();
        }
        flats.add(new Flat(left));
        return flats;
    }

    private IllegalStateException crossed() {
        return new IllegalStateException("an area whose edge goes over itself: " + round);
    }

    private int before(final List<Spot> of, final int k) {
        return (k + of.size() - 1) % of.size();
    }

    private int after(final List<Spot> of, final int k) {
        return (k + 1) % of.size();
    }

    /** Whether the corner can be cut off: it goes out, or not at all, and no other corner is in what is cut. */
    private boolean ear(final List<Spot> of, final int k) {
        final Spot one = of.get(before(of, k));
        final Spot here = of.get(k);
        final Spot next = of.get(after(of, k));
        if (turns(one, here, next) < 0) {
            return false;
        }
        for (final Spot other : of) {
            if (other != one && other != here && other != next && turns(one, here, other) > -HAIR && turns(here, next,
                    other) > -HAIR && turns(next, one, other) > -HAIR) {
                return false;
            }
        }
        return true;
    }

    /** Which way one turns at {@code b} going on to {@code c}, and how much room that takes up, twice. */
    private double turns(final Spot a, final Spot b, final Spot c) {
        return (b.across() - a.across()) * (c.along() - a.along()) - (b.along() - a.along()) * (c.across() - a
                .across());
    }

    /** The same from {@code corner}. */
    public Area from(final Spot corner) {
        return new Area(round.stream().map(one -> one.minus(corner)).toList());
    }

    /** The same so much higher. */
    public Area raised(final double by) {
        return from(new Spot(0, -by, 0));
    }

    /** It with so much more all round it, as high there as its edge is. */
    public Area wider(final double by) {
        return new Area(edge(new Slant(0, by)));
    }

    /** Where a side ends that goes out from all round it so, a corner to each of its own. */
    public List<Spot> edge(final Slant slant) {
        final List<Spot> edge = new ArrayList<>();
        for (int k = 0; k < round.size(); k++) {
            // square to both the edges that meet there
            final Spot one = outward(round.get(before(round, k)), round.get(k));
            final Spot next = outward(round.get(k), round.get(after(round, k)));
            final Spot both = one.plus(next).times(slant.out() / (1 + one.dot(next)));
            edge.add(round.get(k).plus(new Spot(both.across(), slant.rise() * slant.out(), both.along())));
        }
        return edge;
    }

    private Spot outward(final Spot from, final Spot to) {
        return new Spot(to.along() - from.along(), 0, from.across() - to.across()).unit();
    }

    /** It with a side that goes out from all round it so: its own flat pieces each by itself, and each edge's two. */
    public List<List<Flat>> sided(final Slant slant) {
        final List<List<Flat>> sided = new ArrayList<>(flats().stream().map(List::of).toList());
        sided.addAll(sides(slant));
        return sided;
    }

    /** That side alone: each edge's two flat pieces. */
    public List<List<Flat>> sides(final Slant slant) {
        final List<Spot> edge = edge(slant);
        final List<List<Flat>> sides = new ArrayList<>();
        for (int k = 0; k < round.size(); k++) {
            final int next = after(round, k);
            sides.add(List.of(new Flat(List.of(round.get(k), round.get(next), edge.get(next))), new Flat(List.of(round
                    .get(k), edge.get(next), edge.get(k)))));
        }
        return sides;
    }
}
