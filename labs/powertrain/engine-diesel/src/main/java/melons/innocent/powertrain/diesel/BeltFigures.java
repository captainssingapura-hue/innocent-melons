package melons.innocent.powertrain.diesel;

import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.belts.BeltLayout;
import melons.innocent.powertrain.belts.Held;
import melons.innocent.powertrain.belts.PumpSize;
import melons.innocent.powertrain.parts.GearWheel;

import java.util.List;

/**
 * What a diesel's belts are made to, in centimetres, each length ahead from its block's front: one belt behind the
 * damper on its crank for its water pump, its alternator and the cab's cooling, and one ahead of that for its fan.
 *
 * @param inner      where the first runs
 * @param outer      where the fan's does
 * @param crank      what is on its crank's nose
 * @param beside     the bracket its alternator and its compressor are on
 * @param over       the bracket its fan turns on
 * @param alternator the alternator's body
 * @param compressor the compressor's
 * @param hub        what its fan turns on
 * @param pump       its water pump
 * @param slack      what keeps the first belt tight, on its water pump
 * @param fanned     what keeps the fan's, on that's bracket
 */
public record BeltFigures(BeltLayout inner, BeltLayout outer, Nose crank, Bracket beside, Bracket over,
                          Held.Body alternator, Held.Body compressor, Held.Body hub, PumpSize pump, Arm slack,
                          Arm fanned) {

    /**
     * What is bolted to its crank's nose, one on the other.
     *
     * @param pulley the first belt's pulley
     * @param damper the damper
     * @param fan    the fan's belt's pulley
     * @param at     how far ahead each meets what is behind it
     */
    public record Nose(GearWheel pulley, GearWheel damper, GearWheel fan, List<Double> at) {
        public Nose {
            at = List.copyOf(at);
        }
    }

    /**
     * A bracket on its block's front.
     *
     * @param back  how far ahead its back is
     * @param face  and its face
     * @param sizes how large it is round what it holds
     * @param bolts what it is bolted by
     */
    public record Bracket(double back, double face, Held.Bracing sizes, List<Held.Bolt> bolts) {
        public Bracket {
            bolts = List.copyOf(bolts);
        }
    }

    /**
     * What presses a pulley on a belt.
     *
     * @param swung    where its arm swings from
     * @param standing how far that stands off what it is on
     */
    public record Arm(Spot swung, double standing) {
    }
}
