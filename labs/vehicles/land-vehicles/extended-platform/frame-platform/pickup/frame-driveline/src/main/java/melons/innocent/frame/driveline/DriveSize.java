package melons.innocent.frame.driveline;

import melons.innocent.extended.driveline.CaseSize;
import melons.innocent.extended.driveline.JointSize;
import melons.innocent.extended.driveline.ShaftSize;
import melons.innocent.extended.driveline.Tubing;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.gearbox.GearboxSize;

import java.util.List;

/**
 * How big what carries the engine's turning on is, in a frame of one size or the other.
 *
 * @param size the frame's
 */
record DriveSize(FrameSize size) {

    /** How far round the rear shaft's tube is. */
    private static final double ACROSS = 6.03;

    /**
     * The gearbox. The heavy one is as wide and as high as its ten-speed is said to be, 18.7 and 19.5 inches, and its
     * converter as wide and as long as one listed for it, 13.32 and 8.35 inches. No length for it was found to rely on,
     * so it is as long as the light one; the rest is chosen.
     */
    GearboxSize gearbox() {
        return switch (size) {
            case LIGHT -> new GearboxSize();
            case HEAVY -> new GearboxSize(22.5, List.of(new Spot(0, 22.5), new Spot(8, 21.8), new Spot(18, 19),
                    new Spot(24, 16.4), new Spot(48, 15.2), new Spot(70, 13.4), new Spot(74, 11.2), new Spot(86, 10.6)),
                    23.5, 16.2, 86, 91.4, 12.5, 2.6, new GearboxSize.Pan(28, 69, 32, 12, 25.8), 10.2,
                    new GearboxSize.Converter(16.92, 4.6, 13.5, 16, 22.7, 1.3));
        };
    }

    /** How far round the rubber the gearbox stands on is. */
    double rubber() {
        return switch (size) {
            case LIGHT -> 3.2;
            case HEAVY -> 4;
        };
    }

    /**
     * The rear propeller shaft, a tube 4.75 inches across, as such long ones are sold. The heavy one's joints are
     * 4 3/16 inches across, on pins of 1 3/16, as those sold for its axle are; the rest is chosen.
     */
    ShaftSize rear() {
        return switch (size) {
            case LIGHT -> new ShaftSize(ACROSS);
            case HEAVY -> new ShaftSize(new JointSize(8, 7.8, 1.42, 2.4, 1.51, 6.6, 6.8, 6.4),
                    new Tubing(ACROSS, 0.21), 19, 2.5, 23);
        };
    }

    /**
     * The transfer case. The heavy one's outputs are as far apart as the chain listed for such cases, 98 links of
     * 0.4346 inch, is long enough for round wheels of 40 teeth, and its front one is straight behind the front axle's
     * gears; the wheels' teeth and the rest are chosen.
     */
    CaseSize transfer() {
        return switch (size) {
            case LIGHT -> new CaseSize();
            case HEAVY -> new CaseSize(12.5, 26, 18.7, 14, 23.5, 12.5, 9.5, 37, 3, 6.2, 5.8, 2.4);
        };
    }

    /**
     * The heavy one's front propeller shaft: a double joint and a single one, each 3 5/8 inches across as the size is
     * that is sold for it, and a tube 2 1/2 inches across and 0.095 thick, as is sold too. The rest is chosen.
     */
    ShaftSize front() {
        return new ShaftSize(new JointSize(7, 6.4, 1.4, 2.1, 1.5, 6, 5.8, 5.8), new Tubing(3.175, 0.241), 17, 2, 22);
    }
}
