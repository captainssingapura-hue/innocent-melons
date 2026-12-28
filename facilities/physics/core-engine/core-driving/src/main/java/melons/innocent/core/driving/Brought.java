package melons.innocent.core.driving;

import melons.innocent.core.motion.Spot;

/**
 * What the core found of a machine's step after its engine had made it, as if nothing were in its way: something was,
 * and this is where the machine was brought to and how it goes on. What it met and where they touched was decided
 * there, for both; its engine only puts its own step right by this.
 *
 * @param at      where it is, as {@link Going#at}, in centimetres
 * @param heading which way it heads, in degrees as a compass goes
 * @param kept    how much of the speed its engine gave it it has left, nought to one
 * @param yaw     how fast it turns, in radians a second, to the right as it is more
 */
public record Brought(Spot at, double heading, double kept, double yaw) {

    /** How many centimetres to the metre. */
    private static final double CM = 100;
    /** How often its place along a bend is found from the last one found. */
    private static final int NEARER = 3;

    public Brought {
        if (!(kept >= 0 && kept <= 1) || !Double.isFinite(heading) || !Double.isFinite(yaw)) {
            throw new IllegalArgumentException("a machine is left some of its speed: " + kept + ", " + heading + ", "
                    + yaw);
        }
    }

    /**
     * Where that is on a road, as a machine kept on it goes by it.
     *
     * @param along how far along the road's middle
     * @param aside how far to the right of it, within the road's edges
     * @param off   how far it heads to the right of the road's own heading, in radians
     */
    public record On(double along, double aside, double off) {
    }

    /** Where it is on {@code course}, near so far {@code along} it, the machine reaching {@code reach} either side. */
    public On on(final Course course, final double along, final double reach) {
        double there = along;
        for (int step = 0; step < NEARER; step++) {
            final Lie lie = course.at(there);
            there = Math.clamp(there + (at.across() / CM - lie.x()) * Math.sin(lie.heading()) + (at.along() / CM - lie
                    .z()) * Math.cos(lie.heading()), 0, course.length());
        }
        final Lie lie = course.at(there);
        final double aside = (at.across() / CM - lie.x()) * Math.cos(lie.heading()) - (at.along() / CM - lie.z()) * Math
                .sin(lie.heading());
        return new On(there, Math.clamp(aside, lie.leftmost(reach), lie.rightmost(reach)), Math.IEEEremainder(Math
                .toRadians(heading) - lie.heading(), 2 * Math.PI));
    }
}
