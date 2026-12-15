package melons.innocent.singapore.making;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Design;
import melons.innocent.road.core.RunOff;
import melons.innocent.road.core.Spiral;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Stretch;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.Settling;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.tracing.Easing;
import melons.innocent.road.tracing.Trace;
import melons.innocent.road.tracing.Traced;
import melons.innocent.road.tracing.Tracer;
import melons.innocent.singapore.roads.Carriageways;
import melons.innocent.singapore.roads.Mapped;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * Makes a chain of the map's stretches into a road as it could have been asked for: its class from how fast it may be
 * driven, its line traced within a metre and a half where that can be, its lanes as many as the map says along it.
 */
record Laying() implements StatelessFunctionalObject {

    private static final double WITHIN = 150;
    /** How sharply a slip road's line may turn at the first place after it leaves another, or it starts from there. */
    private static final double KINK = Math.toRadians(4);

    /**
     * {@code chain} laid, its ends at {@code start} and {@code finish}, its first place or its last only where it
     * touches another road going through if {@code leaves} or {@code joins}.
     */
    Mapped laid(final Chain chain, final End start, final End finish, final boolean leaves, final boolean joins) {
        final Carriageways carriageways = new Carriageways();
        final int most = chain.mostLanes();
        final CommonRoad asked = asked(chain);
        final double before = trimmed(chain, leaves, true);
        final Trace real = real(chain, leaves, joins).beside(carriageways.beside(chain.mostly(Way::lanes)));
        final Traced traced = new Tracer(easing(new CommonStandard().rules(asked), carriageways.wide(most) * 2),
                WITHIN).traced(real);
        final double length = Math.floor(traced.pieces().stream().mapToDouble(Traced.Piece::length).sum()) - 1;
        final double scale = length / real.length();
        final List<Stretch> carried = new ArrayList<>();
        double at = -before;
        for (final Way way : chain.ways()) {
            final double from = Math.clamp(at * scale, 0, length);
            at += way.length();
            final double to = Math.clamp(at * scale, 0, length);
            if (!way.carried().isEmpty() && to - from > 1) {
                carried.add(new Stretch(from, to, way.carried().equals("tunnel") ? new Carrier.Tunnel()
                        : new Carrier.Bridge()));
            }
        }
        return new Mapped(new Road(chain.name(), asked, new Given.Derived<>(), new Given.Derived<>(),
                carriageways.strips(most), start instanceof End.Gate ? start : new End.Placed(traced.start()), finish,
                sections(chain, traced, scale, before, most), List.of(), joined(carried)), traced.start(), real);
    }

    /** The class of road nearest what it may be driven at, and for an expressway never a slower. */
    private CommonRoad asked(final Chain chain) {
        final double limit = chain.mostly(Way::limit);
        if (chain.main()) {
            return new CommonRoad.Expressway(limit > 80 ? CommonRoad.Expressway.Speed.KMH_100
                    : CommonRoad.Expressway.Speed.KMH_80);
        }
        return new CommonRoad.Slip(limit >= 60 ? CommonRoad.Slip.Speed.KMH_60 : limit > 0 && limit <= 30
                ? CommonRoad.Slip.Speed.KMH_30 : CommonRoad.Slip.Speed.KMH_40);
    }

    /** How long a change of bend takes, as the road will be eased: its spiral's length, or its banking's. */
    private Easing easing(final Rules rules, final double twiceWide) {
        final Settling settling = new Settling(rules);
        final Design design = new Design(rules.motion().speed(), twiceWide);
        return (one, other) -> {
            if (one == other) {
                return 0;
            }
            final double spiral = new Spiral(new Curvature(Math.min(one, other)), new Curvature(Math.max(one, other)))
                    .length(design);
            final double before = settling.carriageway(true, one);
            final double after = settling.carriageway(true, other);
            return before == after ? spiral : Math.max(spiral, new RunOff(new Crossfall(Math.min(before, after)),
                    new Crossfall(Math.max(before, after))).length(design));
        };
    }

    /** Its places, but one at an end where it only touches the road it leaves or joins. */
    private Trace real(final Chain chain, final boolean leaves, final boolean joins) {
        final List<Trace.Place> places = new ArrayList<>(chain.places());
        if (trimmed(chain, leaves, true) > 0) {
            places.removeFirst();
        }
        if (trimmed(chain, joins, false) > 0) {
            places.removeLast();
        }
        return new Trace(places);
    }

    /** How long its first chord or its last is, if it is to be left out; nothing if it is not. */
    private double trimmed(final Chain chain, final boolean touches, final boolean starting) {
        final Trace trace = new Trace(chain.places());
        final double[] headings = trace.headings();
        final int n = headings.length;
        if (!touches || chain.main() || n < 4) {
            return 0;
        }
        final double turn = starting ? headings[1] - headings[0] : headings[n - 1] - headings[n - 2];
        final double[] stations = trace.stations();
        return Math.abs(turn) < KINK ? 0 : starting ? stations[1] : stations[n] - stations[n - 1];
    }

    /** Its sections: a new one wherever its bend changes or its lanes do. */
    private List<Section> sections(final Chain chain, final Traced traced, final double scale, final double before,
                                   final int most) {
        final double length = traced.pieces().stream().mapToDouble(Traced.Piece::length).sum();
        final TreeSet<Double> cuts = new TreeSet<>(List.of(0.0, length));
        double end = 0;
        for (final Traced.Piece piece : traced.pieces()) {
            end = Math.min(length, end + piece.length());
            cuts.add(end);
        }
        double at = -before;
        for (final Way way : chain.ways()) {
            at += way.length();
            final double cut = at * scale;
            if (cut > 1 && cut < length - 1 && Math.abs(cuts.floor(cut) - cut) > 1
                    && Math.abs(cuts.ceiling(cut) - cut) > 1) {
                cuts.add(cut);
            }
        }
        final List<Section> sections = new ArrayList<>();
        double from = 0;
        for (final double to : cuts.tailSet(0.0, false)) {
            final double middle = (from + to) / 2;
            final Section section = new Section(to - from, new Carriageways().laid(lanes(chain, middle / scale
                    + before), most)).bending(piece(traced, middle).bend());
            if (!sections.isEmpty() && sections.getLast().carriesOn(section)) {
                sections.add(section.then(sections.removeLast().length().or(0.0) + to - from));
            } else {
                sections.add(section);
            }
            from = to;
        }
        return sections;
    }

    private int lanes(final Chain chain, final double at) {
        double end = 0;
        for (final Way way : chain.ways()) {
            end += way.length();
            if (at < end) {
                return way.lanes();
            }
        }
        return chain.ways().getLast().lanes();
    }

    private Traced.Piece piece(final Traced traced, final double at) {
        double end = 0;
        for (final Traced.Piece piece : traced.pieces()) {
            end += piece.length();
            if (at < end) {
                return piece;
            }
        }
        return traced.pieces().getLast();
    }

    /** Stretches carried alike, one after another, made one. */
    private List<Stretch> joined(final List<Stretch> carried) {
        final List<Stretch> joined = new ArrayList<>();
        for (final Stretch stretch : carried) {
            final Stretch last = joined.isEmpty() ? null : joined.getLast();
            if (last != null && last.carrier().equals(stretch.carrier()) && stretch.from() - last.to() < 1) {
                joined.set(joined.size() - 1, new Stretch(last.from(), stretch.to(), last.carrier()));
            } else {
                joined.add(stretch);
            }
        }
        return joined;
    }
}
