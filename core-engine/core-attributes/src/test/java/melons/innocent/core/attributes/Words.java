package melons.innocent.core.attributes;

import hue.captains.singapura.tao.ontology.Scalar;
import hue.captains.singapura.tao.ontology.ValueObject;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

/** What the tests say plans in: a number, a word, and derivations made of functions. */
final class Words {

    /** A number. */
    record Much(double many) implements Scalar {
    }

    /** Several identities, in an order, which may be gone through. */
    record Several(List<Id> all) implements Scalar, Iterable<Id> {

        @Override
        public Iterator<Id> iterator() {
            return all.iterator();
        }
    }

    /** A stage that may ask for {@code may}, and asks as {@code asking} says. */
    record Says(Set<Attribute> may, BiFunction<Id, Told, List<Ask>> asking) implements Stage {

        @Override
        public List<Ask> asks(final Id self, final Told earlier) {
            return asking.apply(self, earlier);
        }
    }

    /** A derivation by those stages and that function. */
    record By(String name, List<Stage> stages, Function<Told, ValueObject> computing) implements Derivation {

        @Override
        public ValueObject computed(final Told told) {
            return computing.apply(told);
        }
    }

    final Kind house = new Kind("house");
    final Kind township = new Kind("township");
    final Attribute within = new Attribute(house, "township");
    final Attribute pitch = new Attribute(house, "roof pitch");
    final Attribute lining = new Attribute(house, "lining");
    final Attribute snow = new Attribute(township, "snowfall");

    /** A house's own attribute, asked for. */
    Stage own(final Attribute attribute) {
        return new Says(Set.of(attribute), (self, earlier) -> List.of(new Ask(self, attribute)));
    }

    /** An attribute of whoever the stage before was told of. */
    Stage whose(final Attribute attribute) {
        return new Says(Set.of(attribute), (self, earlier) -> List.of(new Ask(earlier.one(
                earlier.stages().size() - 1, Id.class), attribute)));
    }

    /** A steep roof where there is snow: by the house's township, and then by what falls there. */
    Derivation steep() {
        return new By("pitch by snow", List.of(own(within), whose(snow)), told ->
                new Much(told.one(1, Much.class).many() > 50 ? 45 : 25));
    }

    /** Houses with a roof that goes by the snow. */
    Map<Attribute, Slot> slots() {
        return new LinkedHashMap<>(Map.of(within, new Slot(Id.class, new Source.Given()), pitch, new Slot(Much.class,
                new Source.Derived(steep())), lining, new Slot(Much.class, new Source.Usual(new Much(1))), snow,
                new Slot(Much.class, new Source.Given())));
    }

    Existence township(final String name, final double falls) {
        return new Existence(new Id(township, name), Map.of(snow, new Much(falls)));
    }

    Existence house(final String name, final String in) {
        return new Existence(new Id(house, name), Map.of(within, new Id(township, in)));
    }
}
