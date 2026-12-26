package melons.innocent.demos.buildings;

import com.example.fxsuite.building.Spec;
import com.example.fxsuite.building.Structure;
import com.example.fxsuite.building.ThingImpl;
import com.example.fxsuite.historian.Civilization;
import com.example.fxsuite.historian.CommonEras;
import com.example.fxsuite.taxonomy.Leaf;

import java.util.function.Function;

/**
 * A building made before buildings were built from specifications, offered as those are: the thing it is, and how its
 * solids are had from what can be set of it.
 *
 * @param thing the thing it is
 * @param made  its solids, and how they stand, by what is set of it
 * @param <T>   the thing
 * @param <S>   what can be set of it
 */
record Older<T extends Leaf<?>, S extends Spec<T, Civilization, CommonEras.Contemporary>>(T thing,
        Function<S, Solids> made) implements ThingImpl<T, Civilization, CommonEras.Contemporary, S> {

    @Override
    public Civilization civilization() {
        return Civilization.ROOT;
    }

    @Override
    public CommonEras.Contemporary era() {
        return new CommonEras.Contemporary();
    }

    @Override
    public Structure build(final S spec) {
        return made.apply(spec).structure();
    }
}
