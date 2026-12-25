package melons.innocent.road.standard.ski;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Pavement;

import java.util.List;

/** What the ski standard builds of: our estimates. In centimetres, the topmost first. */
record Snowpacks() implements StatelessFunctionalObject {

    /** A run kept by machines: snow combed each night, on snow packed hard over the season. */
    Pavement groomed() {
        return new Pavement(List.of(new Pavement.Layer("groomed snow", 10), new Pavement.Layer("packed snow", 40)));
    }

    /** A way nobody combs every night: snow packed by what goes over it. */
    Pavement packed() {
        return new Pavement(List.of(new Pavement.Layer("packed snow", 30)));
    }
}
