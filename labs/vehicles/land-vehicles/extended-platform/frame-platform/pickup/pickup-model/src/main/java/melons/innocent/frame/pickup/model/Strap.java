package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.model.Punch;
import melons.innocent.frame.model.Skin;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Sheet cut to an outline and bent along one way, as a bracket is: it runs from place to place, flat or round between,
 * reaching at each from {@code low} to {@code high} along the line it is bent about, holes through its flats. One closed
 * skin.
 *
 * @param places what it runs through, in order; two at one place where its edge steps
 * @param line   the way it is bent about, which its reach is along
 * @param thick  how thick the sheet is, in from the places' side
 * @param holes  the holes through it
 */
record Strap(List<Place> places, Vec3 line, double thick, List<Through> holes) {

    /**
     * A place it runs through.
     *
     * @param at   where, on its outside, nought along the line
     * @param out  the way its outside faces there
     * @param low  how far it reaches along the line one way
     * @param high how far it reaches the other
     */
    record Place(Vec3 at, Vec3 out, double low, double high) {
    }

    /**
     * A hole, drawn.
     *
     * @param middle where its middle is, on its outside
     * @param spots  it, drawn about that: {@code u} the way the strap runs, {@code v} along the line
     */
    record Through(Vec3 middle, List<Spot> spots) {
    }

    /** It. */
    Mesh mesh() {
        final Skin skin = new Skin();
        int k = 1;
        while (k < places.size()) {
            final int flat = stretch(k - 1);
            if (flat == k - 1) {
                between(skin, k - 1);
                edges(skin, places.get(k - 1), places.get(k));
                k++;
            } else {
                punched(skin, k - 1, flat, met(k - 1, flat));
                for (int j = k; j <= flat; j++) {
                    edges(skin, places.get(j - 1), places.get(j));
                }
                k = flat + 1;
            }
        }
        final Vec3 first = way(places.getFirst(), places.get(1));
        final Vec3 last = way(places.get(places.size() - 2), places.getLast());
        end(skin, places.getFirst(), first.times(-1));
        end(skin, places.getLast(), last);
        return skin.formed();
    }

    /**
     * The last place of the shortest stretch from place {@code from} that has a hole in it and cuts through none; or
     * {@code from}, if the piece after it has none.
     */
    private int stretch(final int from) {
        int to = from + 1;
        while (to < places.size() && places.get(to).out().minus(places.get(from).out()).length() < 1e-9) {
            final List<Through> met = met(from, to);
            if (met.isEmpty()) {
                return from;
            }
            final double end = along(places.get(from), way(from), to);
            if (met.stream().allMatch(h -> last(h, from) < end - 1e-9)) {
                return to;
            }
            to++;
        }
        return from;
    }

    /** The holes through its flat that begin between place {@code from} and place {@code to}. */
    private List<Through> met(final int from, final int to) {
        final Place a = places.get(from);
        final double end = along(a, way(from), to);
        return holes.stream().filter(h -> {
            final double first = h.middle().minus(a.at()).dot(way(from))
                    + h.spots().stream().mapToDouble(Spot::u).min().orElseThrow();
            return Math.abs(h.middle().minus(a.at()).dot(a.out())) < 1e-6 && first > 0 && first < end;
        }).toList();
    }

    /** How far on from place {@code from} a hole ends. */
    private double last(final Through hole, final int from) {
        return hole.middle().minus(places.get(from).at()).dot(way(from))
                + hole.spots().stream().mapToDouble(Spot::u).max().orElseThrow();
    }

    /** The way it runs on from place {@code from}. */
    private Vec3 way(final int from) {
        return ahead(places.get(from)).unit();
    }

    private void punched(final Skin skin, final int from, final int to, final List<Through> punched) {
        final Place a = places.get(from);
        final Vec3 run = way(from);
        final List<Spot> outline = new ArrayList<>();
        for (int k = from; k <= to; k++) {
            outline.add(new Spot(along(a, run, k), places.get(k).low()));
        }
        stepped(to).forEach(r -> outline.add(new Spot(along(a, run, to), r)));
        for (int k = to; k >= from; k--) {
            outline.add(new Spot(along(a, run, k), places.get(k).high()));
        }
        stepped(from).reversed().forEach(r -> outline.add(new Spot(0, r)));
        final List<List<Spot>> drawn = punched.stream().map(h -> {
            final Vec3 off = h.middle().minus(a.at());
            return h.spots().stream().map(s -> new Spot(off.dot(run) + s.u(), off.dot(line) + s.v())).toList();
        }).toList();
        new Punch(outline, outline, drawn, run, line, s -> on(a, run, s, 0), s -> on(a, run, s, thick)).into(skin);
    }

