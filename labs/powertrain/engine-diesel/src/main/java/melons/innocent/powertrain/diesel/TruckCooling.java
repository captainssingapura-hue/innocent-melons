package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.forms.Section;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.BandJoint;
import melons.innocent.powertrain.parts.CoolerStrap;
import melons.innocent.powertrain.parts.EaredFlange;
import melons.innocent.powertrain.parts.GasCooler;
import melons.innocent.powertrain.parts.GasPiping;
import melons.innocent.powertrain.parts.GasValvePipe;
import melons.innocent.powertrain.parts.ThermostatHousing;
import melons.innocent.powertrain.parts.WaterGallery;

import java.util.List;

/**
 * What the diesels a truck may have ({@link TruckDiesels}) cool their burnt gas by.
 *
 * <p>Published for the six of 14.8 litres, in its maker's bulletins: what its parts are and how they go together, one
 * by one as here; its cooler lies along its right over its exhaust manifold, its gas in behind, from a branch off the
 * front three cylinders' pipe, and out in front to its left side. Measured from a drawing there of that side, scaled by
 * the exhaust manifold: how long the cooler is, how high it and its ends are and where its four straps are. From parts
 * sellers: a cooler 32.75 in long, or 36 by 9 by 11 in and 34 lb; a valve and its pipe of 22 lb, an older kind. All
 * else is estimated: what its thermostat is in; how far out each is, how many tubes there are, how thick walls are, and
 * how large the pipes are.
 */
public record TruckCooling() {

    private static final Made STEEL = new Made(Material.STEEL, true);
    private static final Made ALUMINIUM = new Made(Material.ALUMINIUM, true);
    private static final Made RUBBER = new Made(Material.RUBBER, false);
    private static final int LARGE = 48;
    private static final int SMALL = 24;
    /** How far out the middle of the cooler is, and how far over the head's face. */
    private static final Spot MIDDLE = new Spot(29.42, 19.9);

    /** The six of 14.8 litres's. */
    public CoolingFigures six() {
        final BandJoint joint = new TruckBreathing().joint();
        final GasCooler cooler = new GasCooler(new Section(12.4, 12, 6), 63.4, 0.3,
                new GasCooler.End(3.3, 10.8, -3.2, 0), new GasCooler.End(2.8, 8.3, 2.3, 6.4),
                new GasCooler.Tubes(6, 6, 1.85, new Spot(0.8, 0.06), 0.4, 12), joint, LARGE, STEEL);
        return new CoolingFigures(cooler, new Vec3(MIDDLE.u(), MIDDLE.v(), 48.3), gallery(), new Spot(6, 107),
                List.of(55.2, 73.1, 88.8, 99.2), new CoolerStrap(new Section(13, 12.6, 6), 0.02, 0.3, 2.4, 40, STEEL),
                List.of(50.9, 104.5), new Spot(2.1, 0.3), new GasValvePipe(3.3, 0.4, 5,
                new GasValvePipe.Folds(8, 4.2, 9), new GasValvePipe.Flap(3.2, new Spot(0.6, 5.6), 0.3,
                new Spot(4, 0.6)), joint, LARGE, STEEL), 9.6, piping(), new CoolingFigures.Route(0.4, 9, 20),
                housing());
    }

    /** Its neck under the gas's pipe that crosses the engine's front, as wide as a radiator hose of 2.5 in goes on. */
    private ThermostatHousing housing() {
        return new ThermostatHousing(new Section(4.4, 5.6, 5), 3.8, 13, 0.45, 1.4, new ThermostatHousing.Neck(9, 3.15,
                3.6), LARGE, ALUMINIUM);
    }

    private WaterGallery gallery() {
        return new WaterGallery(new Section(4.1, 7.4, 5), 0.4, new Spot(5.25, 3.5), new WaterGallery.Foot(
                new Section(4, 2.6, 4), new Spot(4.4, 2.05), 0.9, new Spot(3.4, 0.45)), new Vec3(2, 14, 2.4), LARGE,
                ALUMINIUM);
    }

    private GasPiping piping() {
        return new GasPiping(new Spot(2.8, 0.3), 5.5, new EaredFlange(0.6, 1.3, 1, 0.45, 0.9, SMALL),
                new GasPiping.Legs(6, new Spot(2.2, 4.4), 1.2), 1.9, new Spot(3.6, 0.3), new Spot(7, 0.45),
                new Spot(1.2, 0.1), LARGE, ALUMINIUM, STEEL, RUBBER);
    }
}
