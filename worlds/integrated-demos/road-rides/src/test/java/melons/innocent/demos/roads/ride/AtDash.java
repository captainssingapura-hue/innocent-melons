package melons.innocent.demos.roads.ride;

import com.example.fxsuite.texture.touch.Touches;
import com.example.fxsuite.vulkan.bench.Pointing;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.play.Sticks;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.tick.Tick;
import melons.innocent.grounds.walk.Stacked;
import melons.innocent.parts.panels.DashboardSheet;
import melons.innocent.parts.panels.Fitting;

/** An aircraft on level land, the dashboard of which is worked by the mouse while it stands still, in a test. */
final class AtDash {

    private static final double ASPECT = 16.0 / 9;

    private final Aircraft craft;
    private final Controls controls;
    private final Dash dash;
    private Aloft now;

    AtDash(final Aircraft craft) {
        this.craft = craft;
        this.controls = new Controls(new Garage(craft));
        this.dash = new Dash(controls);
        this.now = new Aloft(craft, new SetDown(craft, new Frame(), false, around(), (x, z) -> 0).first());
    }

    Aloft now() {
        return now;
    }

    Spot at() {
        return now.it().nought();
    }

    boolean lit(final String wired) {
        return dash.shown().orElseThrow().shows().get(wired).lit();
    }

    /** The mouse at a spot of the picture, its button pressed; whether it is on something that a hand works. */
    boolean pressed(final double across, final double up) {
        dash.stopped(Optional.of(new Pointing(across, up, ASPECT, true, 0)), craft.dashboard(), now.wires(0));
        return dash.shown().orElseThrow().under().isPresent();
    }

    private Around around() {
        final Scene level = new Scene().changes().rooted(Stacked.LAND, new Plain(new Bounds(new Spot(-1e6, -1e3, -1e6),
                new Spot(1e6, 0, 1e6))), new Frame()).scene();
        return new Around(() -> level, new Touches().table(), controls, new GroundIs("dry"));
    }

    void flown(final int seconds) {
        dash.stopped(Optional.empty(), craft.dashboard(), Map.of());
        for (int step = 0; step < seconds * Ridable.RATE; step++) {
            now = now.stepped(controls.with(new Step(Set.of(), List.of(), 0, 0, false, 0, 0, false, new Sticks())),
                    around(), new Tick(step, Ridable.RATE));
        }
    }

    /** The mouse on the right or the left half of what {@code wired} names, its button pressed so many times. */
    void clicked(final String wired, final int times) {
        final DashboardSheet sheet = craft.dashboard().orElseThrow();
        final DashPlaced placed = new DashPlaced(sheet, ASPECT);
        for (final DashboardSheet.Placed on : sheet.panels()) {
            for (final Fitting one : on.panel().fittings()) {
                if (one.wired().equals(wired) && one.sort().worked()) {
                    final boolean lever = one.sort() == Fitting.Sort.LEVER;
                    final double across = on.across() + one.across() + (lever ? 0 : Math.signum(times) * one.wide() /
                            4);
                    // a lever goes on towards its foot, clicked as far down as it goes, and back towards its top
                    final double up = on.up() + one.up() - (lever ? Math.signum(times) * 0.49 * one.high() : 0);
                    final Pointing there = new Pointing(across * placed.size(), placed.up() + up * placed.size(),
                            ASPECT, true, 0);
                    IntStream.range(0, Math.abs(times)).forEach(each -> dash.stopped(Optional.of(there), craft
                            .dashboard(), now.wires(0)));
                }
            }
        }
    }

    String said(final String wired) {
        return dash.shown().orElseThrow().shows().get(wired).said();
    }
}
