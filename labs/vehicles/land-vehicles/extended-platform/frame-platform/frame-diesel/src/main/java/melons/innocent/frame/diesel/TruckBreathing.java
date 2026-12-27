package melons.innocent.frame.diesel;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.engine.AirBox;
import melons.innocent.extended.engine.BandJoint;
import melons.innocent.extended.engine.BladedWheel;
import melons.innocent.extended.engine.EaredFlange;
import melons.innocent.extended.engine.FuelInjector;
import melons.innocent.extended.engine.FuelPiping;
import melons.innocent.extended.engine.PortRunner;
import melons.innocent.extended.engine.SplitFlange;
import melons.innocent.extended.engine.TurboManifold;
import melons.innocent.extended.engine.Turbocharger;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Spot;
import melons.innocent.vehiclelab.forms.Volute;

import java.util.List;

/**
 * What the diesels a truck may have ({@link TruckDiesels}) breathe and burn through.
 *
 * <p>Published for the six of 14.8 litres: its turbocharger is at its middle on its right, under its exhaust manifold's
 * middle piece, and its two halves' gas comes to that apart, not alike, some of the front half's branching off to be
 * cooled; its inlet manifold and its fuel are on its left; two pipes from its fuel pump. Measured from its maker's
 * drawing of that side: how far under the manifold the turbocharger's shaft is, how far apart its two sides are, and
 * where the branch ends. From parts sellers: that manifold in three pieces, 24 kg and 104 by 23 by 18 cm; a
 * turbocharger of 19 kg, or 32 of an older kind; an injector of 1.1 to 1.5 kg, 25 to 28 cm long. Measured by owners of
 * that older kind: an air wheel 65 mm across where its air comes in and 99 where it goes out, seven blades; a gas wheel
 * 87 across and 77. All else is estimated: their casings, how far out the shaft lies, the inlet manifold, how thick
 * walls are, and how the fuel's pipes run.
 */
public record TruckBreathing() {

    private static final Made STEEL = new Made(Material.STEEL, true);
    private static final Made IRON = new Made(Material.IRON, true);
    private static final Made ALUMINIUM = new Made(Material.ALUMINIUM, true);
    /** How many flat sides what is large and round is round in, and what is small. */
    private static final int LARGE = 48;
    private static final int SMALL = 20;
    /** A port at the head's side, as that is cast, and how far either side of its cylinder's middle it is. */
    private static final Section PORT = new Section(1.6, 7, 6);
    private static final double PORTS = 1.1;
    private static final double BETWEEN = 17.3;

    /** The six of 14.8 litres's. */
    public BreathingFigures six() {
        final SplitFlange flange = new SplitFlange(List.of(4.9, 3.6), 6, 0.8, 2.3, 1.4, 6);
        return new BreathingFigures(new TurboManifold(new PortRunner(PORT, PORTS, new Spot(5.2, 5), 1.5,
                new Section(3.8, 7, 6), new Section(4.2, 5, 3), 0.6, 24), 7.3, 3, 0.7, 5.5, flange,
                new Spot(15.8, 11.5), new TurboManifold.Tap(List.of(new Vec3(15.3, -1.4, 3), new Vec3(23.8, -5.2, -2.8),
                new Vec3(23.8, -7.5, -8.3), new Vec3(23.8, -7.5, -15.7)), 5, 0.5, joint()),
                new TurboManifold.Slip(4.2, 0.7, 0.05), 4, LARGE, IRON), turbo(flange), inlet(),
                new FuelInjector(List.of(new Spot(1.95, 0.4), new Spot(6, 0.95), new Spot(17.2, 1.25),
                        new Spot(22, 1.35), new Spot(26.2, 1.5)), 12.65, SMALL, STEEL), 0.15,
                new FuelPiping(new Spot(1.7, 0.5), new Spot(0.7, 1), new Spot(0.4, 0.2), 1.4, new Spot(0.95, 1.6),
                        new Spot(0.5, 0.15), new Spot(0.95, 1.3), 0.8, SMALL, STEEL),
                new BreathingFigures.Rail(new Spot(20.5, 15.6), 14, 102, List.of(37.0, 63.0, 91.0), 2, 15.2,
                        new Spot(16.7, 20.6), 10));
    }

    /** How what is cooled is taken on from the manifold: the cooler's own end is held the same way. */
    public BandJoint joint() {
        return new BandJoint(4.7, 0.4, new Spot(1.6, 0.25), new Spot(0.4, 4), LARGE, STEEL);
    }

