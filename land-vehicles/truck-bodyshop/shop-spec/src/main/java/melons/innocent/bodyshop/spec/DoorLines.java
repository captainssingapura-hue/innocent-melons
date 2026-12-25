package melons.innocent.bodyshop.spec;

import java.util.List;

/**
 * The outlines of a cab's door, along and up in the cab's own frame, in centimetres. Its own is off the reference's
 * side drawing; its window's too, but for its foot, raised to over where the cab's side bends; what stands behind its
 * skin, in the cell's doorway, is chosen.
 *
 * @param skin   its skin's
 * @param window its window's opening
 * @param frame  its frame's, within the posts
 * @param deep   how deep that is, in from the skin
 * @param gap    how far the opening in the cab's side is from its skin
 */
public record DoorLines(Traced skin, Traced window, Traced frame, double deep, double gap) {

    /** The day cab's and the sleeper's. */
    DoorLines() {
        this(new Traced(List.of(25.4, 129.7, 132.4, 135.8, 138.4, 138.5, 137.9, 136.4, 130.1, 124.5, 110.6, 104.4,
                        98.2, 87.8, 23.9, 23.1, 23.1),
                List.of(1.5, 1.5, 2.8, 10.0, 64.4, 83.1, 90.4, 97.6, 112.1, 122.9, 148.4, 156.1, 159.4, 160.5, 160.5,
                        159.7, 3.4)),
                new Traced(List.of(41.0, 60.4, 105.2, 112.0, 116.7, 118.6, 116.9, 115.2, 108.2, 101.7, 96.0, 85.0,
                        50.2, 43.0, 39.5, 38.8, 38.8),
                        List.of(96.0, 93.0, 91.2, 91.8, 94.4, 98.6, 113.0, 119.0, 131.0, 140.7, 146.0, 149.6, 149.6,
                                148.0, 144.0, 137.0, 100.0)),
                new Traced(List.of(40.0, 121.0, 134.5, 134.5, 108.5, 100.5, 93.0, 38.0, 24.4, 24.4),
                        List.of(15.5, 15.5, 29.0, 91.0, 146.0, 154.0, 157.5, 157.5, 144.0, 31.0)), 4, 0.5);
    }
}
