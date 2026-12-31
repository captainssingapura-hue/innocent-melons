package melons.innocent.demos.roads.ride;

import java.util.Map;
import melons.innocent.core.onboard.Lookout;
import java.util.List;

import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.device.Pass;
import melons.innocent.core.step.Event;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.driving.Machine;
import melons.innocent.core.flying.Why;

/**
 * Who flies an aircraft, as one step leaves them: whoever stands one in the air on its rotors ({@link Flier}), or an
 * aeroplane's system on board and whoever has its stick ({@link Pilot}).
 */
interface AtControls {

    /** They as a step of {@code seconds} has them, it flying as {@code now} over what {@code lies} there. */
    AtControls stepped(Step step, Flight now, Lookout lies, double seconds);

    /** What the engine is told by them. */
    List<Event<Machine>> tells();

    /** Whether they have shut its engines down, for a landing without them. */
    default boolean shuts() {
        return false;
    }

    /** How far what of it opens behind is let down, from nought to one. */
    default double open() {
        return 0;
    }

    /** Who that is, in words, and what they are about. */
    String said();

    /** What a dashboard before them is wired to, by name: nothing, where there is none. */
    default Map<String, Wire> wires(final Seen seen) {
        return Map.of();
    }

    /** What they read over the picture, by {@code pass}. */
    void read(Pass pass, Overlay.Over over, Seen seen);

    /**
     * What there is to read of an aircraft.
     *
     * @param now  how it flies
     * @param fed  what gives it its power
     * @param why  what its engine worked out
     * @param view where it is seen from
     * @param high how high it is over what is under it, in metres
     */
    record Seen(Flight now, Fuelled fed, Why why, View view, double high) {
    }
}
