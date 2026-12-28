package melons.innocent.powertrain.diesel;

import melons.innocent.parts.core.Made;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.Camshaft;
import melons.innocent.powertrain.parts.HeadBolt;
import melons.innocent.powertrain.parts.PoppetValve;
import melons.innocent.powertrain.parts.RockerShaft;
import melons.innocent.powertrain.parts.ValveBridge;
import melons.innocent.powertrain.parts.ValveGuide;
import melons.innocent.powertrain.parts.ValveSeat;
import melons.innocent.powertrain.parts.ValveSpring;

/**
 * What the top of a truck's diesel is made to, in centimetres: its head, with four valves upright over each cylinder,
 * two to let its air in on the left and two to let its gases out on the right; and what opens them, a camshaft along
 * either side in a housing of its own on the head, each lobe pushing up a rocker that pushes a bridge down on two
 * valves. Heights are from the head's face, up.
 *
 * @param inlet   its inlet valves
 * @param exhaust its exhaust valves
 * @param valves  what is the same for both
 * @param rockers its rockers
 * @param cams    its camshafts
 * @param head    how its head is cast
 * @param housing how what carries its camshafts is
 * @param bolt    what holds its head down
 * @param brake   what its exhaust valves hold the engine back by
 */
public record TopFigures(Row inlet, Row exhaust, Valves valves, Rockers rockers, Cams cams, HeadCasting head,
                         HousingCasting housing, HeadBolt bolt, BrakeFigures brake) {

    /**
     * All its valves of one use.
     *
     * @param valve one
     * @param seat  what it shuts on
     * @param times when they open and how far
     * @param lash  how far a rocker's nose is off its bridge with them shut
     */
    public record Row(PoppetValve valve, ValveSeat seat, ValveTimes times, double lash) {
    }

    /**
     * What is the same for every valve.
     *
     * @param out    how far either side of its cylinders' middle they stand
     * @param guide  what their stems slide in
     * @param spring what shuts them
     * @param bridge what lies across each two; how far apart they are is its
     * @param top    how high its top is, the same for both, the valves shut
     */
    public record Valves(double out, ValveGuide guide, ValveSpring spring, ValveBridge bridge, double top) {
    }

    /**
     * Its rockers: from over the valves out over a shaft and down to a camshaft beside it.
     *
     * @param shaft  what they swing on
     * @param toward how far from there a nose on a bridge is
     * @param away   how far from there a roller on a lobe is
     * @param down   how far under level that arm goes, in degrees, the valves shut
     * @param nose   how far round a nose is
     * @param roller how far round a roller is
     * @param hub    what is round the shaft: how far round, and how wide
     * @param pin    how far round what a roller turns on is
     * @param thick  how thick the arm to a nose is
     * @param fork   the one to a roller, forked round its lobe: how far either side its two plates are, and how thick
     * @param end    how far round an arm's end is
     * @param raised how far over its nose the arm to it ends
     * @param round  how many flat sides they are round in
     * @param made   what they are made of
     */
    public record Rockers(RockerShaft shaft, double toward, double away, double down, double nose, double roller,
                          Spot hub, double pin, double thick, Spot fork, double end, double raised, int round,
                          Made made) {
    }

    /**
     * Its camshafts.
     *
     * @param turns   how far round one goes while the crank goes round once, more than nought the same way
     * @param base    how far round a lobe is with its valves shut
     * @param lobe    how wide one is
     * @param journal how far round a journal is, and how long
     * @param shaft   how far round the rest is
     * @param behind  the flange for its gear behind the block: from how far, to how far, how far round
     * @param ahead   how far short of the block's front it ends
     * @param steps   in how many steps a lobe is cut
     * @param round   how many flat sides they are round in
     * @param made    what they are made of
     */
    public record Cams(double turns, double base, double lobe, Spot journal, double shaft, Camshaft.Length behind,
                       double ahead, int steps, int round, Made made) {
    }

    /** Its inlet valves, or its exhaust ones. */
    public Row row(final boolean in) {
        return in ? inlet : exhaust;
    }
}
