package melons.innocent.powertrain.diesel;

import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.Camshaft;
import melons.innocent.powertrain.parts.HeadBolt;
import melons.innocent.powertrain.parts.PoppetValve;
import melons.innocent.powertrain.parts.RockerShaft;
import melons.innocent.powertrain.parts.ValveBridge;
import melons.innocent.powertrain.parts.ValveGuide;
import melons.innocent.powertrain.parts.ValveSeat;
import melons.innocent.powertrain.parts.ValveSpring;

import java.util.List;
import java.util.Optional;

/**
 * The heads of the diesels a truck may have ({@link TruckDiesels}), and what works their valves.
 *
 * <p>Published or listed for the six of 14.8 litres: four valves to a cylinder; two camshafts over the head, in a
 * housing apart from it, seven caps held by 28 bolts; a rocker shaft for the inlets and one for the exhausts, seven
 * bolts in each; 38 large head bolts. A parts seller's: an inlet valve 47.1 mm across and 240 long, its stem 9.46, its
 * seat at 20 degrees; the exhaust's 45.2, 246.5, 9.44 and 30, though which is which is only sure of the inlet's; the
 * rockers set 0.4 mm off the inlets and 0.6 off the exhausts. How far its valves lift and when, its camshafts' and its
 * rockers' sizes, where they lie and how its head is cast are not to be found, and are estimated here.
 */
public record TruckHeads() {

    private static final Made STEEL = new Made(Material.STEEL, true);
    private static final Made IRON = new Made(Material.IRON, true);
    private static final Made ALUMINIUM = new Made(Material.ALUMINIUM, true);
    /** How many flat sides what is small and round is round in, and what turns. */
    private static final int SMALL = 24;
    private static final int TURNS = 36;
    /** How high the head is; how high a spring reaches, its retainer on that; how thick a valve is at its edge. */
    private static final double HIGH = 16.4;
    private static final double SPRUNG = 22.4;
    private static final double EDGE = 0.25;
    /** How far a valve's slope goes in, and how thick the ring it shuts on is outside it. */
    private static final double SLOPE = 0.35;

    /** The six of 14.8 litres's. */
    public TopFigures six() {
        return new TopFigures(row(2.355, 24, 0.473, 20, new ValveTimes(345, 570, 1.35), 0.04),
                row(2.26, 24.65, 0.472, 30, new ValveTimes(130, 375, 1.3), 0.06),
                new TopFigures.Valves(2.95, new ValveGuide(7.2, HIGH + 0.6, 0.75, 0.49, SMALL, IRON),
                        new ValveSpring(1.5, 0.23, 7, SPRUNG - HIGH, STEEL),
                        new ValveBridge(2.95, 0.9, 1.1, 0.8, SMALL, STEEL), 25.9),
                new TopFigures.Rockers(new RockerShaft(1.35, 0.5, 0.95, 2.3, SMALL, STEEL), 5.25, 4.6, 35, 0.9, 1.1,
                        new Spot(2, 4), 0.45, 1.8, new Spot(1.4, 0.6), 0.75, 0.5, SMALL, STEEL),
                new TopFigures.Cams(-0.5, 2.2, 2, new Spot(2.4, 2.6), 1.7, new Camshaft.Length(-2.6, -1.4, 3.2), 1,
                        180, TURNS, STEEL),
                head(), housing(), new HeadBolt(1.35, 1.6, 0.75, 25.5, SMALL, STEEL),
                new TruckBrakes().six());
    }

    /** Valves {@code radius} round and {@code tall}, shutting at {@code slope} degrees. */
    private TopFigures.Row row(final double radius, final double tall, final double stem, final double slope,
                               final ValveTimes times, final double lash) {
        final double rise = SLOPE * Math.tan(Math.toRadians(slope));
        final PoppetValve valve = new PoppetValve(radius, EDGE, new PoppetValve.Swept(List.of(
                new Spot(EDGE + rise, radius - SLOPE), new Spot(EDGE + rise + 0.25, 1.25),
                new Spot(EDGE + rise + 0.8, 0.8), new Spot(EDGE + rise + 1.8, stem))), stem, tall,
                new PoppetValve.Collar(SPRUNG, SPRUNG + 0.5, 1.75), Optional.empty(), SMALL, STEEL);
        return new TopFigures.Row(valve, new ValveSeat(radius, EDGE, 0.02, new Spot(rise, SLOPE), SLOPE, 1, SMALL,
                STEEL), times, lash);
    }

    private HeadCasting head() {
        return new HeadCasting(13.2, HIGH, new Spot(0.9, 1.2), 1.8, 1.4,
                new HeadCasting.Wells(0.8, 1.2, 13, 0.6, 1.75, 0.4), new Spot(7.4, 1.3),
                new HeadCasting.Injector(0.45, 1.3, 1.6, new HeadCasting.Feed(12.5, 0.55, 1)),
                new HeadCasting.Port(2.2, 4.5, 1.6, 7, 1.1, 0.3), 14.25, IRON);
    }

    private HousingCasting housing() {
        return new HousingCasting(14.8, 0.9, new Spot(12.3, 13.2), 0.6, 2.3, 2.6, 0.03,
                new HousingCasting.Cap(2.2, new Spot(3.5, 2.35), new Spot(1.6, 4.6), new Spot(5.6, 13.6),
                        new Spot(0.9, 1)), ALUMINIUM);
    }
}
