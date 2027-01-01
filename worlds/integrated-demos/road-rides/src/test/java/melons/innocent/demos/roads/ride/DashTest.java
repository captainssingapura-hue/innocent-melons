package melons.innocent.demos.roads.ride;

import melons.innocent.parts.panels.Fitting;
import java.util.Map;
import com.example.fxsuite.existence.Vehicles;
import java.util.List;
import java.util.Optional;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.onboard.Airstrip;
import melons.innocent.core.onboard.By;
import melons.innocent.core.onboard.Onboard;
import melons.innocent.core.onboard.Trip;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An aircraft's dashboard, worked by the mouse while the run stands still, and flown by what was set on it. */
class DashTest {

    private Aircraft there() {
        final Airstrip.Use use = new Airstrip.Use(0.06, true, true);
        return new Aircraft(new Vehicles.Aeroplane()).among(new Strips(List.of(new Airstrip("Main", new Spot(0, 0, 0),
                new Spot(0, 0, 900), 30, use, use))));
    }

    private Onboard onboard(final AtDash at) {
        return ((Pilot) at.now().flier()).onboard();
    }

    private Optional<Hop> hop(final AtDash at) {
        return ((Flier) at.now().flier()).hop();
    }

    @Test
    void aKnobTurnedShowsSoAtOnceAndIsFlownOnceTheRunGoesOn() {
        final AtDash at = new AtDash(new Aircraft(new Vehicles.Aeroplane()));
        at.flown(2);
        at.clicked("heading", 4);
        assertEquals("020", at.said("heading"));
        assertEquals(0, Math.toDegrees(onboard(at).held().heading()), 1, "not before");
        at.flown(20);
        final Spot ahead = at.now().it().ahead();
        assertEquals(20, Math.toDegrees(Math.atan2(ahead.across(), ahead.along())), 3);
        at.clicked("autopilot", 1);
        at.flown(1);
        assertEquals(By.HELPED, onboard(at).by());
        at.clicked("autopilot", 1);
        at.flown(1);
        assertEquals(By.ITSELF, onboard(at).by());
    }

    @Test
    void onTheGroundItIsOnlyToldWhatToHoldAndAWholeFlightIsFlownSoAndLandsWhereItWasSet() {
        final AtDash at = new AtDash(there());
        at.flown(3);
        final Spot stood = at.at();
        at.clicked("height", -2);
        assertEquals("200", at.said("height"));
        final String before = at.said("to");
        at.clicked("to", 1);
        final String other = at.said("to");
        assertTrue(!before.equals(other), "another way to land");
        at.flown(3);
        assertTrue(at.at().minus(stood).length() < 0.5, "it stands till it is sent");
        at.clicked("flight", 1);
        assertTrue(at.lit("flight"));
        at.flown(24);
        assertEquals(By.WHOLE, onboard(at).by());
        assertEquals(other, onboard(at).journey().orElseThrow().route().to().called());
        assertEquals(200, onboard(at).journey().orElseThrow().route().high(), 2);
        assertTrue(at.at().minus(stood).length() > 400, "on its way");
    }

    /** Begun in the air, where there is nothing to land on. */
    @Test
    void anAirlinersLeversClickFromPlaceToPlaceAndStandWhereTheyAreSetTillTheyAreGivenBack() {
        final AtDash at = new AtDash((Aircraft) new CarAsked().offRoad("airliner"));
        at.flown(1);
        assertEquals("itself: up", at.now().wires(0).get("flaps").shows().said());
        at.clicked("speed", -200);
        at.flown(25);
        at.clicked("flaps", 4);
        assertEquals("10", at.said("flaps"));
        at.clicked("legs", 2);
        assertEquals("down", at.said("legs"));
        at.flown(20);
        final melons.innocent.core.flying.Controls is = at.now().now().controls();
        assertEquals(0.25, is.flaps(), 1e-6);
        assertEquals(1, is.legs(), 1e-6);
        at.clicked("legs", -1);
        at.flown(12);
        assertEquals(0, at.now().now().controls().legs(), 1e-6);
        at.clicked("flaps", -4);
        assertTrue(at.said("flaps").startsWith("itself"), at.said("flaps"));
    }

