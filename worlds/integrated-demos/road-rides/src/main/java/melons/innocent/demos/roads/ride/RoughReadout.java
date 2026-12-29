package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.driving.Drive;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Behind;
import melons.innocent.core.offroad.Corner;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.offroad.Wheel;
import melons.innocent.core.offroad.Why;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * What the driver of a car off the road reads, over the picture low on its left on a shade: how fast it goes, its gear
 * and revs; how steeply it climbs, and leans to its right; how well its tyres hold on what they are on; whether it
 * scrapes on anything; and what each of its wheels carries, as a bar each, amber where its tyre slides. Along the top,
 * which key does what; and under that on the right, on a course, which that is, how long its lap goes on for, the
 * last one and the best.
 */
record RoughReadout() {

    private static final double LETTER = 0.042;
    private static final double LARGE = 0.08;
    private static final double LINE = 0.06;
    private static final double BAR = 0.05;
    private static final double MOST = 2;
    private static final String FLYING = "W POWER, AND UP  LET GO, LEVEL  S DOWN, AND BRAKE  A D TURN  R UPRIGHT"
            + "  N NEAREST SPOT  B START  V VIEW  ARROWS LOOK  C AHEAD";
    private static final String KEYS = "W THROTTLE  S BRAKE, BACK  A D STEER  SPACE HANDBRAKE  R UPRIGHT"
            + "  N NEAREST SPOT  B START  V VIEW  ARROWS LOOK  C AHEAD";

    /**
     * It, by {@code pass} over {@code over}, of {@code now}, its engine as {@code drive} has it, the view and its
     * {@code laps}; so {@code high} over what is under it, in metres.
     */
    void drawn(final Pass pass, final Overlay.Over over, final Rough now, final Drive drive, final Why why,
               final View view, final Optional<Laps> laps, final double high) {
        final Vec3 light = new Vec3(0.92, 0.95, 0.97);
        final Vec3 amber = new Vec3(1, 0.72, 0.2);
        final double left = -over.aspect() + 0.06;
        final double foot = -0.92;
        over.shade(pass, left - 0.03, foot - 0.03, left + 1.25, foot + 5 * LINE + LARGE);
        over.text(pass, String.format(Locale.ROOT, "%3.0f KM/H", now.moves().goes().length() * 3.6), left, foot + 4
                * LINE, LARGE, light);
        over.text(pass, String.format(Locale.ROOT, "GEAR %s  %5.0f RPM", now.asked().drive() < 0 ? "R" : drive.gear(),
                drive.rpm()), left, foot + 3 * LINE, LETTER, light);
        final double climbs = Math.toDegrees(Math.asin(Math.clamp(now.ahead().up(), -1, 1)));
        final double leans = Math.toDegrees(Math.asin(Math.clamp(-now.over().cross(now.ahead()).up(), -1, 1)));
        over.text(pass, String.format(Locale.ROOT, "CLIMBS %3.0f  LEANS %3.0f", climbs, leans), left, foot + 2 * LINE,
                LETTER, light);
        over.text(pass, holds(now), left, foot + LINE, LETTER, light);
        over.text(pass, why instanceof Why.Worked worked && worked.scrapes() > 0 ? "BODYWORK SCRAPING" : "", left, foot,
                LETTER, amber);
        loads(pass, over, now, left + 0.95, foot + LINE, light, amber);
        laps.filter(Laps::any).ifPresent(all -> timed(pass, over, all, light));
        now.behind().ifPresent(behind -> trailer(pass, over, now, behind, left, foot + 5 * LINE + LARGE + 0.02, light,
                amber));
        now.rotor().ifPresent(rotor -> strip(pass, over, String.format(Locale.ROOT,
                "ROTOR %3.0f  UP %3.0f M  %+4.1f M/S", rotor.rpm(), high, now.moves().goes().up()), left, foot + 5 *
                        LINE + LARGE + 0.02, light));
        final String keys = now.rotor().isPresent() ? FLYING : KEYS;
        final String from = view.said().toUpperCase(Locale.ROOT);
        over.text(pass, from, over.aspect() - 0.06 - over.wide(from, LETTER), foot, LETTER, light);
        over.text(pass, keys, -over.wide(keys, LETTER * 0.8) / 2, 0.92, LETTER * 0.8, light.times(0.7));
    }

