package melons.innocent.road.survey;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Forked;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.standard.Rules;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Draws the roads of a network again some way aside of where they are, where that is wanted: each goes over to there by
 * a bend one way and then the other, runs beside where it ran, and comes back, exactly, so that all of it that is not
 * wanted elsewhere is where it was. A road that leaves another begins where that one has come to be, and one that joins
 * another comes out on its lanes, whether it did before or not. Its lanes, its forks, what it crosses and what carries
 * it are at the places they were at. What comes of it is a specification like any other.
 */
public final class Redrawing {

    /** How near where it was a road begins and ends to be left as it is, in centimetres and degrees. */
    private static final double NEAR = 1;
    private static final double TURNED = 1e-3;

    /** How far to its left a road is wanted to be moved. */
    @FunctionalInterface
    public interface Aside {

        double of(String road, double s);
    }

    private final Layout layout;
    private final Aside aside;
    private final Map<String, Made> last;
    private final Map<String, Made> made = new HashMap<>();
    private final Map<String, Drawn> drawn = new HashMap<>();
    private final Map<String, Alignment> lines = new HashMap<>();
    private final List<String> unmet = new ArrayList<>();

    /** What a road is to be drawn through, and from where to where if it is at others; and it drawn so. */
    private record Made(List<Pin> pins, Optional<Pose> begins, Optional<Pose> finish, Through through) {
    }

    public Redrawing(final Layout layout, final Aside aside) {
        this(layout, aside, Map.of());
    }

    /** Those roads that were to be drawn no otherwise in the {@code last} are as they are there. */
    private Redrawing(final Layout layout, final Aside aside, final Map<String, Made> last) {
        this.layout = layout;
        this.aside = aside;
        this.last = last;
        final List<Road> waiting = new ArrayList<>(layout.network().roads());
        while (!waiting.isEmpty()) {
            // those that wait on nothing, all at once; or one that has only its far end to wait for
            final List<Road> ready = waiting.stream().filter(road -> known(road.start()) && known(road.finish()))
                    .toList();
            final List<Road> next = !ready.isEmpty() ? ready : List.of(waiting.stream().filter(road ->
                    known(road.start())).findFirst().orElseThrow());
            final List<Made> now = next.parallelStream().map(this::made).toList();
            for (int k = 0; k < next.size(); k++) {
                final String name = next.get(k).name();
                final Through through = now.get(k).through();
                made.put(name, now.get(k));
                drawn.put(name, through.drawn());
                lines.put(name, through.drawn().line());
                if (through.off() > NEAR) {
                    unmet.add(String.format("%s by %.1f cm", name, through.off()));
                }
            }
            waiting.removeAll(next);
        }
    }

    /** The roads drawn once more from where they were, as far {@code aside} now as that says. */
    Redrawing again(final Aside aside) {
        return new Redrawing(layout, aside, made);
    }

    /** The network, its roads drawn again. */
    public Network network() {
        final Network was = layout.network();
        return new Network(was.governed(), was.roads().stream().map(road -> drawn.get(road.name()).road()).toList(),
                was.junctions(), was.forks().stream().map(this::moved).toList(), was.separations().stream()
                .map(over -> over.near().stated().isEmpty() ? over : new Separation(over.name(), over.upper(),
                        over.lower(), new Given.Stated<>(drawn.get(over.upper()).of(over.near().or(0.0))),
                        over.bridge())).toList(), was.landmarks());
    }

    /** How far along {@code road} as it was what is {@code s} along it drawn again is. */
    public double was(final String road, final double s) {
        return drawn.get(road).was(s);
    }

    /** Each road that could not be brought to where it was to be, and how far off it came. */
    public List<String> unmet() {
        return List.copyOf(unmet);
    }

    private boolean known(final End end) {
        return !(end instanceof End.Gate gate) || layout.network().junction(gate.piece()).isPresent()
                || layout.network().fork(gate.piece()).map(Fork::road).filter(lines::containsKey).isPresent();
    }

    private Fork moved(final Fork fork) {
        return new Fork(fork.name(), fork.road(), drawn.get(fork.road()).of(fork.at()), fork.side(), fork.nose());
    }

