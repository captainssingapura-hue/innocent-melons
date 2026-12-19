package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Eased;
import melons.innocent.road.core.Grade;
import melons.innocent.road.core.Seam;
import melons.innocent.road.spec.Elevation;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Profile;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.standard.Standards;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.TreeMap;
import java.util.function.Function;

/**
 * How high a road is that leaves another or joins it, where the two run as one: from the gate out to the nose, where
 * the ground between them begins, it is one surface with the other, so as high as the other is, every so far and at
 * the nose; and from there on as its own profile takes it. Where nothing more is said of how high it is there than the gate, it is held
 * so; else as said.
 *
 * @param network what the roads are
 * @param standards whose rules say how far apart two roads' edges are at a nose
 * @param lines   the roads laid so far, by name
 */
record Held(Network network, Standards standards, Map<String, Alignment> lines) implements Scalar {

    /** How near a seam a nose is to be at it, in centimetres. */
    private static final double SEAM = 1;
    /** How far apart along the way the two run as one it is held, in centimetres. */
    private static final double EVERY = 2_000;
    /** How many times the length of the change past a nose is found again, from how long it was the time before. */
    private static final int ROUNDS = 3;
    /** How much of the room past a nose, before the road is next said to be so high, the change there may take. */
    private static final double SHARE = 1.0 / 3;

    /** {@code road}, each section's slope stated: from {@code start}, to {@code finish} high, and held at its noses. */
    Road graded(final Road road, final Function<Road, Worked> worked, final Pose start, final OptionalDouble finish) {
        final OptionalDouble from = OptionalDouble.of(start.up());
        final Road graded = new Profile(road).graded(from, finish);
        final List<End.Gate> gates = new ArrayList<>();
        for (final End end : List.of(road.start(), road.finish())) {
            if (end instanceof End.Gate gate && network.fork(gate.piece()).filter(fork -> lines.containsKey(fork
                    .road())).isPresent()) {
                gates.add(gate);
            }
        }
        if (gates.isEmpty() || road.length().isEmpty()) {
            return graded;
        }
        final Worked laid = worked.apply(graded);
        final Alignment line = new Alignment(laid, start);
        final TreeMap<Double, Double> held = new TreeMap<>();
        final List<Nose> noses = new ArrayList<>();
        for (final End.Gate gate : gates) {
            final Fork fork = network.fork(gate.piece()).orElseThrow();
            final Forked forked = new Forked(fork, lines.get(fork.road()), laid);
            final List<Parting.Beside> run = new Parting(forked, line).until(nose(fork));
            final double length = road.length().getAsDouble();
            final double way = forked.leaving() ? 1 : -1;
            final double s = forked.leaving() ? run.getLast().out() : length - run.getLast().out();
            if (run.size() > 1 && run.getLast().apart() >= nose(fork) && free(road, forked.leaving() ? 0 : s,
                    forked.leaving() ? s : length)) {
                run.stream().filter(place -> place.out() > 0 && (place.out() % EVERY == 0 || place == run.getLast()))
                        .forEach(place -> held.put(forked.leaving() ? place.out() : length - place.out(), forked
                                .through().at(place.along()).up()));
                final Parting.Beside before = run.get(run.size() - 2);
                final double up = forked.through().at(run.getLast().along()).up();
                noses.add(new Nose(s, way, up, (up - forked.through().at(before.along()).up()) / (run.getLast().out()
                        - before.out())));
            }
        }
        return held.isEmpty() ? graded : eased(road, worked, from, finish, held, noses);
    }

    /**
     * Where a road and another part, at a nose: so far along the road, which way along it is away from the gate, how
     * high the other is there, and how steeply it goes on, away from the gate.
     */
    private record Nose(double at, double way, double up, double grade) {
    }

