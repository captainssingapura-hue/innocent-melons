package melons.innocent.powertrain.diesel;

import melons.innocent.parts.core.Made;
import melons.innocent.parts.forms.Spot;

/**
 * How a diesel's block is cast, in centimetres, each height from its crank's axis and each length from its rear face.
 *
 * @param sides  its two sides
 * @param floors what is level in it
 * @param webs   what is across it at each main bearing
 * @param end    how far past the middle of its last main bearing it reaches, at either end
 * @param bolts  the holes its head's bolts go down
 * @param water  the holes its water goes up to the head by, two between each two cylinders
 * @param rail   what its sump is bolted to
 * @param rib    what stiffens its sides at each main bearing
 * @param pad    what a mount is bolted to, one on each side
 * @param made   what it is made of
 */
public record Casting(Sides sides, Floors floors, Webs webs, double end, HeadBolts bolts, Water water, Rail rail,
                      Rib rib, Pad pad, Made made) {

    /**
     * Its two sides: straight up past the crank, in over it, and straight up beside the cylinders.
     *
     * @param half     how far either side of its cylinders its top reaches
     * @param skirt    how far either side of its crank its skirt does
     * @param foot     how far under its crank the skirt goes
     * @param wall     how thick they are
     * @param shoulder how far over the crank they start to come in
     * @param neck     how far over it they are in
     */
    public record Sides(double half, double skirt, double foot, double wall, double shoulder, double neck) {

        /** How far out a side's inner face is {@code up} over the crank. */
        public double inner(final double up) {
            final double low = skirt - wall;
            final double high = half - wall;
            return low + (high - low) * Math.clamp((up - shoulder) / (neck - shoulder), 0, 1);
        }
    }

    /**
     * What is level in it.
     *
     * @param deck how thick its top is
     * @param seat how thick what its liners stand on is
     * @param ends how thick what shuts the water in at either end, between the two, is
     */
    public record Floors(double deck, double seat, double ends) {
    }

    /**
     * What is across it at each main bearing.
     *
     * @param thick how thick, but round the bearing, where it is as wide as its cap
     * @param ears  how far under the crank it goes either side of the cap
     */
    public record Webs(double thick, double ears) {
    }

    /**
     * The holes its head's bolts go down: a row down either side, one by each main bearing and two by each cylinder.
     *
     * @param hole how far round a hole is
     * @param boss how far round what is cast round it is
     * @param deep how far under its top that goes
     * @param in   how far in from a side's inner face they are
     * @param own  how far fore and aft of a cylinder's middle its own are
     */
    public record HeadBolts(double hole, double boss, double deep, double in, double own) {
    }

    /**
     * The holes its water goes up by.
     *
     * @param hole how far round one is
     * @param out  how far either side of its cylinders' middle they are
     */
    public record Water(double hole, double out) {
    }

    /**
     * What its sump is bolted to, along the foot of either side.
     *
     * @param out   how far out it stands
     * @param thick how thick it is
     * @param pitch how far apart its bolts are, about
     * @param hole  how far round a bolt's hole is
     */
    public record Rail(double out, double thick, double pitch, double hole) {
    }

    /**
     * What stiffens its sides.
     *
     * @param out  how far out one stands
     * @param wide how wide it is, along the crank
     * @param over how far up beside the cylinders it runs out
     */
    public record Rib(double out, double wide, double over) {
    }

    /**
     * What a mount is bolted to.
     *
     * @param ahead  how far ahead its middle is
     * @param up     how far over the crank its middle is
     * @param half   half its width, along the crank
     * @param high   half its height
     * @param out    how far out it stands
     * @param in     how far in from its edges its four bolts are
     * @param hole   how far round a bolt's hole is
     * @param window the hollow in its middle: half as wide, and half as high
     */
    public record Pad(double ahead, double up, double half, double high, double out, double in, double hole,
                      Spot window) {
    }
}
