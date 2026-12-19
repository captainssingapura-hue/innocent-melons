package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.towers.core.Bearings;
import melons.innocent.towers.core.Skeleton;

import java.util.ArrayList;
import java.util.List;

/**
 * Where a row of shop houses bears on what is under it: a strip under each of its end walls, under each segment of
 * the shear walls on its bay lines as far as they run, and under its back wall; and under an arcade, the foot of each
 * pier. A row on shear walls bears along lines, where a tower bears on spots.
 */
public record RowBearsOf(Attribute skeleton, Attribute arcade, Attribute walls, Attribute fronts)
        implements Derivation {

    /** How wide a pier under an arcade is. */
    static final double PIER = 40;

    @Override
    public String name() {
        return "where a row of shop houses bears";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton, arcade, walls, fronts)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Skeleton frame = (Skeleton) given.get(0);
        final Bays bays = new Bays(frame, (Arcade) given.get(1), given.get(3) instanceof Fronts.TowardMore);
        final Walls segments = (Walls) given.get(2);
        final double wide = frame.wide();
        final double face = bays.face(0);
        final List<Bounds> feet = new ArrayList<>();
        for (final double line : frame.across()) {
            final double from = Math.clamp(line - Bays.WALL / 2, -wide, wide - Bays.WALL);
            if (Math.abs(line) == wide) {
                feet.add(foot(from, from + Bays.WALL, face, frame.deep()));
            } else {
                segments.spans(face, bays.backWall()).forEach(span -> feet.add(foot(from,
                        from + Bays.WALL, span.from(), span.to())));
            }
            if (bays.back() > 0) {
                final double pier = Math.clamp(line - PIER / 2, -wide, wide - PIER);
                feet.add(foot(pier, pier + PIER, -frame.deep(), -frame.deep() + PIER));
            }
        }
        feet.add(foot(-wide, wide, bays.backWall(), frame.deep()));
        return new Bearings(feet.stream().map(bays::stood).toList());
    }

    private Bounds foot(final double x0, final double x1, final double z0, final double z1) {
        return new Bounds(new Spot(x0, 0, z0), new Spot(x1, 0, z1));
    }
}
