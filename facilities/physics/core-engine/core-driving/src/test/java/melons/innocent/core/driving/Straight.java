package melons.innocent.core.driving;

/**
 * A straight, level road along the world, so far either way of its middle, a kilometre long.
 *
 * @param half how far it is paved either way of its middle, in metres
 */
public record Straight(double half) implements Course {

    @Override
    public double length() {
        return 1_000;
    }

    @Override
    public Lie at(final double along) {
        return new Lie(0, along, 0, 0, 0, 0, 0, half, half);
    }
}
