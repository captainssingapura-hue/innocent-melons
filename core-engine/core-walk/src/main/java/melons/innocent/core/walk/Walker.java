package melons.innocent.core.walk;

import melons.innocent.core.step.Simulated;

/**
 * A walker, as it is described: what the core holds of it that no tick changes. All in centimetres and centimetres
 * a second.
 *
 * @param name   what it is called
 * @param wide   how wide it is, across and along alike
 * @param tall   how tall it is, standing
 * @param walks  how fast it walks
 * @param runs   how fast it runs
 * @param jumps  how much its legs can give in one jump, said as the speed of a standing jump straight up: half its
 *               square is the energy they have to give, to each kilogram of it. The same wherever it is, so it
 *               rises higher where the world pulls less
 * @param steps  how high a ledge it steps up onto, and how far down it keeps its footing
 * @param climbs how steep a slope it climbs at most: rise over run
 * @param reaches how far off the path of a jump it can stretch its feet, in the air: a little over half its width,
 *               so that from against a thing it can reach onto it
 */
public record Walker(String name, double wide, double tall, double walks, double runs, double jumps, double steps,
                     double climbs, double reaches) implements Simulated {

    /**
     * A figure of a man's size, 1.88 m: walking and running as the old engine's avatar did, to begin with;
     * jumping as a person does, half a metre on the Earth; stepping up twenty centimetres; climbing to 45 degrees;
     * reaching forty centimetres in the air.
     */
    public Walker(final String name) {
        this(name, 64, 188, 320, 760, 300, 20, 1, 40);
    }

    /** The same walker, its legs giving as much in a jump as a standing jump straight up at {@code speed}. */
    public Walker jumping(final double speed) {
        return new Walker(name, wide, tall, walks, runs, speed, steps, climbs, reaches);
    }

    /** The same walker, stretching its feet so {@code far} off the path of a jump. */
    public Walker reaching(final double far) {
        return new Walker(name, wide, tall, walks, runs, jumps, steps, climbs, far);
    }
}
