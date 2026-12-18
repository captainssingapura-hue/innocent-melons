package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** Where on a tower a panel is: on which side, in which storey counted from the ground's as nothing, in which bay. */
public record Where(Side side, int storey, int bay) implements Scalar {

    @Override
    public String toString() {
        return side.name().toLowerCase() + " " + storey + " " + bay;
    }
}
