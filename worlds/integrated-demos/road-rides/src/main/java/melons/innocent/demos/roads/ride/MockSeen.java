package melons.innocent.demos.roads.ride;

import java.util.Set;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.glm.model.Finishes;
import melons.innocent.glm.model.MadeOf;
import melons.innocent.parts.forms.Coat;
import melons.innocent.vehicles.mocks.Parted;
import melons.innocent.vehicles.mocks.Shape;

/**
 * How a mock is seen: each sort of its pieces in that sort's own colour, and seen through round where it is
 * flown from.
 *
 * @param parts the mock, put together
 */
record MockSeen(Parted parts) {

    OnShow shown() {
        Finishes finishes = new Finishes();
        for (final Shape shape : parts.shapes().values()) {
            finishes = finishes.with(shape.name(), new Coat(shape.sort() == Shape.Sort.SCREEN ? Coat.Kind.GLASS
                    : Coat.Kind.GLOSS_PAINT, shape.sort().colour()));
        }
        return new OnShow(finishes, Set.of(), new MadeOf());
    }
}
