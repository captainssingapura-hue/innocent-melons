package melons.innocent.core.driving;

/** A road straight along the world, level, so wide it has no edges to speak of: the paper's open ground. */
public record Open() implements Course {

    private static final double FAR = 1e7;

    @Override
    public double length() {
        return FAR;
    }

    @Override
    public Lie at(final double along) {
        return new Lie(0, along, 0, 0, 0, 0, 0, FAR, FAR);
    }
}