    /**
     * {@code road} graded, so high at each place {@code held} says; and past each of {@code noses} going on as steeply
     * as the other road, for as far as the change from that to its own slope is eased before it, so that the change
     * begins at the nose.
     */
    private Road eased(final Road road, final Function<Road, Worked> worked, final OptionalDouble from,
                       final OptionalDouble finish, final TreeMap<Double, Double> held, final List<Nose> noses) {
        final double length = road.length().orElseThrow();
        final double[] half = new double[noses.size()];
        Road graded = road;
        for (int round = 0; round < ROUNDS; round++) {
            final TreeMap<Double, Double> said = new TreeMap<>(held);
            for (int k = 0; k < noses.size(); k++) {
                final Nose nose = noses.get(k);
                final double past = nose.at() + nose.way() * half[k];
                if (half[k] > 0 && past > 0 && past < length && free(road, Math.min(nose.at(), past), Math.max(
                        nose.at(), past))) {
                    said.put(past, nose.up() + nose.grade() * half[k]);
                }
            }
            graded = new Profile(said(road, said)).graded(from, finish);
            final Eased<Grade> slope = worked.apply(graded).slope();
            for (int k = 0; k < noses.size(); k++) {
                final double past = noses.get(k).at() + noses.get(k).way() * half[k];
                half[k] = Math.min(room(road, noses.get(k)) * SHARE, slope.seams().stream().filter(seam -> Math.abs(
                        seam.at() - past) < SEAM).mapToDouble(Seam::length).findFirst().orElse(0) / 2);
            }
        }
        return graded;
    }

    /**
     * How far {@code road} goes on past {@code nose}, away from the gate, before it is next said how high it is, or it
     * ends.
     */
    private double room(final Road road, final Nose nose) {
        final double length = road.length().orElseThrow();
        double room = nose.way() > 0 ? length - nose.at() : nose.at();
        double s = 0;
        for (final Section section : road.sections()) {
            for (final double seam : new double[] {s, s + section.length().or(0.0)}) {
                final boolean said = seam == s ? section.start().stated().isPresent() : section.end().stated()
                        .isPresent();
                final double away = (seam - nose.at()) * nose.way();
                if (said && away > SEAM) {
                    room = Math.min(room, away);
                }
            }
            s += section.length().or(0.0);
        }
        return room;
    }

    /** How far apart the edges are at {@code fork}'s nose: as it says, or the rules of the road it is on. */
    private double nose(final Fork fork) {
        final Road through = network.road(fork.road()).orElseThrow();
        return fork.nose().or(standards.rules(through.asked(), network.over(through)).orElseThrow().room().nose());
    }

    /** Whether nothing is said of how high {@code road} is, or how steep, from {@code one} along it to {@code other}.
     */
    private boolean free(final Road road, final double one, final double other) {
        double s = 0;
        for (final Section section : road.sections()) {
            final double end = s + section.length().or(0.0);
            if (end > one && s < other && (section.slope().stated().isPresent()
                    || s > one && section.start().stated().isPresent()
                    || end < other && section.end().stated().isPresent())) {
                return false;
            }
            s = end;
        }
        return true;
    }

    /** {@code road}, cut where each place in {@code held} is, and said to be so high there. */
    private Road said(final Road road, final TreeMap<Double, Double> held) {
        final List<Section> sections = new ArrayList<>();
        double s = 0;
        for (final Section section : road.sections()) {
            final double end = s + section.length().or(0.0);
            Section rest = section;
            double from = s;
            for (final Map.Entry<Double, Double> place : held.subMap(s - SEAM, true, end + SEAM, true).entrySet()) {
                final Elevation up = new Elevation(place.getValue());
                if (place.getKey() - from <= SEAM) {
                    rest = rest.from(up);
                } else if (end - place.getKey() <= SEAM) {
                    rest = rest.to(up);
                } else {
                    sections.add(cut(rest, place.getKey() - from, true).to(up));
                    rest = cut(rest, end - place.getKey(), false).from(up);
                    from = place.getKey();
                }
            }
            sections.add(rest);
            s = end;
        }
        return road.laid(sections);
    }

    /** So much of {@code section}, from its start or back from its end: how high it is said to be at that end kept. */
    private Section cut(final Section section, final double length, final boolean first) {
        final Section piece = section.then(length);
        final Optional<Elevation> kept = (first ? section.start() : section.end()).stated();
        return kept.map(up -> first ? piece.from(up) : piece.to(up)).orElse(piece);
    }
}
