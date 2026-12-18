package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Where roads meet on one level, at an angle: a piece of its own, which belongs to none of them. They end at its
 * mouths, and no road runs through it. However many come to it, it is the same piece with as many mouths. It is flat.
 *
 * <p>A road that leaves another or joins it alongside does so at a fork and not here ({@link Fork}); a roundabout is
 * roads going round from one junction to the next; an interchange is roads crossing over one another, and forks and
 * junctions where the roads between them leave and join.
 *
 * @param name       what it is called, its own on its network
 * @param x          where its middle is across the map, in centimetres
 * @param z          and along it
 * @param up         how high it is, its roads' top
 * @param arms       its arms, going round with the clock
 * @param movements  the ways through it; unless stated, from every lane coming in to every other arm
 * @param rightOfWay who goes first; unless stated, nobody is said to
 * @param round      what traffic goes round there; unless stated, nothing, and it goes straight across
 */
public record Junction(String name, double x, double z, double up, List<Arm> arms, Given<List<Movement>> movements,
                       Given<RightOfWay> rightOfWay, Given<Round> round) implements Scalar {

    public Junction {
        Measure.INSTANCE.named(name, "a junction");
        Measure.INSTANCE.some(x, "across the map");
        Measure.INSTANCE.some(z, "along the map");
        Measure.INSTANCE.some(up, "a height");
        arms = List.copyOf(arms);
        movements = movements.as(List::copyOf);
        Objects.requireNonNull(rightOfWay, "rightOfWay");
        Objects.requireNonNull(round, "round");
        if (arms.size() < 2) {
            throw new IllegalArgumentException(name + " brings nothing together: " + arms);
        }
        if (arms.stream().map(Arm::name).distinct().count() != arms.size() || arms.stream().flatMap(arm -> arm.mouths()
                .stream()).map(Mouth::name).distinct().count() != arms.stream().mapToInt(arm -> arm.mouths().size())
                        .sum()) {
            throw new IllegalArgumentException(name + "'s arms, and its mouths, each a name of its own: " + arms);
        }
    }

    /** Its arms coming to it so, the rest derived. */
    public Junction(final String name, final double x, final double z, final double up, final List<Arm> arms) {
        this(name, x, z, up, arms, new Given.Derived<>(), new Given.Derived<>(), new Given.Derived<>());
    }

    /** The same, traffic going round {@code round} there. */
    public Junction round(final Round round) {
        return new Junction(name, x, z, up, arms, movements, rightOfWay, new Given.Stated<>(round));
    }

    /** The same, with other arms. */
    public Junction with(final List<Arm> arms) {
        return new Junction(name, x, z, up, arms, movements, rightOfWay, round);
    }

    /** Its mouths, going round with the clock. */
    public List<Mouth> mouths() {
        return arms.stream().flatMap(arm -> arm.mouths().stream()).toList();
    }

    /** The mouth called {@code mouth}. */
    public Optional<Mouth> mouth(final String mouth) {
        return mouths().stream().filter(one -> one.name().equals(mouth)).findFirst();
    }

    /** The arm the mouth called {@code mouth} is of. */
    public Optional<Arm> arm(final String mouth) {
        return arms.stream().filter(arm -> arm.mouths().stream().anyMatch(one -> one.name().equals(mouth)))
                .findFirst();
    }

    /** The arm after {@code arm}, going round with the clock. */
    public Arm next(final Arm arm) {
        return arms.get((arms.indexOf(arm) + 1) % arms.size());
    }

    /** Where the line of the road that ends at {@code mouth} is there, and which way it goes out. */
    public Pose pose(final Mouth mouth) {
        return new Pose(x + mouth.x(), z + mouth.z(), up, mouth.facing());
    }

    /** The end of a road there. */
    public End.Gate gate(final Mouth mouth) {
        return new End.Gate(name, mouth.name());
    }
}
