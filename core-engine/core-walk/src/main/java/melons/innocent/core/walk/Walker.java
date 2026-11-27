package melons.innocent.core.walk;

import melons.innocent.core.posture.Biped;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.step.Simulated;
import melons.innocent.physics.existences.Movements;

import java.util.List;

/**
 * A walker, as it is described: what the core holds of it that no tick changes. A humanoid, as big as its sizes
 * say, which whatever figure is drawn for it says of itself; and what it can do. All in centimetres and
 * centimetres a second.
 *
 * @param name   what it is called
 * @param sizes  how big it is
 * @param walks  how fast it walks
 * @param runs   how fast it runs
 * @param jumps  how much its legs can give in one jump, said as the speed of a standing jump straight up: half its
 *               square is the energy they have to give, to each kilogram of it. The same wherever it is, so it
 *               rises higher where the world pulls less
 * @param steps  how high a ledge it steps up onto, and how far down it keeps its footing
 * @param climbs how steep a slope it climbs at most: rise over run
 * @param reaches how far off the path of a jump it can stretch its feet, in the air: a little over half its width,
 *               so that from against a thing it can reach onto it
 * @param holds  what its hands keep hold of, as kinds of hold in the order they were taken up: a fact of its
 *               body, handed to whatever moves it
 * @param gait   how its legs go: a walk, or a march, as a leaf of the movements' tree
 */
public record Walker(String name, Biped sizes, double walks, double runs, double jumps, double steps,
                     double climbs, double reaches, List<Leaf<?>> holds, Leaf<?> gait) implements Simulated {

    /**
     * A figure of a man's size, 1.88 m: walking and running as the old engine's avatar did, to begin with;
     * jumping as a person does, half a metre on the Earth; stepping up twenty centimetres; climbing to 45 degrees;
     * reaching forty centimetres in the air.
     */
    public Walker(final String name) {
        this(name, new Biped());
    }

    /** A figure as big as {@code sizes} says, able to do what a man of 1.88 m does. */
    public Walker(final String name, final Biped sizes) {
        this(name, sizes, 320, 760, 300, 20, 1, 40, List.of(), new Movements.GenericWalk());
    }

    /** How wide it is, across and along alike. */
    public double wide() {
        return sizes.wide();
    }

    /** How tall it is, standing. */
    public double tall() {
        return sizes.tall();
    }

    /** The same walker, as big as {@code other} says. */
    public Walker sized(final Biped other) {
        return new Walker(name, other, walks, runs, jumps, steps, climbs, reaches, holds, gait);
    }

    /** The same walker, its legs giving as much in a jump as a standing jump straight up at {@code speed}. */
    public Walker jumping(final double speed) {
        return new Walker(name, sizes, walks, runs, speed, steps, climbs, reaches, holds, gait);
    }

    /** The same walker, stretching its feet so {@code far} off the path of a jump. */
    public Walker reaching(final double far) {
        return new Walker(name, sizes, walks, runs, jumps, steps, climbs, far, holds, gait);
    }

    /** The same walker, its hands keeping hold as {@code kinds} say, the earliest taken up first. */
    public Walker holding(final List<Leaf<?>> kinds) {
        return new Walker(name, sizes, walks, runs, jumps, steps, climbs, reaches, List.copyOf(kinds), gait);
    }

    /** The same walker, its legs going as {@code kind} says: a walk, or one of the marches. */
    public Walker going(final Leaf<?> kind) {
        return new Walker(name, sizes, walks, runs, jumps, steps, climbs, reaches, holds, kind);
    }

    /** The same walker, walking and running at {@code speed}: as a march has it go, whatever it is asked. */
    Walker pacing(final double speed) {
        return new Walker(name, sizes, speed, speed, jumps, steps, climbs, reaches, holds, gait);
    }
}
