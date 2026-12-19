package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.index.Bounds;

import java.util.ArrayList;
import java.util.List;

/** Where a tower bears, from its skeleton: under each column round its edge and under the four walls of its core. */
public record BearingsOf(Attribute skeleton) implements Derivation {

    @Override
    public String name() {
        return "where a tower bears";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final Skeleton frame = told.one(0, Skeleton.class);
        final Made made = new Made();
        final List<Bounds> feet = new ArrayList<>();
        final double wide = frame.wide();
        final double deep = frame.deep();
        final double half = Skeleton.COLUMN / 2;
        for (final double across : frame.across()) {
            for (final double along : frame.along()) {
                if (Math.abs(across) == wide || Math.abs(along) == deep) {
                    final double x = Math.clamp(across, -wide + half, wide - half);
                    final double z = Math.clamp(along, -deep + half, deep - half);
                    feet.add(made.box(x - half, x + half, 0, 0, z - half, z + half));
                }
            }
        }
        final double x = frame.core().most().across();
        final double z = frame.core().most().along();
        final double wall = Skeleton.WALL;
        feet.add(made.box(-x, x, 0, 0, z - wall, z));
        feet.add(made.box(-x, x, 0, 0, -z, -z + wall));
        feet.add(made.box(-x, -x + wall, 0, 0, -z + wall, z - wall));
        feet.add(made.box(x - wall, x, 0, 0, -z + wall, z - wall));
        return new Bearings(feet);
    }
}
