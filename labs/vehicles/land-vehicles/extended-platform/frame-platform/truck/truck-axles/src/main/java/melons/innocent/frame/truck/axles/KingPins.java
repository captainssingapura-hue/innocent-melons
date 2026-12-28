package melons.innocent.frame.truck.axles;

/**
 * What a truck's front wheels are turned about: a pin through each end of the axle's beam, held in it, on which the
 * wheel's carrier turns, reaching round it over and under. In centimetres and degrees.
 *
 * @param ground how far out from the middle its line meets the ground
 * @param lean   how far it leans in toward its top
 * @param caster how far it leans back
 * @param round  how far round the pin is
 * @param boss   how far round the beam's end about it is
 * @param high   how high that is
 * @param gap    how much is left between it and the carrier's ear over it
 * @param thrust how thick the bearing the weight stands on is, between it and the ear under it
 * @param ear    how thick each ear is
 */
record KingPins(double ground, double lean, double caster, double round, double boss, double high, double gap,
                double thrust, double ear) {

    /** How far along the pin from its middle its upper ear's top is. */
    double top() {
        return high / 2 + gap + ear;
    }

    /** How far down it its lower ear's bottom is. */
    double bottom() {
        return high / 2 + thrust + ear;
    }
}
