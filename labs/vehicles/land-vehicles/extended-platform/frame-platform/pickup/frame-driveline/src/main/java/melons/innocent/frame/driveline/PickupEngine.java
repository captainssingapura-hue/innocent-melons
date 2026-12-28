package melons.innocent.frame.driveline;

import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.powertrain.petrol.EngineFigures;
import melons.innocent.powertrain.petrol.EngineRange;
import melons.innocent.powertrain.petrol.TruckEngines;

/** The engines a pickup is offered with, each for one size of it: the light one's are all of the one range. */
public enum PickupEngine {

    /** The V6, three litres. */
    V6("V6, 3.0 litres", FrameSize.LIGHT),

    /** The V8, the same cylinder with a bank grown to four. */
    V8("V8, 4.0 litres", FrameSize.LIGHT),

    /** The heavy one's petrol V8, its valves worked by pushrods. */
    TRUCK_V8("V8, 7.3 litres", FrameSize.HEAVY);

    private final String title;
    private final FrameSize size;

    PickupEngine(final String title, final FrameSize size) {
        this.title = title;
        this.size = size;
    }

    /** The size of pickup it goes in. */
    public FrameSize size() {
        return size;
    }

    /** What it is called, and how big it is. */
    public String title() {
        return title;
    }

    /** Its figures. */
    public EngineFigures figures() {
        final EngineRange range = new EngineRange();
        return switch (this) {
            case V6 -> range.v6();
            case V8 -> range.v8();
            case TRUCK_V8 -> new TruckEngines().v8();
        };
    }
}
