package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.MovedBy;
import melons.innocent.core.flying.Slung;
import melons.innocent.core.flying.Why;

import java.util.Locale;

/**
 * What whoever flies an aircraft reads, over the picture low on its left on a shade: how fast it goes; how high it is
 * over what is under it, and how fast it climbs; how fast its rotors turn and how much power they take; and whether it
 * stands; how its engine runs, what is in its battery and what is left to burn. Along the top, which key does what.
 */
record FlightReadout() {

    private static final double LETTER = 0.042;
    private static final double LARGE = 0.08;
    private static final double LINE = 0.06;
    private static final String KEYS = "W UP  S DOWN  A D TURN  ARROWS GO  H HOOK  P BY ITSELF"
            + "  R UPRIGHT  N NEAREST SPOT  B START  V VIEW  C AHEAD";

    private static final String STICKS =
            "FLOWN BY THE CONTROLLER  Y VIEW  X UPRIGHT  A BY ITSELF  B NEAREST SPOT  BACK START" +
                    "  LEFT STICK IN: HOOK  RIGHT: LOOK AHEAD  MENU PAUSES";

    /**
     * It, by {@code pass} over {@code over}, of {@code now}, its power from {@code fed}, so {@code high} over what is
     * under it, in metres; flown by a controller where {@code pad}, or by the keys, or by itself, which it {@code
     * does}.
     */
    void drawn(final Pass pass, final Overlay.Over over, final Flight now, final Fuelled fed,
               final Why why, final View view, final double high, final boolean pad, final String does) {
        final Vec3 light = new Vec3(0.92, 0.95, 0.97);
        final Vec3 amber = new Vec3(1, 0.72, 0.2);
        final double left = -over.aspect() + 0.06;
        final double foot = -0.92;
        over.shade(pass, left - 0.03, foot - 0.03, left + 1.05, foot + 7 * LINE + LARGE);
        over.text(pass, String.format(Locale.ROOT, "%3.0f KM/H", now.moves().goes().length() * 3.6), left, foot + 6
                * LINE, LARGE, light);
        over.text(pass, String.format(Locale.ROOT, "UP %3.0f M  %+4.1f M/S", high, now.moves().goes().up()), left, foot
                + 5 * LINE, LETTER, light);
        now.slung().ifPresent(slung -> load(pass, over, slung, left, foot + 6 * LINE + LARGE + 0.05));
        final double share = now.watts() / now.craft().watts();
        over.text(pass, String.format(Locale.ROOT, "ROTORS %4.0f RPM  %3.0f KW", now.rpm(), now.watts() / 1_000), left,
                foot + 4 * LINE, LETTER, share > 0.97 ? amber : light);
        over.text(pass, fed.engine().toUpperCase(Locale.ROOT), left, foot + 3 * LINE, LETTER, fed.runs() ? light :
                amber);
        over.text(pass, fed.battery().toUpperCase(Locale.ROOT), left, foot + 2 * LINE, LETTER, fed.fails() ? amber
                : light);
        over.text(pass, fed.petrol().toUpperCase(Locale.ROOT), left, foot + LINE, LETTER, light);
        final boolean scrapes = why instanceof Why.Worked worked && worked.scrapes() > 0;
        over.text(pass, now.stands() ? "STANDING" : scrapes ? "TOUCHING" : does.toUpperCase(Locale.ROOT), left, foot,
                LETTER, now.stands() || !scrapes ? light : amber);
        final String from = view.said().toUpperCase(Locale.ROOT);
        over.text(pass, from, over.aspect() - 0.06 - over.wide(from, LETTER), foot, LETTER, light);
        final String keys = keys(pad ? STICKS : KEYS, !(now.craft().by() instanceof MovedBy.Swivelled
                || now.craft().by() instanceof MovedBy.Floating));
        over.text(pass, keys, -over.wide(keys, LETTER * 0.8) / 2, 0.92, LETTER * 0.8, light.times(0.7));
    }

    /** {@code all} of them, without the one for a hook where it has none. */
    private String keys(final String all, final boolean hooks) {
        return hooks ? all : all.replace("  H HOOK", "").replace("LEFT STICK IN: HOOK  RIGHT:", "RIGHT STICK IN:");
    }

    /** What is on its hook or was let go, by {@code pass} from {@code left}, over all else: how heavy, and how high. */
    private void load(final Pass pass, final Overlay.Over over, final Slung slung, final double left, final double
            foot) {
        over.shade(pass, left - 0.03, foot - 0.03, left + 1.05, foot + LETTER + 0.02);
        final boolean stands = slung.high() < 0.1;
        over.text(pass, String.format(Locale.ROOT, "%s %.1f T  %s", slung.on() ? "ON ITS HOOK" : "LET GO", slung.load()
                .mass() / 1_000, stands ? "STANDING" : slung.high() < 1_000 ? String.format(Locale.ROOT, "%.1f M UP",
                        slung.high()) : "CLEAR"), left, foot, LETTER, slung.on() ? new Vec3(0.92, 0.95, 0.97) : new
                                Vec3(0.65, 0.68, 0.7));
    }
}
