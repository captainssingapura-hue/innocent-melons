package melons.innocent.frame.pickup.spec;

import com.example.fxsuite.taxonomy.Leaf;

/**
 * What something is hung by from a bolt across the frame, a leaf spring's end or a damper's: two cheeks along the
 * frame with a bolt across through them, hung from a roof, and a web across ahead of them or behind; welded to the
 * rail's outer side or its inner one, or, all of it lower than the rail, to its bottom. In centimetres, on the right.
 *
 * @param name    what it is called
 * @param kind    what kind of part it is
 * @param along   where the bolt is along the frame, ahead of the front axle
 * @param out     how far out the middle of the bolt is
 * @param up      how high the bolt is over the ground
 * @param between how far apart its cheeks are, inside
 * @param over    how far over the bolt its roof is
 * @param round   how much cheek there is round the bolt
 * @param wide    how wide its cheeks are along the frame, at the roof
 * @param ahead   whether its web is ahead of the bolt; else behind
 * @param deep    how far down from its roof its web reaches
 * @param bolt    how big the bolt's hole is
 * @param on      where on the rail it is
 */
public record BoltHanger(String name, Leaf<?> kind, double along, double out, double up, double between, double over,
                         double round, double wide, boolean ahead, double deep, double bolt, On on) {

    /** Where on a rail a hanger is welded. */
    public enum On {
        OUTSIDE,
        INSIDE,
        UNDER
    }

    public BoltHanger {
        if (bolt >= 2 * round || over <= round || wide < 2 * round) {
            throw new IllegalArgumentException(name + ": cheeks round its bolt, under its roof");
        }
    }
}
