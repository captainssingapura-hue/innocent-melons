package melons.innocent.grounds.walk;

/**
 * How near the eye the many things that stay where they are on a land cast a shadow and show in mirrors: within a
 * kilometre each way of it, unless a run says {@code -Dland.shadows.within=} so many metres. What stands for rays is
 * gathered afresh for every picture, each thing by itself, so thousands far away are dear for nothing; and a house's
 * shadow, or a road's, is too small to tell from further off. The land's own are not among them: a far mountain casts
 * its shadow.
 */
public final class Casting {

    /** How far each way of the eye, in centimetres. */
    public double within() {
        return Double.parseDouble(System.getProperty("land.shadows.within", "1000")) * 100;
    }
}
