package melons.innocent.powertrain.diesel;

import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.IdlerShaft;

/**
 * The gears of the diesels a truck may have ({@link TruckDiesels}).
 *
 * <p>Published for the six of 14.8 litres: its gears are behind its block, on three levels, and which turns which; its
 * compressor and its fuel pump are on its left; and how fast each turns for the crank's once round, to two figures: the
 * camshafts 0.50, the idlers 0.79, 0.86, 0.75 and 0.45, the oil pump 1.33, the compressor 1.41 and the fuel pump 1.50.
 * A parts seller's: 78 teeth on a camshaft's gear, and an idler 224.28 mm across. From 78, and a camshaft turning just
 * half as fast as the crank, only one set of whole teeth gives all of those, but that the fifth idler may have 86 or
 * 87. The idler of 224.28 mm is taken for the third, larger row. Which level is hindmost, how wide each is, how their
 * teeth lean, how the gears are webbed, where the idlers are and the plate they stand on are estimated.
 */
public record TruckGears() {

    private static final Made STEEL = new Made(Material.STEEL, true);
    private static final Made ALUMINIUM = new Made(Material.ALUMINIUM, true);

    /** The six of 14.8 litres's. */
    public GearFigures six() {
        final int third = 64;
        return new GearFigures(new GearFigures.Teeth(48, 61, 56, third, 52, 86, 78, 36, 34, 32),
                new GearFigures.Cut(22.428 / (third + 2), 0.268), new GearFigures.Cut(0.245, 0),
                new GearFigures.Levels(new GearFigures.Level(-5.2, -2.6), new GearFigures.Level(-8.8, -5.8),
                        new GearFigures.Level(-12.2, -9.2)),
                new GearFigures.Places(-46, 160, 205, -57, -75),
                new GearFigures.Wheels(0.012, 0.8, 0.4, 0.4, 6, 3.6, 2.2, 1.2, 4, 7.6, 0.05, 48),
                new IdlerShaft(3.2, 2.17, new Spot(3, 0.6), 0.5, 48, STEEL), plate(), STEEL);
    }

    private GearFigures.Backing plate() {
        return new GearFigures.Backing(0.4, 0.9, 1.6, 8.6, 1.6, 2.8, 2.4, ALUMINIUM);
    }
}
