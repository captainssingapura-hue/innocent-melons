package melons.innocent.demos.roads.ride;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;

import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.device.Pass;
import melons.innocent.core.flying.Controls;
import melons.innocent.core.flying.Flight;

/**
 * What whoever flies an aeroplane reads, over the picture low on its left on a shade: its flight display, and under
 * that its power and its flaps, how its engine runs and what is left to burn. Along the top, which key does what.
 */
record WingReadout() {

    private static final double LINE = 0.05;
    private static final double SMALL = 0.034;
    /** Lower than this, in metres, it is about to touch. */
    private static final double LOW = 45;
    private static final String KEYS = "W S CLIMB  A D TURN  UP DOWN SPEED"
            + "  P AUTOPILOT, TWICE: WHOLE FLIGHT  R N B AGAIN  V VIEW";
    private static final String STICKS =
            "FLOWN BY THE CONTROLLER  A AUTOPILOT, TWICE: WHOLE FLIGHT  Y VIEW  BACK AGAIN  RIGHT STICK IN:" +
                    " LOOK AHEAD  MENU PAUSES";

    /** It, by {@code pass} over {@code over}: what is {@code seen}, flown by {@code pilot}. */
    void drawn(final Pass pass, final Overlay.Over over, final AtControls.Seen seen, final Pilot pilot) {
        final Pen pen = new Pen(pass, over);
        final double left = -over.aspect() + 0.05;
        final double foot = -0.94;
        final Controls controls = seen.now().controls();
        final List<String> lines = new ArrayList<>(List.of(seen.fed().petrol(), seen.fed().engine(),
                String.format(Locale.ROOT, "Power %3.0f%%  ", 100 * controls.power()) + (controls.pushes() > 0.5
                        ? "pushing back  " : "") + seen.fed().gives(seen.now())
                        + (folds(seen.now()) ? "" : "  " + lifting(seen.now()))));
        if (folds(seen.now())) {
            lines.add(lifting(seen.now()) + legs(seen.now()) + spoils(seen.now()));
        }
        pilot.ramp().map(Ramp::said).ifPresent(lines::add);
        final double top = foot + lines.size() * LINE;
        over.shade(pass, left - 0.02, foot - 0.03, left + FlightDisplay.WIDE, top + FlightDisplay.TALL);
        for (int line = 0; line < lines.size(); line++) {
            pen.text(lines.get(line).toUpperCase(Locale.ROOT), left, foot + line * LINE, line == 1 && !seen.fed().runs()
                    ? pen.amber() : pen.light());
        }
        new FlightDisplay(left, top - 0.02).drawn(pen, seen, pilot);
        final String from = seen.view().said().toUpperCase(Locale.ROOT);
        over.text(pass, from, over.aspect() - 0.06 - over.wide(from, 0.042), foot, 0.042, pen.light());
        final String keys = (pilot.pad() ? STICKS : KEYS) + (pilot.ramp().isEmpty() ? "" : pilot.pad() ?
                "  LEFT STICK IN: RAMP" : "  H RAMP");
        over.text(pass, keys, -over.wide(keys, SMALL) / 2, 0.92, SMALL, pen.light().times(0.7));
    }

    private boolean folds(final Flight now) {
        return now.craft().legs().stream().anyMatch(leg -> leg.leg().folds().isPresent());
    }

    /** How far its spoilers are open, where they are. */
    private String spoils(final Flight now) {
        final double open = now.controls().spoils();
        return open > 0.05 ? String.format(Locale.ROOT, "  spoilers %3.0f%%", 100 * open) : "";
    }

    /** Where its legs are, that fold. */
    private String legs(final Flight now) {
        final double down = now.controls().legs();
        return down >= 1 ? "  gear down"
                : down > 0 ? "  gear moving" : low(now) ? "  GEAR STILL UP" : "  gear up";
    }

    /** Whether it comes down near the ground. */
    private boolean low(final Flight now) {
        return now.moves().goes().up() < -1 && now.below().filter(near -> near.far() < LOW).isPresent();
    }

    /** How far its flaps are down, or how fast the rotor it has for its wings goes round. */
    private String lifting(final Flight now) {
        final OptionalDouble turns = now.blown();
        return turns.isPresent() ? String.format(Locale.ROOT, "rotor %3.0f rpm", turns.getAsDouble()) : String.format(
                Locale.ROOT, "flaps %3.0f%%", 100 * now.controls().flaps());
    }
}
