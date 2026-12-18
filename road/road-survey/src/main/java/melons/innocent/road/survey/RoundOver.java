package melons.innocent.road.survey;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Arm;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Mouth;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Requirement;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Round;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Strips;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * A roundabout over a road that goes on under it: two bridges across that, each one way, and a junction at either side
 * of it that traffic goes round by from the one bridge to the other. Whatever else comes to it, an avenue's two ways or
 * a slip road, comes to one of the two junctions. All of it is at the one level.
 *
 * @param name   what it is called
 * @param middle the middle of it, and which way the road under it runs
 * @param span   how long its bridges are, from the one junction to the other, in centimetres
 * @param apart  how far apart they are, from the one's inner edge to the other's
 * @param out    how far out from the bridges' ends the middle of either junction is
 * @param corner how far round the corner is between a bridge and the road beside it
 * @param bridge how its bridges are made
 * @param keeps  which side traffic keeps to: where that is the right it goes round against the clock
 * @param reach  how far out its outer edge reaches, round either end, from the bridges' ends
 * @param rounds at which ends traffic goes round from the one bridge to the other; at another, the bridges go
 *               straight on into what comes to them
 */
public record RoundOver(String name, Pose middle, double span, double apart, double out, double corner, Deck bridge,
                        Side keeps, double reach, Set<Side> rounds) implements Scalar {

    private static final String FAR = "over far";
    private static final String NEAR = "over near";

    /** What lies across a bridge of it, and what class of road that is. */
    public record Deck(Requirement asked, Strips strips, List<Laid> laid) implements Scalar {

        public Deck {
            laid = List.copyOf(laid);
        }
    }

    /**
     * A road that comes to it.
     *
     * @param arm the arm it is of, its own at its side
     * @param at  where its line ends, and which way it goes out from there
     */
    public record Coming(String arm, String mouth, Pose at) implements Scalar {
    }

    /** Its junction on {@code side} of the road under it, what else comes to that being {@code coming}. */
    public Junction junction(final Side side, final List<Coming> coming) {
        final Pose at = beside(side, span / 2 + out, 0);
        final double inward = middle.heading() + (side == Side.LEFT ? 90 : -90);
        final List<Coming> all = new ArrayList<>(coming);
        all.add(new Coming(FAR, FAR, facing(beside(side, span / 2, apart / 2), inward)));
        all.add(new Coming(NEAR, NEAR, facing(beside(side, span / 2, -apart / 2), inward)));
        // with the clock from the road under it, between the bridges, where no arm comes: none goes either side of it
        final List<Coming> round = all.stream().sorted(Comparator.comparingDouble(one -> ((way(at, one.at()) - inward)
                % 360 + 360) % 360)).toList();
        final List<Arm> arms = new ArrayList<>();
        final List<String> named = round.stream().map(Coming::arm).distinct().toList();
        for (final String arm : named) {
            final boolean beside = over(arm) != over(named.get((named.indexOf(arm) + 1) % named.size()));
            arms.add(new Arm(arm, round.stream().filter(one -> one.arm().equals(arm)).map(one -> new Mouth(one
                    .mouth(), one.at().x() - at.x(), one.at().z() - at.z(), one.at().heading())).toList(), beside
                    ? new Given.Stated<>(corner)
                    : new Given.Derived<>()));
        }
        // a circle through the bridges' outer corners that reaches so far out
        final double half = apart / 2 + wide();
        final double in = (half * half - reach * reach) / (2 * reach);
        final Pose ends = beside(side, span / 2 - in, 0);
        final Junction junction = new Junction(called(side), at.x(), at.z(), at.up(), arms);
        return rounds.contains(side) ? junction.round(new Round(ends.x() - at.x(), ends.z() - at.z(), in + reach))
                : junction;
    }

    /** Its two bridges, each from the junction on the one side to that on the other. */
    public List<Road> bridges() {
        final Side first = keeps == Side.RIGHT ? Side.RIGHT : Side.LEFT;
        return List.of(bridge(1, FAR, first), bridge(2, NEAR, first == Side.RIGHT ? Side.LEFT : Side.RIGHT));
    }

    /** How far along {@code bridge}, one of its own, the place on it is that is nearest {@code x} and {@code z}. */
    public double along(final Road bridge, final double x, final double z) {
        final double way = Math.toRadians(middle.heading());
        final double right = (x - middle.x()) * StrictMath.cos(way) - (z - middle.z()) * StrictMath.sin(way);
        return Math.clamp(span / 2 + (bridge.start().equals(gate(Side.LEFT, NEAR)) || bridge.start().equals(gate(
                Side.LEFT, FAR)) ? right : -right), 0, span);
    }

    /** How far from {@code x} and {@code z} the line of {@code bridge}, one of its own, passes, gone on for ever. */
    public double off(final Road bridge, final double x, final double z) {
        final double way = Math.toRadians(middle.heading());
        final double on = (x - middle.x()) * StrictMath.sin(way) + (z - middle.z()) * StrictMath.cos(way);
        return Math.abs(on - (bridge.name().endsWith(" 1") ? apart / 2 : -apart / 2));
    }

    /** The end of a road at the mouth called so on {@code side}. */
    public End.Gate gate(final Side side, final String mouth) {
        return new End.Gate(called(side), mouth);
    }

    private Road bridge(final int number, final String gate, final Side from) {
        return new Road(name + " " + number, bridge.asked(), new Given.Derived<>(), new Given.Derived<>(), bridge
                .strips(), gate(from, gate), gate(from == Side.RIGHT ? Side.LEFT : Side.RIGHT, gate),
                List.of(new Section(span, bridge.laid())), List.of(), List.of());
    }

    private boolean over(final String arm) {
        return arm.equals(FAR) || arm.equals(NEAR);
    }

    private double wide() {
        return bridge.laid().stream().mapToDouble(Laid::wide).sum();
    }

    private String called(final Side side) {
        return name + (side == Side.LEFT ? " left" : " right");
    }

    /** So far to {@code side} of its middle, and {@code on} along the road under it. */
    private Pose beside(final Side side, final double far, final double on) {
        final double way = Math.toRadians(middle.heading());
        final double right = side == Side.RIGHT ? far : -far;
        return new Pose(middle.x() + right * StrictMath.cos(way) + on * StrictMath.sin(way), middle.z() - right
                * StrictMath.sin(way) + on * StrictMath.cos(way), middle.up(), middle.heading());
    }

    private Pose facing(final Pose at, final double heading) {
        return new Pose(at.x(), at.z(), at.up(), heading);
    }

    /** Which way {@code to} is from {@code from}, in degrees with the clock. */
    private double way(final Pose from, final Pose to) {
        final double way = Math.toDegrees(StrictMath.atan2(to.x() - from.x(), to.z() - from.z()));
        return way < 0 ? way + 360 : way;
    }
}
