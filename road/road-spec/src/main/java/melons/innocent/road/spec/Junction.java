package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Where roads meet on one level, at an angle. A road that leaves another or joins it alongside does so at a fork and
 * not here ({@link Fork}); a roundabout is a road going round with a junction for each road it takes; an interchange is
 * roads crossing over one another, and forks where the roads between them leave and join.
 *
 * @param name       what it is called, its own on its network
 * @param heights    what says where it is and how high
 * @param arms       its arms
 * @param movements  the ways through it; unless stated, from every lane coming in to each other leg
 * @param rightOfWay who goes first; unless stated, the road through it, or as its standard has it where none is
 */
public record Junction(String name, Heights heights, List<Arm> arms, Given<List<Movement>> movements,
                       Given<RightOfWay> rightOfWay) implements Scalar {

    /** The legs of the road through a junction: toward its start, and toward its far end. */
    public static final String BACK = "back";
    public static final String AHEAD = "ahead";

    public Junction {
        Measure.INSTANCE.named(name, "a junction");
        Objects.requireNonNull(heights, "heights");
        arms = List.copyOf(arms);
        movements = movements.as(List::copyOf);
        Objects.requireNonNull(rightOfWay, "rightOfWay");
        if (arms.size() < (heights instanceof Heights.Through ? 1 : 2)) {
            throw new IllegalArgumentException(name + " brings nothing together: " + arms);
        }
        if (arms.stream().map(Arm::name).distinct().count() != arms.size()
                || arms.stream().map(Arm::name).anyMatch(List.of(BACK, AHEAD)::contains)) {
            throw new IllegalArgumentException(name + "'s arms each a name of its own: " + arms);
        }
    }

    /** Its arms leaving so, the rest derived. */
    public Junction(final String name, final Heights heights, final List<Arm> arms) {
        this(name, heights, arms, new Given.Derived<>(), new Given.Derived<>());
    }

    /** Whether it has an arm called {@code arm}. */
    public boolean has(final String arm) {
        return arms.stream().anyMatch(a -> a.name().equals(arm));
    }

    /**
     * The arm next to {@code arm} going round, to its {@code side} going out, where no road goes through: the corner
     * between the two is both's.
     */
    public Arm next(final Arm arm, final Side side) {
        return arms.stream().filter(other -> !other.equals(arm))
                .min(Comparator.comparingDouble(other -> round(side.sign() * (other.bearing() - arm.bearing()))))
                .orElse(arm);
    }

    /** Its legs, by name: its arms, and the two of the road through it. */
    public List<String> legs() {
        final List<String> legs = new ArrayList<>(arms.stream().map(Arm::name).toList());
        if (heights instanceof Heights.Through) {
            legs.addAll(List.of(BACK, AHEAD));
        }
        return List.copyOf(legs);
    }

    private double round(final double degrees) {
        return (degrees % 360 + 360) % 360;
    }
}
