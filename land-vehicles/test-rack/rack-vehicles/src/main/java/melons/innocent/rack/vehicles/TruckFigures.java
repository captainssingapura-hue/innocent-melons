package melons.innocent.rack.vehicles;

/**
 * What a road tractor is on the rack, as figures: what each of its wheels carries, the whole tractor without a trailer,
 * in kilograms; what goes up and down with a wheel, or with half a live axle; how stiff a tyre is, in newtons to a
 * centimetre; how high its body's middle is, in centimetres; where along it the stands hold its rails; and where the
 * pin of a trailer presses on it.
 *
 * @param front        what a front wheel carries
 * @param driven       and a pair of driven ones
 * @param frontWheel   what goes up and down with a front wheel
 * @param drivenWheels and with a driven pair
 * @param tyre         how stiff one tyre is
 * @param high         how high its middle is
 * @param frontHold    where the front stands are
 * @param rearHold     and the rear ones
 * @param pin          where the pin is
 * @param pinned       and how high the trailer rests there
 */
record TruckFigures(double front, double driven, double frontWheel, double drivenWheels, double tyre, double high,
                    double frontHold, double rearHold, double pin, double pinned) {

    /**
     * The long tractor's. What its wheels carry is a comparable tractor's as its maker lists it with a cab without a
     * bed, its fluids in and its fuel not: 4,600 kg in front and 3,600 kg on both driven axles; with a sleeper it is
     * heavier, how much is not said there. The rest are estimates: half of each axle with its wheels, brakes and
     * springs, and a tyre some nine hundred newtons to the millimetre. Its stands hold it between the front springs'
     * hangers and the gearbox, and by its rails' very ends, behind the last axle's air springs: from there to the
     * front the tailpipe, the tank and the axles are under them.
     */
    TruckFigures() {
        this(2_300, 900, 330, 560, 9_000, 115, -122, -719, -552.5, 120.3);
    }
}
