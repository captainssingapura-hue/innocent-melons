package melons.innocent.demos.roads.ride;

import java.util.List;

import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.device.Pass;
import melons.innocent.core.step.Event;
import melons.innocent.core.flying.Asked;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Helped;
import melons.innocent.core.driving.Machine;

/**
 * Who flies an aircraft: whoever touched what they fly it by last, the keys or a controller. Either takes it from the
 * other as soon as it is touched; let go, it is still theirs.
 *
 * @param keys   what the keys have come to
 * @param sticks what the controller asks
 * @param pad    whether it is flown by that
 * @param helped how much is done for whoever flies it
 */
record Flier(AirKeys keys, Asked sticks, boolean pad, Helped helped) implements AtControls {

    /** By the keys, none held. */
    Flier() {
        this(new AirKeys(), new Asked(), false, new Helped());
    }

    @Override
    public Flier stepped(final Step step, final Flight flying, final double seconds) {
        final Asked asks = new AirSticks(step).asked();
        final boolean typed = keys.touched(step);
        final boolean now = !typed && (pad || !asks.equals(new Asked()));
        return new Flier(keys.stepped(step, seconds), asks, now, new Help(step).helped(now));
    }

    @Override
    public List<Event<Machine>> tells() {
        return List.of(asked(), helped);
    }

    Asked asked() {
        return pad ? sticks : keys.asked();
    }

    @Override
    public void read(final Pass pass, final Overlay.Over over, final Seen seen) {
        new FlightReadout().drawn(pass, over, seen.now(), seen.fed(), seen.why(), seen.view(), seen.high(), pad);
    }

    @Override
    public String said() {
        return pad ? "Flown by the controller" : "Flown by the keys";
    }
}