    /** How far round what it draws is, over all the rest; amber, near where that comes to it. */
    private void trailer(final Pass pass, final Overlay.Over over, final Rough now, final Behind behind,
                         final double left, final double foot, final Vec3 light, final Vec3 amber) {
        final double swung = behind.swung(now);
        strip(pass, over, String.format(Locale.ROOT, "TRAILER %3.0f %s", Math.toDegrees(Math.abs(swung)),
                Math.abs(swung) < 0.01 ? "STRAIGHT" : swung > 0 ? "TO ITS LEFT" : "TO ITS RIGHT"), left, foot,
                        Math.abs(swung) > 0.6 * behind.by() .swings() ? amber : light);
    }

    /** One line more, over all the rest. */
    private void strip(final Pass pass, final Overlay.Over over, final String line, final double left, final double
                       foot, final Vec3 light) {
        over.shade(pass, left - 0.03, foot - 0.05, left + 1.25, foot + LETTER + 0.02);
        over.text(pass, line, left, foot, LETTER, light);
    }

    private void timed(final Pass pass, final Overlay.Over over, final Laps laps, final Vec3 light) {
        final double left = over.aspect() - 0.06 - 0.95;
        final double top = 0.74;
        final List<String> gone = laps.gone();
        over.shade(pass, left - 0.03, top - 0.03 - gone.size() * LINE, over.aspect() - 0.04, top + 2 * LINE + 0.02);
        over.text(pass, laps.course().name().toUpperCase(Locale.ROOT), left, top + LINE + 0.01, LETTER * 0.8, light
                .times(0.7));
        over.text(pass, laps.now().toUpperCase(Locale.ROOT), left, top, LETTER * 1.2, light);
        for (int k = 0; k < gone.size(); k++) {
            over.text(pass, gone.get(k).toUpperCase(Locale.ROOT), left, top - (k + 1) * LINE, LETTER, light);
        }
    }

    private String holds(final Rough now) {
        return now.standing() == 0 ? "OFF THE GROUND" : String.format(Locale.ROOT, "TYRES HOLD %2.0f%%", 100 * now
                .wheels().stream().filter(Wheel::stands).mapToDouble(wheel -> wheel.hold().grip()).average().orElse(0));
    }

    /** A bar for each wheel, each axle over the ones behind it, from ({@code x}, {@code y}); the more, the lower. */
    private void loads(final Pass pass, final Overlay.Over over, final Rough now, final double x, final double y,
                       final Vec3 light, final Vec3 amber) {
        final List<Corner> corners = now.build().corners();
        final List<Double> rows = corners.stream().map(corner -> corner.at().along()).distinct().sorted().toList();
        for (int k = 0; k < corners.size(); k++) {
            final Wheel wheel = now.wheels().get(k);
            final Spot at = corners.get(k).at();
            final double share = Math.min(MOST, wheel.load() / corners.get(k).usual());
            final List<Double> beside = corners.stream().map(Corner::at).filter(one -> one.along() == at.along()).map(
                    Spot::across).sorted().toList();
            // one by itself where it is: in line with others like it, or out to one side
            final double across = x + 0.12 * (beside.size() > 1 ? beside.indexOf(at.across()) / (beside.size() - 1.0)
                    : at.across() > 0.5 ? 1 : 0);
            final double up = y + 4 * LINE / rows.size() * rows.indexOf(at.along());
            over.line(pass, across, up, across, up + 2 * BAR / rows.size() * share, 0.03, wheel.slides() > 1 ? amber
                    : light);
        }
    }
}
