package melons.innocent.frame.driveline;

import melons.innocent.glm.engine.EngineFigures;
import melons.innocent.glm.engine.EngineRange;

/** The engines the light pickup is offered with, all of the one range. */
public enum PickupEngine {

    /** The V6, three litres. */
    V6("V6, 3.0 litres"),

    /** The V8, the same cylinder with a bank grown to four. */
    V8("V8, 4.0 litres");

    private final String title;

    PickupEngine(final String title) {
        this.title = title;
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
        };
    }
}
