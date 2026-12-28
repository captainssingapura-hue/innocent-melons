package melons.innocent.powertrain.twelvespeed;

import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.gearbox.CastCase;
import melons.innocent.powertrain.gearbox.ClutchFigures;
import melons.innocent.powertrain.gearbox.Girdle;
import melons.innocent.powertrain.gearbox.ShaftBearing;
import melons.innocent.powertrain.gearbox.ShiftBox;
import melons.innocent.powertrain.gearbox.TurnedPart;
import melons.innocent.powertrain.parts.GearWheel;
import melons.innocent.powertrain.parts.OilTray;

import java.util.List;

/**
 * All a truck's gearbox is made to, in centimetres; along it, how far behind where it is bolted to its engine.
 *
 * @param name   what it is called
 * @param teeth  its gears' teeth
 * @param rows   where those are, and how they are cut
 * @param shafts what they are on
 * @param range  its planets and what goes with them
 * @param cases  what it is closed in by
 * @param clutch its clutch
 */
public record GearboxFigures(String name, GearboxTeeth teeth, Rows rows, Shafts shafts, Range range, Cases cases,
                             Clutch clutch) {

    /**
     * Where its rows of teeth are, each from where to where, and how they are cut.
     *
     * @param apart   how far its lay shaft is under the others
     * @param slow    the slower of the pairs that turn the lay shaft
     * @param quick   the other
     * @param second  the pair for the middle gears
     * @param first   that for the lowest
     * @param reverse that for going back
     * @param module  how far across a gear for going back is for each tooth; the others fill what is between the shafts
     * @param lean    how far round their teeth go for each step along; those for going back are straight
     * @param slack   how much thinner a tooth is than half of what it has
     * @param dog     what a sleeve locks each free gear by: how far round, and how thick
     */
    public record Rows(double apart, Spot slow, Spot quick, Spot second, Spot first, Spot reverse, double module,
                       double lean, double slack, Spot dog) {
    }

    /**
     * Its shafts, and what turns with them or holds them.
     *
     * @param input   the one its clutch turns
     * @param lay     the one beside that
     * @param main    the one behind the input shaft
     * @param idler   what the idler for going back turns on
     * @param sleeves what slides on them: the first on the input shaft, the others on the main one
     * @param front   what holds the input shaft, then the lay shaft, ahead
     * @param rear    what holds the main shaft, then the lay shaft, behind
     */
    public record Shafts(TurnedPart input, TurnedPart lay, TurnedPart main, TurnedPart idler, List<TurnedPart> sleeves,
                         List<ShaftBearing> front, List<ShaftBearing> rear) {
        public Shafts {
            sleeves = List.copyOf(sleeves);
            front = List.copyOf(front);
            rear = List.copyOf(rear);
        }
    }

    /**
     * Its planets, and what goes with them.
     *
     * @param module  how far across a gear is for each tooth
     * @param teeth   from where to where they are
     * @param ring    how far round the ring is
     * @param back    what goes on from the ring to where it is locked
     * @param carrier the front of what carries them
     * @param pin     how far round what each turns on is
     * @param output  the rear of that, and the shaft it turns
     * @param sleeve  what locks the ring to that shaft, or holds it still
     * @param bearing what holds that shaft
     * @param flange  what the propeller shaft is bolted to, said with ahead more than nought, as gears are
     * @param end     where that ends
     */
    public record Range(double module, Spot teeth, double ring, TurnedPart back, TurnedPart carrier, double pin,
                        TurnedPart output, TurnedPart sleeve, ShaftBearing bearing, GearWheel flange, double end) {
    }

    /**
     * What it is closed in by.
     *
     * @param front  the housing round its clutch and the first of its gears
     * @param main   the case round the rest
     * @param rear   what closes in its planets
     * @param plate  the outline what that is bolted by has, and how thick it is
     * @param pan    what its oil lies in, said with ahead more than nought
     * @param under  how low its cases' level underside is
     * @param take   the cover under its housing: from where to where
     * @param wide   how wide that is, and how thick
     * @param shift  what shifts it
     * @param pads   what its housing is held by, one each side
     */
    public record Cases(CastCase front, CastCase main, CastCase rear, Plated plate, OilTray pan, double under,
                        Spot take, Spot wide, ShiftBox shift, Pads pads) {
    }

    /**
     * What its housing is held by, one each side, level with its shafts.
     *
     * @param along from how far along to how far
     * @param out   from how far out, in the housing's skin, to how far
     * @param high  how high they are
     */
    public record Pads(Spot along, Spot out, double high) {
    }

    /**
     * What its rear case is bolted by.
     *
     * @param round what its outline goes round
     * @param rim   where it is, and its bolts' holes
     */
    public record Plated(Girdle round, CastCase.Rim rim) {
    }

    /**
     * Its clutch.
     *
     * @param size    how big it is
     * @param face    where the flywheel it is bolted to is; ahead, less than nought
     * @param release what lets go of it
     */
    public record Clutch(ClutchFigures size, double face, TurnedPart release) {
    }
}
