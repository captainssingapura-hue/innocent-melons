package melons.innocent.frame.driveline;

import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * How big a fuel tank is, and what shape, in centimetres: how it is cut across at places along it, from its front to
 * its back. Heights are over the rails' bottom, and places along ahead of the rear axle.
 *
 * @param cuts   how it is cut across
 * @param wall   how thick its wall is
 * @param pump   where its pump's flange is: how far out, and along
 * @param filler where the stub for its filler's hose is
 */
record TankSize(List<Cut> cuts, double wall, Spot pump, Spot filler) {

    private static final double SQUARE = 6;

    /**
     * It cut across.
     *
     * @param along  where
     * @param out    how far to the right its middle is; to the left, less than nought
     * @param up     how high that is
     * @param across how wide it is, and how high
     */
    record Cut(double along, double out, double up, Section across) {

        Cut(final double along, final double out, final double up, final double wide, final double high) {
            this(along, out, up, new Section(wide, high, SQUARE));
        }
    }

    TankSize {
        cuts = List.copyOf(cuts);
    }

    /** The light pickup's: narrower behind, where the rail comes in. All chosen, to hold its middle one's 98 litres. */
    TankSize() {
        this(List.of(new Cut(159, -28.5, 7, 32, 23), new Cut(155.5, -28.5, 7, 38, 29.4),
                new Cut(150.5, -28.5, 7, 39, 30), new Cut(85, -28.5, 7, 39, 30), new Cut(69.5, -27.5, 7, 33.5, 30),
                new Cut(58.5, -26.5, 7, 30, 29.4), new Cut(54.5, -26.5, 7, 24, 23)), 0.6, new Spot(-28, 118),
                new Spot(-34, 78));
    }

    /**
     * The heavy one's: higher ahead, where there is no crossmember over it; with a waist under each of the two that
     * are, for the strap there; and lower behind, under the rail where that comes in and the damper. All chosen, to
     * hold what its truck's does with that engine, 34 gallons, some 129 litres.
     */
    TankSize heavy() {
        return new TankSize(List.of(new Cut(155.1, -29, 3.65, 34, 31), new Cut(152.1, -29, 3.65, 39, 37),
                new Cut(149, -29, 3.65, 40, 38.7), new Cut(131, -29, 3.65, 40, 38.7),
                new Cut(121, -27.5, 1.15, 32.8, 33.7), new Cut(106.5, -27.5, 1.15, 32.8, 33.7),
                new Cut(98, -29, 1.15, 40, 33.7), new Cut(88, -29, 1.15, 40, 33.7),
                new Cut(79, -26, 1.15, 29.8, 33.7), new Cut(69.5, -26, 1.15, 29.8, 33.7),
                new Cut(62, -28.9, 0.4, 39.6, 32.2), new Cut(48, -28.9, 0.4, 39.6, 32.2),
                new Cut(40, -28.9, -1.8, 38.5, 27), new Cut(37, -28.9, -2.4, 32, 20)), 0.6, new Spot(-28, 140),
                new Spot(-38, 93.5));
    }
}
