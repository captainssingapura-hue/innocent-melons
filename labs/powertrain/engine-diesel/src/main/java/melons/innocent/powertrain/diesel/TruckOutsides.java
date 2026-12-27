package melons.innocent.powertrain.diesel;

import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.AirCompressor;
import melons.innocent.powertrain.parts.Flywheel;
import melons.innocent.powertrain.parts.FuelPump;
import melons.innocent.powertrain.parts.GearPump;
import melons.innocent.powertrain.parts.GearWheel;
import melons.innocent.powertrain.parts.StarterMotor;
import melons.innocent.powertrain.parts.StarterRing;

import java.util.List;

/**
 * What is outside the diesels a truck may have ({@link TruckDiesels}).
 *
 * <p>Published for the six of 14.8 litres: its compressor is behind on the left; its fuel's two pumps are bolted
 * together; and it is 1373 mm high. From parts sellers: a compressor of one cylinder, 92 by 54 mm, of about 20 kg; an
 * oil pump of about 5; a fuel pump of 17; a flywheel 40.7 mm thick, its starter's ring 160 teeth and 485.8 mm across
 * them, twelve bolts to the crank and twelve to a 17 in clutch, hollow 10 in across, 41 kg as sent; a housing of
 * aluminium, 24 kg; an oil pan deep in front, 1111 by 411 by 381 mm and 19 kg with its bolts, in plastic or
 * aluminium; how far back it is deep is chosen, to leave a front axle room under the rest. That housing is to a
 * standard, its size 1: 511 mm across inside and twelve bolts in a ring of 530.2, as makers of such housings list it.
 * Its starter is low on the right, ahead of that housing; from parts sellers, twelve teeth of 3 mm for that ring of
 * 160, a nose 92 mm across, its bolts 126 apart, 420 mm long over all, its gear's end 48 behind its flange at rest,
 * and 14 to 16 kg. Their shapes, how thick they are and where they stand are estimated.
 */
public record TruckOutsides() {

    private static final Made STEEL = new Made(Material.STEEL, true);
    private static final Made IRON = new Made(Material.IRON, true);
    private static final Made ALUMINIUM = new Made(Material.ALUMINIUM, true);
    private static final Made PLASTIC = new Made(Material.PLASTIC, false);
    /** How many flat sides what is large and round is round in, and what is small. */
    private static final int LARGE = 72;
    private static final int SMALL = 36;
    /** How far round a pump's shaft is, in its gear. */
    private static final double SHAFT = 1.19;
    private static final int BOLTS = 12;

    /** How far round from across toward up its starter is, and which way from that its switch. */
    private static final double START = Math.toRadians(-12);
    private static final double SWITCH = Math.toRadians(40);

    /** The six of 14.8 litres's. */
    public OutsideFigures six() {
        final double out = starter().from(wheel().ring());
        final RearCasting.Seat seat = new RearCasting.Seat(new Spot(out * Math.cos(START), out * Math.sin(START)), 6.8,
                4.65, -10.2, new Spot(2.6, -17.8));
        return new OutsideFigures(driven(), wheel(), new RearCasting(-6, -13.2, 1.4, 0.9, 11, 8.3,
                new RearCasting.Bell(25.55, 1.2, -22, new Spot(27.6, 1.5), new GearWheel.Holes(BOLTS, 26.51, 0.595)),
                seat, ALUMINIUM), new OutsideFigures.Front(1.6, 26, 5, new Spot(1, 1), ALUMINIUM),
                new OutsideFigures.Sump(List.of(new Spot(0, 14), new Spot(62, 14), new Spot(72, 38.1),
                        new Spot(110.2, 38.1)), 0.8, 1.4, PLASTIC),
                new OutsideFigures.Cover(9, 15, 2.5, 0.5, new Spot(3.2, 2.5), 90, PLASTIC), starter(),
                new Spot(Math.cos(SWITCH), Math.sin(SWITCH)));
    }

    private StarterMotor starter() {
        return new StarterMotor(new Spot(5.7, 35.6), 1, new Spot(2.6, 13), new Spot(4.6, 1.5), 0.9,
                new StarterMotor.Ears(6.3, 0.65, 1.5, 1.6), new StarterMotor.Gear(12, 0.3, 2, 4.8), SMALL, STEEL);
    }

    private OutsideFigures.Driven driven() {
        return new OutsideFigures.Driven(new GearPump(5.2, new Spot(-5.6, 2.4), new Spot(0.7, 1), SHAFT, SMALL,
                ALUMINIUM), 7, new AirCompressor(9.2, 5.4, new Spot(1.1, 1.6), 6.2, 15, new Spot(1.2, 1.4), 13.5,
                new Spot(0.5, 5.5), new Spot(2.4, 3), SHAFT, SMALL, IRON), 67, new FuelPump(6.3, 16, 2,
                new Spot(0.7, 1.4), List.of(5.0, 11.5), new Spot(2.6, 13), new Spot(4.2, 6), SHAFT, SMALL, IRON), 10,
                0.3);
    }

    private Flywheel wheel() {
        return new Flywheel(22.7, 4.07, new Spot(8, 2.7), 4, new Spot(12.7, 2.4),
                new GearWheel.Holes(BOLTS, 6.4, 0.72), new GearWheel.Holes(BOLTS, 21.7, 0.5),
                new StarterRing(160, 48.58 / 162, 2, 0.02, STEEL), 0.4, LARGE, IRON);
    }
}
