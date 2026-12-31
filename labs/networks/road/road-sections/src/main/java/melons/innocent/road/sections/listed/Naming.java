package melons.innocent.road.sections.listed;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.spec.Side;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * What kinds of section are called: their class, how many lanes they have, and what becomes of those. Where that is not
 * enough to tell one from another, the later ones are numbered.
 *
 * @param classes what the classes of road are called
 */
record Naming(Classes classes) implements Scalar {

    Map<String, Kind> named(final List<Kind> kinds) {
        final Map<String, Kind> named = new LinkedHashMap<>();
        for (final Kind one : kinds.stream().distinct().toList()) {
            final String word = word(one);
            String called = word;
            for (int k = 2; named.containsKey(called); k++) {
                called = word + " (" + k + ")";
            }
            named.put(called, one);
        }
        return named;
    }

    private String word(final Kind kind) {
        final String asked = classes.word(kind.asked()) + ", ";
        return asked + switch (kind) {
            case Kind.Plain one -> across(one.in(), one.out()) + (one.both().isPresent() ? ", both ways" : "") + (one
                    .along() == Side.RIGHT ? ", told along its right" : "");
            case Kind.Fork one -> across(one.in(), one.out()) + ", " + one.parts().name().toLowerCase(Locale.ROOT)
                    + " " + one.branch().count() + " on the " + one.side().name().toLowerCase(Locale.ROOT);
            case Kind.Junction one -> "junction";
        };
    }

    private String across(final Lanes in, final Lanes out) {
        final String lanes = in.count() == out.count() ? "" + in.count() : in.count() + " to " + out.count();
        return lanes + (lanes.equals("1") ? " lane" : " lanes") + (in.count() == out.count() && !in.equals(out)
                ? " widening" : "");
    }
}
