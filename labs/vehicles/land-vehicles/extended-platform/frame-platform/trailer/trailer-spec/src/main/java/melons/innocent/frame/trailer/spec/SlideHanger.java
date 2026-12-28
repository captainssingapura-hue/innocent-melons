package melons.innocent.frame.trailer.spec;

import java.util.List;

/**
 * What a pair of springs is held by under a sliding axle frame: two cheeks side by side down from its slide plate, and
 * what goes across between them; one each side, said as the right one. In centimetres.
 *
 * @param name   what it is called
 * @param along  where the middle of its slide plate is along the frame
 * @param half   how far that reaches each way
 * @param cheek  its cheeks from the side, down from the first corner and round to the last, both under the plate
 * @param across what goes across between them
 */
public record SlideHanger(String name, double along, double half, List<SideCorner> cheek, List<Across> across) {

    /** What a spring's end slides under; what it rests on when lifted; what a radius rod and a lever turn on. */
    public static final String CAM = "cam";
    public static final String REST = "rest";
    public static final String ROD = "rod";
    public static final String PIVOT = "pivot";

    /** Something round across it: what it is called, where its middle is and how far {@code round}. */
    public record Across(String name, SideCorner at, double round) {
    }

    public SlideHanger {
        cheek = List.copyOf(cheek);
        across = List.copyOf(across);
    }

    /** Where what is {@code named} so is. */
    public SideCorner at(final String named) {
        return across.stream().filter(a -> a.name().equals(named)).findFirst().map(Across::at)
                .orElseThrow(() -> new IllegalArgumentException(name + " has no " + named));
    }
}
