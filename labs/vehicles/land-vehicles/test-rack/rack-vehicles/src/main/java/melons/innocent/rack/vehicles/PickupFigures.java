package melons.innocent.rack.vehicles;

import melons.innocent.frame.pickup.spec.FrameSize;

/**
 * What a pickup of one size is on the rack, as figures: what each of its wheels carries, the whole truck empty, in
 * kilograms; what goes up and down with a wheel, or with half a live axle; how stiff a tyre is, in newtons to a
 * centimetre; how high its body's middle is, in centimetres; how much air it pushes, in square metres; and where along
 * it the stands hold its rails, the rear ones behind the rear axle.
 *
 * @param front      what a front wheel carries
 * @param rear       and a rear one
 * @param frontWheel what goes up and down in front
 * @param rearWheel  and behind, its axle's halves apart
 * @param live       and behind, with half a live axle
 * @param tyre       how stiff a tyre is
 * @param high       how high its middle is
 * @param air        how much air it pushes
 * @param frontHold  where the front stands are
 * @param rearHold   and the rear ones
 */
record PickupFigures(double front, double rear, double frontWheel, double rearWheel, double live, double tyre,
                     double high, double air, double frontHold, double rearHold) {

    /**
     * The light one's. What its wheels carry is a comparable pickup's, as its maker's layout book has it, with a cab
     * for five, a 6.5 ft bed and both axles driven: 2,945 lb in front and 1,969 lb behind. The rest are estimates. Its
     * stands hold it clear of where the rail's pieces lap.
     */
    PickupFigures() {
        this(668, 447, 60, 60, 100, 2_600, 80, 1.35, -145, -57);
    }

    /**
     * The heavy one's. What its wheels carry is as a car buyers' guide lists a truck of three quarters of a ton with
     * four doors and both axles driven: 3,810 lb in front and 2,652 lb behind. The rest are estimates: half of each
     * axle with a wheel and what is on it, tyres of ten plies, a taller body. Its stands hold it behind the front
     * rails' laps, and between the tailpipe and the springs' hangers.
     */
    PickupFigures heavy() {
        return new PickupFigures(864, 601, 160, 150, 150, 3_300, 92, 1.7, -175, -68);
    }

    /** Those of one that is {@code size}. */
    PickupFigures of(final FrameSize size) {
        return size == FrameSize.HEAVY ? heavy() : this;
    }
}
