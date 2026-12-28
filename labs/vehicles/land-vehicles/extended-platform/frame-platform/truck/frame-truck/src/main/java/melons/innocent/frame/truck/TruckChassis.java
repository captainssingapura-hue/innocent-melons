package melons.innocent.frame.truck;

import melons.innocent.frame.model.MadeChassis;
import melons.innocent.frame.truck.axles.RollingTruck;
import melons.innocent.frame.truck.model.TruckLadder;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.frame.truck.spec.TruckKind;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Overlapping;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Platform;

import java.util.List;

/**
 * A truck's chassis, a road tractor's or a rigid one's: its frame, on its axles and with all that drives it.
 *
 * @param frame its frame
 */
public record TruckChassis(TruckFrame frame) {

    /** How finely parts in each other are looked for, and how much of it is none, in cubic centimetres. */
    private static final double FINE = 0.5;
    private static final double NONE = 0.5;
    /** What is closed in, its parts meshing and running in each other, and its own tests to see to it. */
    private static final List<String> INSIDE = List.of("Diesel six ", "Truck gearbox ");

    /** The long sleeper tractor's. */
    public TruckChassis() {
        this(TruckKind.TRACTOR);
    }

    /** That of a truck of a {@code kind}. */
    public TruckChassis(final TruckKind kind) {
        this(new TruckFrame(kind));
    }

    /**
     * It made.
     *
     * @param truck     what it was made as
     * @param platform  how its parts are joined
     * @param assembled them put together
     */
    public record Made(DrivenTruck truck, Platform platform, Assembled assembled) implements MadeChassis {

        @Override
        public String title() {
            return frame().tail().draws() ? TruckKind.TRACTOR.title() : TruckKind.RIGID.title();
        }

        @Override
        public TruckFrame frame() {
            return truck.rolling().frame();
        }

        @Override
        public TruckLadder ladder() {
            return new TruckLadder(frame());
        }

        @Override
        public List<Overlapping.Pair> overlaps() {
            return new Overlapping(platform, assembled, FINE).found(NONE).stream().filter(p -> INSIDE.stream()
                    .noneMatch(name -> in(p.one(), name) && in(p.other(), name))).toList();
        }

        private boolean in(final PartAt part, final String name) {
            return part.said().startsWith(name);
        }
    }

    /** It made. */
    public Made made() {
        final DrivenTruck truck = new DrivenTruck(new RollingTruck(frame));
        final Platform platform = truck.platform();
        return new Made(truck, platform, new TruckLadder(frame).stood(platform));
    }
}
