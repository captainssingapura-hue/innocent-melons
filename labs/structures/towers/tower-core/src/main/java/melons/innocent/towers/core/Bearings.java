package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;

import java.util.List;

/**
 * Where a tower bears on what is under it: the foot of each of its columns and of each wall of its core, each a flat
 * oblong at its foot's level, in the tower's own frame. Whatever is to hold the tower up answers these one for one;
 * the tower says nothing of what that is.
 */
public record Bearings(List<Bounds> feet) implements Scalar {

    public Bearings {
        feet = List.copyOf(feet);
    }
}
