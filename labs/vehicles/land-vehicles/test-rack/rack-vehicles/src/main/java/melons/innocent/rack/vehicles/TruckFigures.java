package melons.innocent.rack.vehicles;

import melons.innocent.frame.truck.spec.TruckFrame;

/**
 * What a truck is on the rack, as figures: what each of its wheels carries, the whole of it without a trailer or a
 * body, in kilograms; what goes up and down with a wheel, or with half a live axle; how stiff a tyre is, in newtons
 * to a centimetre; how high its middle is, in centimetres; where along it the stands hold its rails; and where what
 * is loaded on it presses, a tractor's trailer by its pin, a rigid truck's body by its middle.
 *
 * @param front        what a front wheel carries
 * @param driven       and a pair of driven ones
 * @param frontWheel   what goes up and down with a front wheel
 * @param drivenWheels and with a driven pair
 * @param tyre         how stiff one tyre is
 * @param high         how high its middle is
 * @param frontHold    where the front stands are
 * @param rearHold     and the rear ones
 * @param load         where what it is loaded with presses
 * @param loadHigh     and how high that is
 * @param carried      how much of the weight of that it carries, the rest being on wheels of its own
 */
record TruckFigures(double front, double driven, double frontWheel, double drivenWheels, double tyre, double high,
                    double frontHold, double rearHold, double load, double loadHigh, double carried) {

    /** Where a rigid truck's 24 foot body begins, close behind a cab without a bed, and how long it is. */
    private static final double BODY = -228;
    private static final double LONG = 731.5;

    /**
     * The long tractor's. What its wheels carry is a comparable tractor's as its maker lists it with a cab without a
     * bed, its fluids in and its fuel not: 4,600 kg in front and 3,600 kg on both driven axles; with a sleeper it is
     * heavier, how much is not said there. The rest are estimates: half of each axle with its wheels, brakes and
     * springs, and a tyre some nine hundred newtons to the millimetre. Its stands hold it behind the pipe to its
     * exhaust's box, where its rails are still straight, and by their very ends, behind the last axle's air springs:
     * from there to the front the tailpipe, the tank and the axles are under them. Of a trailer it carries what is
     * left where both are as heavy as the law lets them.
     */
    TruckFigures() {
        this(2_300, 900, 330, 560, 9_000, 115, -149, -719, -582.5, 120.3, TruckOnRack.CARRIED);
    }

    /** Those of the truck on {@code frame}: these, or the rigid one's. */
    TruckFigures of(final TruckFrame frame) {
        return frame.tail().draws() ? this : rigid();
    }

    /**
     * The long rigid truck's: the same but for what is made otherwise, which weighs 157 kg more and is further back,
     * over a longer wheelbase; worked out from both as they are made. Its body is evenly loaded, so it presses in its
     * middle; how high that is, a box half full, is an estimate. The rear stands are where its rails are free,
     * between the last axle's air springs and the last plate for the body.
     */
    private TruckFigures rigid() {
        return new TruckFigures(2_380, driven, frontWheel, drivenWheels, tyre, high, frontHold, -870, BODY - LONG / 2,
                200, 1);
    }
}
