package melons.innocent.grounds.leaves;

import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Source;
import org.junit.jupiter.api.Test;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The leaves of a land: each is wholly said, and holds figures, words and lists and nothing that does anything. */
class NaturalLandTest {

    private static final Set<Class<?>> PLAIN = Set.of(double.class, float.class, int.class, String.class, Figures.class,
            Numbers.class, OptionalDouble.class);

    private final NaturalLand land = new NaturalLand();

    @Test
    void eachHasANameOfItsOwnAUnitAndAReachAndNothingIsWrongWithThemTogether() {
        final List<Leaf> leaves = land.leaves();
        assertEquals(leaves.size(), leaves.stream().map(Leaf::attribute).distinct().count());
        assertTrue(leaves.stream().allMatch(leaf -> !leaf.unit().isBlank() && leaf.reach() > 0));
        assertEquals(List.of(), new Plan(land.slots()).problems());
        assertTrue(leaves.stream().noneMatch(leaf -> leaf.slot().source() instanceof Source.Derived));
    }

    @Test
    void onlyFourHaveToBeSaid() {
        assertEquals(Set.of(land.location(), land.extent(), land.character(), land.ground()), land.leaves().stream()
                .filter(leaf -> leaf.slot().source() instanceof Source.Given).map(Leaf::attribute).collect(Collectors
                        .toSet()));
    }

    @Test
    void everyValueIsPlainDataAllTheWayDown() {
        final Set<Class<?>> seen = new HashSet<>();
        land.leaves().forEach(leaf -> plain(leaf.slot().value(), leaf.attribute().name(), seen));
        assertTrue(seen.size() > 15, "looked at " + seen);
    }

    private void plain(final Type type, final String of, final Set<Class<?>> seen) {
        if (type instanceof ParameterizedType many) {
            assertTrue(List.class == many.getRawType() || Optional.class == many.getRawType(), of + " holds " + many);
            plain(many.getActualTypeArguments()[0], of, seen);
            return;
        }
        final Class<?> one = (Class<?>) type;
        if (PLAIN.contains(one) || !seen.add(one)) {
            return;
        }
        assertTrue(one.isRecord() || one.isEnum(), of + " holds a " + one);
        for (final RecordComponent part : one.isRecord() ? one.getRecordComponents() : new RecordComponent[0]) {
            plain(part.getGenericType(), of + "'s " + part.getName(), seen);
        }
    }
}