    @Test
    void anAirlinersJetsAreReadEachByItself() {
        final AtDash at = new AtDash((Aircraft) new CarAsked().offRoad("airliner"));
        at.flown(2);
        final Map<String, Wire> wires = at.now().wires(0);
        assertTrue(wires.get("fan 2").shows().share() > 0.2 && !wires.get("fails 2").shows().lit());
        at.clicked("height", 20);
        assertTrue(Double.parseDouble(at.said("height")) > 4_000, at.said("height"));
        assertTrue(wires.get("weighs").shows().said().startsWith("65.0"), wires.get("weighs").shows().said());
        final List<String> all = new CarAsked().offRoad("airliner").dashboard().orElseThrow().panels().stream().flatMap(
                on -> on.panel().fittings().stream()).map(Fitting::wired).filter(one -> !one.equals("flight") &&
                        !one.equals("to"))
                .toList();
        assertTrue(wires.keySet().containsAll(all), () -> all + " of " + wires.keySet());
    }

    @Test
    void fourJetsAreReadEachByItself() {
        final AtDash at = new AtDash((Aircraft) new CarAsked().offRoad("747"));
        at.flown(2);
        final Map<String, Wire> wires = at.now().wires(0);
        assertTrue(wires.get("fan 4").shows().share() > 0.2 && !wires.get("fails 4").shows().lit());
        final List<String> all = new CarAsked().offRoad("747").dashboard().orElseThrow().panels().stream().flatMap(on ->
                on.panel().fittings().stream()).map(Fitting::wired).toList();
        assertTrue(all.containsAll(List.of("fan 3", "heat 4", "fails 3")) && !wires.containsKey("fan 5"));
    }

    @Test
    void besideWhatAHandWorksNothingIs() {
        final AtDash at = new AtDash(new Aircraft(new Vehicles.Aeroplane()));
        at.flown(1);
        assertFalse(at.pressed(0, 0.9));
        final double held = onboard(at).held().high();
        at.flown(1);
        assertEquals(held, onboard(at).held().high(), 1e-9);
    }

    @Test
    void aHelicopterIsSentAndSetOtherwiseOnItsWayAndTakenBack() {
        final AtDash at = new AtDash((Aircraft) new CarAsked().offRoad("helicopter"));
        at.flown(1);
        at.clicked("heading", 18);
        at.clicked("to", 1);
        assertEquals("3 km on", at.said("to"));
        at.flown(3);
        assertTrue(hop(at).isEmpty() && at.at().up() < 1, "it stands till it is sent");
        at.clicked("flight", 1);
        assertTrue(at.lit("flight"));
        at.flown(10);
        final Trip trip = hop(at).orElseThrow().trip();
        assertEquals(3_000, trip.to().across(), 30, "to the east");
        assertEquals(60, trip.over(), 1e-9);
        at.clicked("height", 4);
        at.flown(1);
        assertEquals(100, hop(at).orElseThrow().trip().over(), 1e-9);
        assertEquals(trip.to(), hop(at).orElseThrow().trip().to());
        at.clicked("land", 1);
        at.flown(1);
        assertTrue(hop(at).orElseThrow().trip().to().minus(at.at()).length() < 100, "down where it is");
        at.clicked("flight", 1);
        at.flown(1);
        assertTrue(hop(at).isEmpty(), "whoever sits in it has it");
    }

    @Test
    void howMuchIsDoneForWhoeverFliesItIsChosenOnItToo() {
        final AtDash at = new AtDash((Aircraft) new CarAsked().offRoad("helicopter"));
        at.flown(1);
        assertEquals("as suits", at.now().wires(0).get("over").shows().said());
        at.clicked("over", -1);
        at.flown(1);
        assertEquals("it leans", at.now().wires(0).get("over").shows().said());
        assertEquals(new Help(3, 0, 0).helped(false), ((Flier) at.now().flier()).helped());
    }
}