    private Turbocharger turbo(final SplitFlange flange) {
        final BladedWheel gas = new BladedWheel(List.of(new Spot(0.25, 4.2), new Spot(0.5, 3), new Spot(1.2, 1.9),
                new Spot(2.3, 1.3), new Spot(3.3, 1.15)), List.of(new Spot(1.7, 4.35), new Spot(1.8, 4.2),
                new Spot(2.1, 3.97), new Spot(2.7, 3.87), new Spot(3.3, 3.85)), List.of(0.0, 0.0, 8.0, 25.0, 45.0),
                11, 0.14, 0.65, LARGE);
        final BladedWheel air = new BladedWheel(List.of(new Spot(0.2, 4.95), new Spot(0.5, 3.6), new Spot(1.3, 2.3),
                new Spot(2.6, 1.4), new Spot(3.9, 1)), List.of(new Spot(0.75, 4.95), new Spot(1, 4.5),
                new Spot(1.7, 3.7), new Spot(2.7, 3.3), new Spot(3.9, 3.25)), List.of(0.0, 12.0, 27.0, 42.0, 60.0),
                7, 0.09, 0.4, LARGE);
        return new Turbocharger(new Turbocharger.Side(gas, new Volute(5.3, 3.3, 1.2, 0.8, 315, 10.5,
                new Section(flange.high(), flange.across(), 6), 40, 24), 1.6, List.of(
                List.of(new Spot(1.78, 6.2), new Spot(1.78, 4.42), new Spot(1.9, 4.24), new Spot(2.2, 4.04),
                        new Spot(2.75, 3.93), new Spot(3.5, 3.92), new Spot(7, 4.6), new Spot(7, 5.8),
                        new Spot(6.4, 5.8), new Spot(6.4, 5.1), new Spot(3.6, 4.6), new Spot(2.9, 6.2)),
                List.of(new Spot(-0.7, 4.42), new Spot(-0.7, 6.2), new Spot(0.1, 6.2), new Spot(0.1, 4.42))), IRON,
                STEEL), new Turbocharger.Side(air, new Volute(7.4, 2.9, 0.9, 0.6, 315, 9.5, new Section(5.8), 40, 24),
                3.2, List.of(
                List.of(new Spot(0.82, 7.6), new Spot(0.82, 5.05), new Spot(1.06, 4.58), new Spot(1.75, 3.78),
                        new Spot(2.75, 3.38), new Spot(4.1, 3.33), new Spot(9, 4), new Spot(9, 4.6), new Spot(8.4, 4.6),
                        new Spot(5, 4.1), new Spot(3.4, 4.4), new Spot(2.4, 7.6)),
                List.of(new Spot(-0.9, 8.45), new Spot(-0.9, 9.1), new Spot(2.2, 9.1), new Spot(2.2, 8.45))),
                ALUMINIUM, ALUMINIUM), flange, new Turbocharger.Core(11, List.of(new Spot(0.1, 0.7),
                new Spot(0.1, 4.3), new Spot(0.7, 4.3), new Spot(0.7, 5.9), new Spot(1.5, 5.9), new Spot(1.7, 4),
                new Spot(9.8, 4), new Spot(10.1, 8.4), new Spot(10.9, 8.4), new Spot(10.9, 0.7)), new Spot(1.6, 5.6),
                IRON), new Turbocharger.Shaft(0.65, 0.4, new Spot(0.8, 0.9)), LARGE);
    }

    /** What shares its air out, narrower beside the fuel pump, its mouth ahead of its block. */
    private AirBox inlet() {
        final Section wide = new Section(9, 9.5, 5);
        return new AirBox(new PortRunner(PORT, PORTS, new Spot(BETWEEN / 2, 4.7), 1, new Section(3.8, 7, 6),
                new Section(5, 7, 6), 0.4, 24), List.of(place(5, 6, 7.5), place(22, 6.5, 8), place(35, 9, 9.5),
                place(98, 9, 9.5), new AirBox.Place(110, new Spot(8.3, 0), new Section(9.5)),
                new AirBox.Place(117, new Spot(8.3, 0), new Section(9.5))), new AirBox.Side(71, new Spot(17.8, 6.3),
                2.8, 0.4, 4.5, new EaredFlange(0.6, 1.3, 1, 0.45, 0.9, LARGE)), 0.4, new Spot(0.5, 0.6), LARGE,
                ALUMINIUM);
    }

    /** {@code wide} and {@code high} inside, as near its head all along. */
    private AirBox.Place place(final double along, final double wide, final double high) {
        return new AirBox.Place(along, new Spot(3.8 + wide / 2, 0), new Section(wide, high, 5));
    }
}
