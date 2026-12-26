package melons.innocent.plants.walk;

/** From how many degrees over level a wood is reckoned: closer together low, where it changes the most. */
record Steeps() {

    /** How many it is reckoned from, the last straight above. */
    int count() {
        return 5;
    }

    /** The one numbered {@code one}, from 0, in degrees over level. */
    double degrees(final int one) {
        return switch (one) {
            case 0 -> 0;
            case 1 -> 10;
            case 2 -> 25;
            case 3 -> 45;
            case 4 -> 90;
            default -> throw new IndexOutOfBoundsException(one);
        };
    }
}
