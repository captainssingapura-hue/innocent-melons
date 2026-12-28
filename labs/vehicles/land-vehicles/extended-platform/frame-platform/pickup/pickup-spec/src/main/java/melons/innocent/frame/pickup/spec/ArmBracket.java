package melons.innocent.frame.pickup.spec;

import com.example.fxsuite.taxonomy.Leaf;

/**
 * What one end of a wishbone is hinged in: sheet bent to a U open outward, a bolt through its two cheeks along the
 * frame; standing on the rail where the bolt is over it, hanging under it where it is under, each cheek running a way
 * along the rail's outer side. In centimetres, on the right.
 *
 * @param name    what it is called
 * @param kind    what kind of part it is
 * @param along   where the middle of the bolt is along the frame, ahead of the front axle
 * @param out     how far out the bolt is
 * @param up      how high it is over the ground
 * @param between how far apart its cheeks are, inside
 * @param back    how far out its back is
 * @param round   how much cheek there is round the bolt
 * @param ear     how far its cheeks run along the rail's side
 * @param bolt    how big the bolt's hole is
 */
public record ArmBracket(String name, Leaf<?> kind, double along, double out, double up, double between, double back,
                         double round, double ear, double bolt) {

    public ArmBracket {
        if (bolt >= 2 * round || back >= out - bolt || between <= 0) {
            throw new IllegalArgumentException(name + ": cheeks round its bolt, and its back behind it");
        }
    }
}
