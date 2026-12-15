package melons.innocent.core.walk;

/**
 * A gear of a walker's jets: how fast they carry it, at most. Five, from a crawl for looking closely at something
 * to as fast as anything here goes; a walker begins in the third.
 */
public enum Gear {

    FIRST(20),
    SECOND(40),
    THIRD(70),
    FOURTH(100),
    FIFTH(150);

    private final double hourly;

    Gear(final double hourly) {
        this.hourly = hourly;
    }

    /** How fast it carries a walker at most, in kilometres an hour. */
    public double hourly() {
        return hourly;
    }

    /** The same, in centimetres a second. */
    public double fastest() {
        return hourly * 100_000 / 3_600;
    }

    /** The gear so many up from this one, or down where fewer than none: the first and the last are the ends. */
    public Gear shifted(final int by) {
        return values()[Math.clamp(ordinal() + by, 0, values().length - 1)];
    }
}
