package melons.innocent.demos.testroads;

import melons.innocent.grounds.walk.Called;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Furniture;
import melons.innocent.maps.testroads.LevelLand;
import melons.innocent.maps.testroads.TestRoads;
import melons.innocent.tenancies.lettings.Lettings;

import java.util.List;
import java.util.Optional;

/** Level land with the made-up map's roads on it, and nothing else. */
public record TestRoadsBase() {

    /** Where a walk of it begins: over the streets south of the cloverleaf, looking north to that. */
    private static final String START = "3000,-420,0,130";

    public Base base() {
        final LevelLand land = new LevelLand();
        return new Base("Roads of every kind, on level land", "level land", land.relief(), List.of(), List.of(),
                new Lettings(), new Furniture(), new Called(peak -> Optional.empty(), land.datum()), below -> below,
                START, new TestRoads().laid().laid());
    }
}
