package melons.innocent.core.air;

import melons.innocent.core.motion.Spot;

/**
 * What the air does to a rotor turning in it, taken all round at once: its blades lift by how fast they go and by how
 * the air comes at them; what they lift with, they push down through the rotor, which is so much less that comes up;
 * and the air that does come up through it turns it, against what drags on its blades. So nothing need turn it but the
 * way it goes, and it comes to turn at a speed of its own.
 *
 * @param by  its blades
 * @param air how heavy a cubic metre of the air is, in kilograms
 */
public record Disc(Blades by, double air) {

    /** How much more a blade lifts for each radian it is turned up, and how much drags on it. */
    private static final double LIFTS = 5.7;
    private static final double DRAGS = 0.011;
    /** How hard its blades lift at the most, before the air leaves them. */
    private static final double STALLS = 0.15;
    /** How often what it pushes down and what it lifts with are brought to agree. */
    private static final int TIMES = 8;
    private static final double LEAST = 0.5;

    /**
     * What it comes to.
     *
     * @param lifts how hard it lifts, the way it faces, in newtons
     * @param holds how hard it is held back across that
     * @param wrung how hard the air turns it on, in newton metres
     */
    public record Lift(double lifts, double holds, double wrung) {
    }

    /** It facing {@code faces} and turning so fast, its hub going through the air as {@code goes} says. */
    public Lift lift(final Spot goes, final Spot faces, final double turns) {
        final double tip = turns * by.reach();
        if (tip < 1) {
            return new Lift(0, 0, 0);
        }
        final double through = -goes.dot(faces);
        final double across = goes.plus(faces.times(through)).length();
        final double area = Math.PI * by.reach() * by.reach();
        final double full = by.width() / (Math.PI * by.reach());
        final double hard = air * area * tip * tip;
        final double fast = across / tip;
        double down = 0;
        double lifts = 0;
        for (int time = 0; time < TIMES; time++) {
            final double share = full * LIFTS / 2 * (by.pitch() / 3 * (1 + 1.5 * fast * fast) + (through - down) / tip
                    / 2);
            lifts = hard * Math.clamp(share, 0, STALLS * full);
            final double past = Math.max(LEAST, Math.hypot(across, through - down));
            down = (down + lifts / (2 * air * area * past)) / 2;
        }
        final double drags = full * DRAGS / 8 * hard * (1 + 4.65 * fast * fast);
        return new Lift(lifts, full * DRAGS / 4 * fast * hard, (lifts * (through - down) / tip - drags) * by.reach());
    }
}