    /**
     * Where an end of a road is by what it is at, if it is at anything: a road, as that was, if it is not drawn yet; or
     * a junction, which stays where it is.
     */
    private Optional<Pose> gate(final End end, final Alignment was) {
        return end instanceof End.Gate gate ? layout.network().fork(gate.piece()).map(fork -> new Forked(known(end)
                ? moved(fork) : fork, lines.getOrDefault(fork.road(), layout.lines().get(fork.road())), was.road())
                .gate()).or(() -> layout.network().junction(gate.piece()).flatMap(junction -> junction.mouth(gate
                        .gate()).map(junction::pose)).map(at -> end.equals(was.road().road().start()) ? at
                                : new Pose(at.x(), at.z(), at.up(), at.heading() + 180))) : Optional.empty();
    }

    private Made made(final Road road) {
        final Alignment was = layout.lines().get(road.name());
        final double length = was.road().length();
        final Rules rules = layout.standards().rules(road.asked(), layout.network().over(road)).orElseThrow();
        final Pins pinning = new Pins(rules.motion().speed());
        final Optional<Pose> begins = gate(road.start(), was);
        final List<Pin> pins = new ArrayList<>(pinning.of(length, s -> aside.of(road.name(), s)));
        // one that goes round is to come back to wherever it begins now
        final Optional<Pose> finish = road.finish() instanceof End.Round ? Optional.of(begins.orElse(pins.getFirst()
                .beside(was.start()))) : gate(road.finish(), was);
        begins.ifPresent(at -> ended(pins, 0, pin(at, was, 0), pinning));
        finish.ifPresent(at -> ended(pins, length, pin(at, was, length), pinning));
        final List<Pin> asked = List.copyOf(pins);
        final Made same = last.get(road.name());
        if (same != null && same.pins().equals(asked) && same.begins().equals(begins) && same.finish().equals(finish)) {
            return same;
        }
        final List<Double> forks = layout.network().forks().stream().filter(fork -> fork.road().equals(road.name()))
                .map(Fork::at).toList();
        Through through = new Through(road, was, rules, forks, pins, begins, finish);
        // too little room to come to the end of it in: from further back, then
        while (through.off() > NEAR && pins.size() > 2) {
            pins.remove(pins.size() - 2);
            through = new Through(road, was, rules, forks, pins, begins, finish);
        }
        return new Made(asked, begins, finish, through);
    }

    /** {@code pins} ending, or beginning, with {@code end}, and none so near it that there is no going over to it. */
    private void ended(final List<Pin> pins, final double at, final Pin end, final Pins pinning) {
        final boolean first = at == 0;
        pins.remove(first ? pins.getFirst() : pins.getLast());
        while (pins.size() > 1 && tooNear(first ? pins.getFirst() : pins.getLast(), end, pinning)) {
            pins.remove(first ? pins.getFirst() : pins.getLast());
        }
        pins.add(first ? 0 : pins.size(), end);
    }

    private boolean tooNear(final Pin pin, final Pin end, final Pins pinning) {
        return Math.abs(pin.s() - end.s()) < 0.7 * pinning.over(pin.by() - end.by(), pin.slope() - end.slope());
    }

    /** Where {@code at} is beside {@code s} along {@code was}. */
    private Pin pin(final Pose at, final Alignment was, final double s) {
        final Pose there = was.at(s);
        final double turned = Math.toRadians(Math.IEEEremainder(at.heading() - there.heading(), 360));
        return near(at, there) ? new Pin(s, 0, 0) : new Pin(s, off(at, there), -StrictMath.tan(turned));
    }

    /** How far to the left of {@code was} a place is. */
    private double off(final Pose at, final Pose was) {
        final double heading = Math.toRadians(was.heading());
        return -(at.x() - was.x()) * StrictMath.cos(heading) + (at.z() - was.z()) * StrictMath.sin(heading);
    }

    private boolean near(final Pose one, final Pose other) {
        return StrictMath.hypot(one.x() - other.x(), one.z() - other.z()) < NEAR && Math.abs(Math.IEEEremainder(
                one.heading() - other.heading(), 360)) < TURNED;
    }
}
