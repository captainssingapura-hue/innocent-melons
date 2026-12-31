package melons.innocent.demos.roads.ride;

import com.example.fxsuite.existence.Vehicles;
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
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.onboard.Airstrip;
import melons.innocent.core.onboard.By;
import melons.innocent.core.onboard.Onboard;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.tick.Tick;
import melons.innocent.grounds.walk.Stacked;
import melons.innocent.parts.panels.DashboardSheet;
import melons.innocent.parts.panels.Fitting;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An aeroplane's dashboard, worked by the mouse while the run stands still, and flown by what was set on it. */
class DashTest {

    private static final double ASPECT = 16.0 / 9;

    private final Aircraft craft = new Aircraft(new Vehicles.Aeroplane());
    private final Airstrip.Use use = new Airstrip.Use(0.06, true, true);
    private final Aircraft there = craft.among(new Strips(List.of(new Airstrip("Main", new Spot(0, 0, 0), new Spot(0, 0,
            900), 30, use, use))));
    private final Controls controls = new Controls(new Garage(craft));
    private final Dash dash = new Dash(controls);
    private Aloft now = begun(craft);

    private Aloft begun(final Aircraft one) {
        return new Aloft(one, new SetDown(one, new Frame(), false, around(), (x, z) -> 0).first());
    }

    private Around around() {
        final Scene level = new Scene().changes().rooted(Stacked.LAND, new Plain(new Bounds(new Spot(-1e6, -1e3, -1e6),
                new Spot(1e6, 0, 1e6))), new Frame()).scene();
        return new Around(() -> level, new Touches().table(), controls, new GroundIs("dry"));
    }

    private void flown(final int seconds) {
        dash.stopped(Optional.empty(), craft.dashboard(), Map.of());
        for (int step = 0; step < seconds * Ridable.RATE; step++) {
            now = now.stepped(controls.with(new Step(Set.of(), List.of(), 0, 0, false, 0, 0, false, new Sticks())),
                    around(), new Tick(step, Ridable.RATE));
        }
    }

    /** The mouse on the right or the left half of what {@code wired} names, its button pressed so many times. */
    private void clicked(final String wired, final int times) {
        final DashboardSheet sheet = craft.dashboard().orElseThrow();
        final DashPlaced placed = new DashPlaced(sheet, ASPECT);
        for (final DashboardSheet.Placed on : sheet.panels()) {
            for (final Fitting one : on.panel().fittings()) {
                if (one.wired().equals(wired) && one.sort().worked()) {
                    final double across = on.across() + one.across() + Math.signum(times) * one.wide() / 4;
                    IntStream.range(0, Math.abs(times)).forEach(each -> dash.stopped(Optional.of(new Pointing(across
                            * placed.size(), placed.up() + one.up() * placed.size(), ASPECT, true, 0)), craft
                                    .dashboard(), now.wires(0)));
                }
            }
        }
    }

    private String said(final String wired) {
        return dash.shown().orElseThrow().shows().get(wired).said();
    }

    private Onboard onboard() {
        return ((Pilot) now.flier()).onboard();
    }

    @Test
    void aKnobTurnedShowsSoAtOnceAndIsFlownOnceTheRunGoesOn() {
        flown(2);
        clicked("heading", 4);
        assertEquals("020", said("heading"));
        assertEquals(0, Math.toDegrees(onboard().held().heading()), 1, "not before");
        flown(20);
        final Spot ahead = now.it().ahead();
        assertEquals(20, Math.toDegrees(Math.atan2(ahead.across(), ahead.along())), 3);
        clicked("autopilot", 1);
        flown(1);
        assertEquals(By.HELPED, onboard().by());
        clicked("autopilot", 1);
        flown(1);
        assertEquals(By.ITSELF, onboard().by());
    }

    @Test
    void onTheGroundItIsOnlyToldWhatToHoldAndAWholeFlightIsFlownSoAndLandsWhereItWasSet() {
        now = begun(there);
        flown(3);
        final Spot stood = now.it().nought();
        clicked("height", -2);
        assertEquals("200", said("height"));
        final String before = said("to");
        clicked("to", 1);
        final String other = said("to");
        assertTrue(!before.equals(other), "another way to land");
        flown(3);
        assertTrue(now.it().nought().minus(stood).length() < 0.5, "it stands till it is sent");
        clicked("flight", 1);
        assertTrue(dash.shown().orElseThrow().shows().get("flight").lit());
        flown(24);
        assertEquals(By.WHOLE, onboard().by());
        assertEquals(other, onboard().journey().orElseThrow().route().to().called());
        assertEquals(200, onboard().journey().orElseThrow().route().high(), 2);
        assertTrue(now.it().nought().minus(stood).length() > 400, "on its way");
    }

    @Test
    void besideWhatAHandWorksNothingIs() {
        flown(1);
        dash.stopped(Optional.of(new Pointing(0, 0.9, ASPECT, true, 3)), craft.dashboard(), now.wires(0));
        assertTrue(dash.shown().orElseThrow().under().isEmpty());
        final double held = onboard().held().high();
        flown(1);
        assertEquals(held, onboard().held().high(), 1e-9);
    }
}
