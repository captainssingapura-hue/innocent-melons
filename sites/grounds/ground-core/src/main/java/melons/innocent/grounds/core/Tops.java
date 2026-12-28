package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/** The top of something of earth, as flat pieces beside each other: all of it, whether the land is over it or not. */
public record Tops(List<Flat> flats) implements Scalar {

    public Tops {
        flats = List.copyOf(flats);
    }
}