    /** Where its edge steps to between how low and how high it reaches at place {@code k}. */
    private List<Double> stepped(final int k) {
        final List<Double> all = reaches(k);
        return all.subList(1, all.size() - 1);
    }

    private double along(final Place a, final Vec3 run, final int k) {
        return places.get(k).at().minus(a.at()).dot(run);
    }

    /** Where {@code spot} is on a flat from {@code a}, {@code in} from its outside. */
    private Skin.Corner on(final Place a, final Vec3 run, final Spot spot, final double in) {
        return new Skin.Corner(a.at().plus(run.times(spot.u())).plus(line.times(spot.v())).minus(a.out().times(in)),
                a.out().times(in > 0 ? -1 : 1));
    }

    /** Its two faces between place {@code from} and the next; none where it only steps. */
    private void between(final Skin skin, final int from) {
        final Place a = places.get(from);
        final Place b = places.get(from + 1);
        if (b.at().minus(a.at()).length() > 1e-9) {
            final List<Double> here = reaches(from);
            final List<Double> there = reaches(from + 1);
            for (final double in : new double[] {0, thick}) {
                for (int k = 1; k < here.size(); k++) {
                    skin.three(corner(a, here.get(k - 1), in), corner(a, here.get(k), in), corner(b, b.low(), in));
                }
                for (int k = 1; k < there.size(); k++) {
                    skin.three(corner(b, there.get(k - 1), in), corner(b, there.get(k), in), corner(a, a.high(), in));
                }
            }
        }
    }

    /** From how low to how high it reaches at place {@code k}, and between them where its edge steps to there. */
    private List<Double> reaches(final int k) {
        final Place at = places.get(k);
        return places.subList(Math.max(0, k - 1), Math.min(places.size(), k + 2)).stream()
                .filter(p -> p.at().minus(at.at()).length() < 1e-9).flatMap(p -> Stream.of(p.low(), p.high()))
                .filter(r -> r >= at.low() && r <= at.high()).distinct().sorted().toList();
    }

    /** Its two edges between two places, square to its faces. */
    private void edges(final Skin skin, final Place a, final Place b) {
        final Vec3 run = b.at().minus(a.at());
        final boolean step = run.length() < 1e-9;
        final Vec3 way = step ? a.out().cross(line).unit() : run.unit();
        final double turned = way.dot(ahead(a)) < 0 ? -1 : 1;
        final Vec3 along = step ? way.times(turned) : way;
        edge(skin, a, b, a.low(), b.low(), along.times(b.low() - a.low()).minus(line.times(run.length())));
        edge(skin, a, b, a.high(), b.high(), line.times(run.length()).minus(along.times(b.high() - a.high())));
    }

    /** The way it runs near {@code a}: to the next place that is not at the same one, or from the last. */
    private Vec3 ahead(final Place a) {
        final int from = places.indexOf(a);
        for (int k = from + 1; k < places.size(); k++) {
            if (places.get(k).at().minus(a.at()).length() > 1e-9) {
                return places.get(k).at().minus(a.at());
            }
        }
        return a.at().minus(places.getFirst().at());
    }

    private void edge(final Skin skin, final Place a, final Place b, final double from, final double to,
                      final Vec3 out) {
        if (out.length() > 1e-9) {
            skin.flat(out, corner(a, from, 0).at(), corner(b, to, 0).at(), corner(b, to, thick).at(),
                    corner(a, from, thick).at());
        }
    }

    private void end(final Skin skin, final Place at, final Vec3 out) {
        skin.flat(out, corner(at, at.low(), 0).at(), corner(at, at.high(), 0).at(), corner(at, at.high(), thick).at(),
                corner(at, at.low(), thick).at());
    }

    private Vec3 way(final Place a, final Place b) {
        return b.at().minus(a.at()).unit();
    }

    private Skin.Corner corner(final Place at, final double reach, final double in) {
        return new Skin.Corner(at.at().plus(line.times(reach)).minus(at.out().times(in)),
                at.out().times(in > 0 ? -1 : 1));
    }
}
