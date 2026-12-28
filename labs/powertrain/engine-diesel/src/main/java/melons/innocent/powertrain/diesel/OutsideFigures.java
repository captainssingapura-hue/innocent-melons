package melons.innocent.powertrain.diesel;

import melons.innocent.parts.core.Made;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.AirCompressor;
import melons.innocent.powertrain.parts.Flywheel;
import melons.innocent.powertrain.parts.FuelPump;
import melons.innocent.powertrain.parts.GearPump;
import melons.innocent.powertrain.parts.StarterMotor;

import java.util.List;

/**
 * What is outside a diesel's block and its head, in centimetres: what its gears drive, behind it; its flywheel; and
 * what closes it in, behind, ahead, under and over.
 *
 * @param driven what its gears drive
 * @param wheel  its flywheel
 * @param rear   what closes in its gears and its flywheel
 * @param front  what closes its block ahead
 * @param sump   what its oil lies in
 * @param cover  what closes its head over its valves
 * @param start  what turns it over to start it
 * @param beside which way the switch on that is from it
 */
public record OutsideFigures(Driven driven, Flywheel wheel, RearCasting rear, Front front, Sump sump, Cover cover,
                             StarterMotor start, Spot beside) {

    /**
     * What its gears drive, each on the plate they stand on.
     *
     * @param oil     its oil pump
     * @param deep    how long the case of that is
     * @param air     its air compressor
     * @param leaning how far the cylinder of that leans out, in degrees from straight up
     * @param fuel    its fuel pump
     * @param tilt    the same of the heads of that
     * @param past    how far past its gear the shaft of each goes
     */
    public record Driven(GearPump oil, double deep, AirCompressor air, double leaning, FuelPump fuel, double tilt,
                         double past) {
    }

    /**
     * What closes its block ahead, round its crank's nose.
     *
     * @param thick how thick it is
     * @param high  how high over the crank it goes
     * @param hole  how far round the hole for the nose is
     * @param lip   what stands out round that: how far past the hole, and how far ahead
     * @param made  what it is made of
     */
    public record Front(double thick, double high, double hole, Spot lip, Made made) {
    }

    /**
     * What its oil lies in, as wide as its block and bolted to its rail.
     *
     * @param floor how deep it is: how far ahead of the block's rear face, and how far under its rail there
     * @param thick how thick it is
     * @param rim   how thick what it is bolted by is
     * @param made  what it is made of
     */
    public record Sump(List<Spot> floor, double thick, double rim, Made made) {
        public Sump {
            floor = List.copyOf(floor);
        }
    }

    /**
     * What closes its head, on what carries its camshafts and as wide as that.
     *
     * @param straight how high its sides go straight up, over the camshafts' middles
     * @param high     how high its top is over them
     * @param lean     how far its sides lean in from there to its top
     * @param thick    how thick it is
     * @param filler   what oil is poured in by: how far round, and how high
     * @param along    how far ahead that is
     * @param made     what it is made of
     */
    public record Cover(double straight, double high, double lean, double thick, Spot filler, double along,
                        Made made) {
    }
}
