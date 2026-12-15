package melons.innocent.road.standard.common;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Pavement;

import java.util.List;

/** What the common standard builds of, by what goes on it: our estimates. In centimetres, the topmost first. */
record Pavements() implements StatelessFunctionalObject {

    /** For the heaviest traffic. */
    Pavement heavy() {
        return of(4, 8, 28, 30);
    }

    /** For most. */
    Pavement middling() {
        return of(4, 6, 20, 25);
    }

    /** For little. */
    Pavement light() {
        return new Pavement(List.of(new Pavement.Layer("asphalt", 4), new Pavement.Layer("crushed stone", 15),
                new Pavement.Layer("gravel", 15)));
    }

    /** For feet. */
    Pavement walked() {
        return new Pavement(List.of(new Pavement.Layer("paving", 6), new Pavement.Layer("sand", 4),
                new Pavement.Layer("gravel", 10)));
    }

    private Pavement of(final double surface, final double binder, final double base, final double foot) {
        return new Pavement(List.of(new Pavement.Layer("asphalt", surface), new Pavement.Layer("binder", binder),
                new Pavement.Layer("crushed stone", base), new Pavement.Layer("gravel", foot)));
    }
}
