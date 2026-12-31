package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Pointing;
import melons.innocent.parts.panels.DashboardSheet;
import melons.innocent.parts.panels.DashboardSheet.Touched;
import melons.innocent.parts.panels.Fitting;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The dashboard of what is driven, before whoever drives it while the run stands still, and worked by the mouse: a
 * button or a switch by a click, a knob by a click on its right half or its left, a lever by a click over its handle or
 * under it, and both by the wheel. What is worked shows
 * so at once, and is told to the next step the run takes, as a key is.
 */
final class Dash {

    private final Controls controls;
    private final Map<String, Wire> worked = new HashMap<>();
    private Map<String, Wire> wires = Map.of();
    private Optional<Shown> shown = Optional.empty();

    Dash(final Controls controls) {
        this.controls = controls;
    }

    /**
     * It as a picture shows it.
     *
     * @param sheet what is fitted where
     * @param shows how each wire stands, by its name
     * @param under what the pointer is on, that a hand works
     */
    record Shown(DashboardSheet sheet, Map<String, Wire.Shows> shows, Optional<Touched> under) {
    }

    /** Before whoever drives, or not. */
    Optional<Shown> shown() {
        return shown;
    }

    /** It left for another: what was worked on it and not yet told is not told. */
    void left() {
        worked.clear();
        shown = Optional.empty();
    }

    /** The mouse over it, so; or the run going on, told what has been worked. */
    void stopped(final Optional<Pointing> by, final Optional<DashboardSheet> sheet, final Map<String, Wire> now) {
        if (by.isEmpty() || sheet.isEmpty()) {
            if (shown.isPresent()) {
                controls.worked(worked.keySet().stream().sorted().flatMap(name -> worked.get(name).told(wires.get(
                        name)).stream()).toList());
                worked.clear();
                shown = Optional.empty();
            }
            return;
        }
        wires = now;
        final Pointing pointing = by.orElseThrow();
        final Optional<Touched> under = new DashPlaced(sheet.orElseThrow(), pointing.aspect()).at(pointing.across(),
                pointing.up()).filter( touched -> touched.fitting().sort().worked() &&
                        now.containsKey(touched.fitting().wired()));
        under.ifPresent(touched -> worked(touched, pointing));
        final Map<String, Wire.Shows> shows = new HashMap<>();
        now.forEach((name, wire) -> shows.put(name, worked.getOrDefault(name, wire).shows()));
        shown = Optional.of(new Shown(sheet.orElseThrow(), Map.copyOf(shows), under));
    }

    private void worked(final Touched touched, final Pointing pointing) {
        final String name = touched.fitting().wired();
        final Wire now = worked.getOrDefault(name, wires.get(name));
        final int wheel = (int) Math.signum(pointing.turned()) * (int) Math.ceil(Math.abs(pointing.turned()));
        final int by = switch (touched.fitting().sort()) {
            case KNOB -> !pointing.clicked() ? wheel : touched.aside() < 0 ? -1 : 1;
            // it goes towards where it is clicked, and up its slot as the wheel is turned away
            case LEVER -> !pointing.clicked() ? -wheel : touched.over() > touched.fitting().slid(now.shows().share())
                    ? -1 : 1;
            default -> pointing.clicked() ? 1 : 0;
        };
        if (by != 0) {
            worked.put(name, now.worked(by));
        }
    }
}
