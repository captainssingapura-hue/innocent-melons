package melons.innocent.frame.diesel;

import melons.innocent.parts.core.Made;
import melons.innocent.vehiclelab.forms.Spot;

/**
 * How what carries a diesel's camshafts is cast, in centimetres: a frame on its head, two sides and a wall across at
 * each main bearing, a half bearing for each camshaft in its top; and over each such wall one cap across both, with the
 * rockers' two shafts lying on it. Its caps' heights are from the camshafts' middles.
 *
 * @param half  half how wide it is
 * @param wall  how thick its sides are
 * @param foot  what of it is on the head: from how far out, and to how far
 * @param lip   how high its foot is before its sides go out
 * @param out   how high they are out
 * @param wide  how wide a wall across is, and its cap, along the engine
 * @param clear how far a bearing keeps from its journal
 * @param cap   its caps
 * @param made  what it is made of
 */
public record HousingCasting(double half, double wall, Spot foot, double lip, double out, double wide, double clear,
                             Cap cap, Made made) {

    /**
     * A cap.
     *
     * @param middle   how high it is between the two camshafts, and past them, where its bolts are
     * @param over     how high it is over a camshaft, and how far out from that
     * @param pedestal what a rocker shaft lies on: how far either side of it, and how high
     * @param bolts    how far out its bolts are: the inner of a side's two, and the outer
     * @param head     a bolt's head: how far round, and how high
     */
    public record Cap(double middle, Spot over, Spot pedestal, Spot bolts, Spot head) {
    }
}
