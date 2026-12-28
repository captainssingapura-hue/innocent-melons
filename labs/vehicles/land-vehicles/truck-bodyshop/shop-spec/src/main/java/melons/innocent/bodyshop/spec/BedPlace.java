package melons.innocent.bodyshop.spec;

import melons.innocent.frame.truck.spec.BodyMounts;
import melons.innocent.frame.truck.spec.TruckFrame;

import java.util.List;

/**
 * Where a cargo bed goes on a truck's frame: its sills over the rails, their outer sides flush with the rails', its
 * strips on the rails' tops, and its back flush with their ends. Only on a frame with something to hold a body by.
 *
 * @param frame the truck's frame
 */
public record BedPlace(TruckFrame frame) {

    /** The size of a deck there. */
    BedSize size() {
        return new BedSize(frame.across().at(frame.back()).far());
    }

    /** Where the deck's front is, down the middle, on the rails' tops, in the truck's frame. */
    public Place front() {
        return new Place(0, frame.ground() + frame.rail().high(), frame.back() + size().length());
    }

    /** What of the frame holds it, where that is on the bed. */
    BedHolds holds() {
        final BodyMounts by = frame.body().orElseThrow(() -> new IllegalArgumentException(
                "a frame with nothing to hold a body by"));
        final Place from = front();
        final List<BedHolds.Hold> feet = by.brackets().stream().map(b -> new BedHolds.Hold(b.name(),
                b.top() - from.up(), b.along() - from.along())).toList();
        final List<BedHolds.Hold> welds = by.plates().stream().map(p -> new BedHolds.Hold(p.name(),
                p.top() - from.up(), p.along() - from.along())).toList();
        return new BedHolds(feet, welds, new BedHolds.Foot(1.1, 15.5, 10, 8.5, by.brackets().getFirst().bolt(),
                0.8));
    }
}
