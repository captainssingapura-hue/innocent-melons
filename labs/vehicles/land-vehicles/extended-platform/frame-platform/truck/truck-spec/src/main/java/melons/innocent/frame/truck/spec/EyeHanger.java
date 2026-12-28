package melons.innocent.frame.truck.spec;

/**
 * What an end of a truck's leaf spring is hung by, a casting under the rail, said as the right one: two cheeks with a
 * bolt across through them, down from a shelf that lies under the rail. It is held either by its shelf, out past the
 * rail under what is bolted there, or by its outer cheek, up beside the rail's web. In centimetres.
 *
 * @param name    what it is called
 * @param along   where its bolt is along the frame, ahead of the front axle
 * @param out     how far out the middle of the bolt is
 * @param up      how high the bolt is over the ground
 * @param between how far apart its cheeks are, inside
 * @param round   how much cheek there is round the bolt
 * @param bolt    how far round the bolt's hole is
 * @param wide    how wide it is along the frame, at the shelf
 * @param shelf   how far out its shelf reaches, from the frame's middle; nought, and only to its outer cheek
 * @param beside  how far up beside the rail's web its outer cheek goes; nought, and it ends at the shelf
 */
public record EyeHanger(String name, double along, double out, double up, double between, double round, double bolt,
                        double wide, double shelf, double beside) {

    public EyeHanger {
        if (bolt >= round || wide < 2 * round || shelf > 0 == beside > 0) {
            throw new IllegalArgumentException(name + ": cheeks round its bolt, held by its shelf or its cheek");
        }
    }
}
