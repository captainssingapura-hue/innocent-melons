package melons.innocent.powertrain.diesel;

import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.AirBox;
import melons.innocent.powertrain.parts.FuelInjector;
import melons.innocent.powertrain.parts.FuelPiping;
import melons.innocent.powertrain.parts.TurboManifold;
import melons.innocent.powertrain.parts.Turbocharger;

import java.util.List;

/**
 * What a diesel's air, its burnt gas and its fuel go through outside its head and into it, in centimetres.
 *
 * @param exhaust  what gathers its gas
 * @param turbo    what that turns, to press its air
 * @param inlet    what shares its air out
 * @param injector what sprays its fuel
 * @param below    how far under its head's face an injector's end is
 * @param piping   what its fuel comes to those through
 * @param rail     where its fuel's rail is
 */
public record BreathingFigures(TurboManifold exhaust, Turbocharger turbo, AirBox inlet, FuelInjector injector,
                               double below, FuelPiping piping, Rail rail) {

    /**
     * Where its fuel's rail is, on what shares its air out.
     *
     * @param at    how far out from the engine's middle it is, and how far over the head's face
     * @param from  how far ahead of the block's rear face it begins
     * @param to    how far ahead of that it ends
     * @param feet  how far ahead of that what it stands on is, one after another
     * @param side  how far on from its cylinder a pipe to an injector leaves it
     * @param rod   how far out from the engine's middle the rods to the injectors end
     * @param clear how far out the pipes from those go up, and to how far over the head's face
     * @param feed  how far along it the second of its pump's two pipes comes, the first being at its end
     */
    public record Rail(Spot at, double from, double to, List<Double> feet, double side, double rod, Spot clear,
                       double feed) {
        public Rail {
            feet = List.copyOf(feet);
        }
    }
}
