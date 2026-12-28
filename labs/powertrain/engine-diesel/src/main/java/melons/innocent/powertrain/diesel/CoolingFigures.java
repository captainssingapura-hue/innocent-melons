package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.CoolerStrap;
import melons.innocent.powertrain.parts.GasCooler;
import melons.innocent.powertrain.parts.GasPiping;
import melons.innocent.powertrain.parts.GasValvePipe;
import melons.innocent.powertrain.parts.ThermostatHousing;
import melons.innocent.powertrain.parts.WaterGallery;

import java.util.List;

/**
 * What a diesel cools some of its burnt gas by, and takes it over to its air by, in centimetres.
 *
 * @param cooler  the cooler
 * @param at      where the middle of its box's rear end is: out from the engine's middle, over its head's face, and
 *                ahead of its block's rear
 * @param gallery what carries that and gathers the water it is cooled by
 * @param ends    how far ahead of the block's rear that begins, and ends
 * @param straps  how far ahead of that each strap is
 * @param strap   how a strap is made
 * @param water   how far ahead of that each tube for the water is
 * @param tube    such a tube: how far round outside, and how thick
 * @param valve   what brings the gas up from the exhaust manifold
 * @param behind  how far that goes back from there
 * @param piping  what takes it on
 * @param route   where that runs
 * @param housing what the thermostat is in, on the front of what gathers the water
 */
public record CoolingFigures(GasCooler cooler, Vec3 at, WaterGallery gallery, Spot ends, List<Double> straps,
                             CoolerStrap strap, List<Double> water, Spot tube, GasValvePipe valve, double behind,
                             GasPiping piping, Route route, ThermostatHousing housing) {
    public CoolingFigures {
        straps = List.copyOf(straps);
        water = List.copyOf(water);
    }

    /**
     * Where the gas's pipes run: from the cooler straight across the engine's front, then back along its other side.
     *
     * @param gap   how far the ends of two pipes in a hose or a tube are from each other
     * @param first how far the other side of the engine's middle the first ends
     * @param next  how far the second does
     */
    public record Route(double gap, double first, double next) {
    }
}
