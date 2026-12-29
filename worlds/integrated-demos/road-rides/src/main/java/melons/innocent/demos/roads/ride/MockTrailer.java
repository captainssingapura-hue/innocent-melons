package melons.innocent.demos.roads.ride;

import com.example.fxsuite.taxonomy.Leaf;

import melons.innocent.core.vehicles.Sheet;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.parts.core.Assembled;
import melons.innocent.vehicles.mocks.Drawn;
import melons.innocent.vehicles.mocks.Parted;

/**
 * A trailer there is no model of yet: its sheet, and the mock made to that.
 *
 * @param of    which it is
 * @param parts its mock, put together
 */
record MockTrailer(Drawn of, Parted parts) implements OnItsWheels {

    MockTrailer(final Drawn of) {
        this(of, new Parted(of.mock()));
    }

    @Override
    public Assembled built() {
        return parts.built();
    }

    @Override
    public OnShow shown() {
        return new MockSeen(parts).shown();
    }

    @Override
    public Leaf<?> kind() {
        return of.kind();
    }

    @Override
    public Sheet sheet() {
        return of.sheet();
    }

    @Override
    public AtWheels wheels() {
        return new MockAtWheels(parts.shapes());
    }
}
