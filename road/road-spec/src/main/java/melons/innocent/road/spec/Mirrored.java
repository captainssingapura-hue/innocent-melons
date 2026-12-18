package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;

import java.util.ArrayList;
import java.util.List;

/**
 * A network as it is in a mirror standing along the map: every road where it was but across from it, what was on the
 * left on the right, and traffic keeping to the other side. Whatever is made of the one has to come out as the mirror
 * shows what is made of the other, wherever nobody has taken for granted which side traffic keeps to.
 *
 * @param of the network, which has no landmarks: they are not mirrored yet
 */
public record Mirrored(Network of) implements Scalar {

    public Mirrored {
        if (!of.landmarks().isEmpty()) {
            throw new IllegalArgumentException("landmarks are not mirrored yet");
        }
    }

    /** It, mirrored: the same pieces by the same names. */
    public Network network() {
        return new Network(governed(of.governed()), of.roads().stream().map(this::road).toList(),
                of.junctions().stream().map(this::junction).toList(),
                of.forks().stream().map(fork -> new Fork(fork.name(), fork.road(), fork.at(), side(fork.side()),
                        fork.nose())).toList(), of.separations(), List.of());
    }

    /** What was next going round with the clock is next going against it. */
    private Junction junction(final Junction junction) {
        final List<Arm> arms = new ArrayList<>();
        for (final Arm arm : junction.arms()) {
            final Arm before = junction.arms().get((junction.arms().indexOf(arm) + junction.arms().size() - 1)
                    % junction.arms().size());
            arms.addFirst(new Arm(arm.name(), arm.mouths().reversed().stream().map(mouth -> new Mouth(mouth.name(),
                    -mouth.x(), mouth.z(), -mouth.facing(), mouth.approach().as(this::approach))).toList(),
                    before.corner()));
        }
        return new Junction(junction.name(), -junction.x(), junction.z(), junction.up(), arms, junction.movements(),
                junction.rightOfWay(), junction.round().as(round -> new Round(-round.x(), round.z(), round
                        .radius())));
    }

    private Approach approach(final Approach approach) {
        return approach instanceof Approach.Whole(final List<Section> sections) ? new Approach.Whole(sections.stream()
                .map(this::section).toList()) : approach;
    }

    private Governed governed(final Governed governed) {
        final Authority by = governed.by();
        return new Governed(new Authority(by.name(), by.within(), side(by.keeps())), governed.in());
    }

    private Side side(final Side side) {
        return side == Side.LEFT ? Side.RIGHT : Side.LEFT;
    }

    private Road road(final Road road) {
        final Strips strips = road.strips();
        return new Road(road.name(), road.asked(), road.governed().as(this::governed), road.headroom(),
                new Strips(strips.listed().reversed(), strips.count() - strips.line()), end(road.start()),
                end(road.finish()), road.sections().stream().map(this::section).toList(), road.crossings().stream()
                .map(this::crossing).toList(), road.carried());
    }

    private End end(final End end) {
        return end instanceof End.Placed(final Pose at)
                ? new End.Placed(new Pose(-at.x(), at.z(), at.up(), -at.heading())) : end;
    }

    private Section section(final Section section) {
        final Bend bend = section.bend() instanceof Bend.Curve(final double radius, final Side toward)
                ? new Bend.Curve(radius, side(toward)) : section.bend();
        return section.bending(bend).across(section.laid().reversed().stream().map(laid -> new Laid(laid.wide(),
                laid.fall().as(fall -> new Crossfall(-fall.percent())), laid.pavement()))
                .toList());
    }

    private Crossing crossing(final Crossing crossing) {
        return new Crossing(crossing.over(), crossing.at(), 180 - crossing.angle(), crossing.wide(),
                crossing.level(), crossing.headroom(), crossing.bridge());
    }
}
