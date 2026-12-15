package melons.innocent.testkit.playground;

/** Which figure goes about the playground: each with what it should manage by its own measures. */
public enum Who {
    /** On two legs, as a man is built. */
    TWO_LEGS("a figure on two legs"),
    /** The robot on four. */
    FOUR_LEGS("a robot on four legs");

    private final String words;

    Who(final String words) {
        this.words = words;
    }

    /** It in words, for a list to choose from. */
    public String words() {
        return words;
    }

    /** What it should manage, {@code size} of full size. */
    public Measures measures(final double size) {
        return switch (this) {
            case TWO_LEGS -> new Measures(0.16 * 188 * size, 1.1 * 188 * size, 37.5 * size, 75 * size, 45, 12 * size,
                    30 * size, 64 * size, 64 * size);
            case FOUR_LEGS -> new Measures(22 * size, 0, 45 * size, 45 * size, 35, 8 * size, 25 * size,
                    45 * size, 100 * size);
        };
    }
}
