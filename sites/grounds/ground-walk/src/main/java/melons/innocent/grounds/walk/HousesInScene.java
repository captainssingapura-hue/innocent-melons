package melons.innocent.grounds.walk;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.TreeMap;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.building.mocks.HouseMock;
import melons.innocent.building.mocks.Housing;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.index.Index;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.index.While;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scaled;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Housed;

/**
 * The stand-in houses of a land as one umbrella object: which of them are near a place is asked of an index of their
 * boxes, and a house is a solid only once one is. Each is as it is drawn ({@link HousesDrawn}), its walls and its roof one
 * solid with no way in. A house is named by its place in the list.
 */
public final class HousesInScene implements Umbrella {

    /** What they are called in a scene, all of them together. */
    public static final String NAME = "the stand-in houses";

    private final Map<String, Housed> houses = new TreeMap<>();
    private final Map<Housing, HouseMock> mocks = new TreeMap<>();
    private final Map<Housing, Form> solids = new TreeMap<>();
    private final Index index = new Index();
    private final Bounds bounds;

    /** Of {@code all}, one at least. */
    public HousesInScene(final List<Housed> all) {
        for (final Housing one : Housing.values()) {
            final HouseMock mock = new HouseMock(one.sheet());
            mocks.put(one, mock);
            solids.put(one, mock.form());
        }
        Bounds round = null;
        for (final Housed house : all) {
            final String name = "house " + (houses.size() + 1);
            final Bounds box = mocks.get(house.house()).within(house.foot(), house.sized());
            houses.put(name, house);
            index.entered(name, box);
            round = round == null ? box : round.and(box);
        }
        this.bounds = Optional.ofNullable(round).orElseThrow(() -> new IllegalArgumentException("no houses"));
    }

    @Override
    public Bounds bounds() {
        return bounds;
    }

    @Override
    public Optional<Leaf<?>> space() {
        return Optional.empty();
    }

    @Override
    public Optional<Form> form() {
        return Optional.empty();
    }

    /** Rendered all over, roofs and all, as they are drawn. */
    @Override
    public Optional<Node> madeOf(final Spot spot) {
        return Optional.of(new Materials.Render());
    }

    @Override
    public List<String> parts(final Bounds where) {
        return bounds.overlaps(where) ? List.copyOf(index.within(where, new While())) : List.of();
    }

    @Override
    public Fitted part(final String name) {
        final Housed house = Optional.ofNullable(houses.get(name)).orElseThrow(() -> new NoSuchElementException(
                "no house is called " + name));
        final Form solid = new Scaled(solids.get(house.house()), house.sized());
        return new Fitted(new Frame(house.foot(), house.turned()), new Plain(mocks.get(house.house()).box(house
                .sized()), solid));
    }
}
