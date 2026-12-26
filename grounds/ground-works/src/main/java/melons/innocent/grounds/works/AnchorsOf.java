package melons.innocent.grounds.works;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Theirs;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;
import melons.innocent.towers.core.Bearings;
import melons.innocent.towers.core.Skeleton;

import java.util.ArrayList;
import java.util.List;

/**
 * A groundwork's block and piers, from three things it is given (the building it bears, where that stands, the land)
 * and two it asks of the building: where it bears, and how wide and deep it is.
 */
public record AnchorsOf(Attribute of, Attribute site, Attribute land, Attribute filled, Attribute bears,
                        Attribute skeleton) implements Derivation {

    /** How far apart the solid layer is looked for under the block. */
    private static final double LOOKED = 250;
    /** The least a pier goes down, where the solid layer is at the foot or over it. */
    private static final double LEAST = 100;

    @Override
    public String name() {
        return "the block and piers of a groundwork";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(of, site, land, filled)), new Theirs(0, 0, List.of(bears, skeleton)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> own = told.all(0, ValueObject.class);
        final Site stands = (Site) own.get(1);
        final Relief ground = (Relief) own.get(2);
        final Filled with = (Filled) own.get(3);
        final double grown = with instanceof Filled.Pillars(double beyond) ? beyond
                : with instanceof Filled.Earth earth ? earth.grown() : 0;
        final double apron = with.apron();
        final List<ValueObject> theirs = told.all(1, ValueObject.class);
        final Skeleton frame = (Skeleton) theirs.get(1);
        final List<Bounds> piers = new ArrayList<>();
        for (final Bounds foot : ((Bearings) theirs.get(0)).feet()) {
            // grown beyond the foot it answers, but never beyond the building's own sides
            final Spot least = new Spot(Math.max(-frame.wide(), foot.least().across() - grown), 0,
                    Math.max(-frame.deep(), foot.least().along() - grown));
            final Spot most = new Spot(Math.min(frame.wide(), foot.most().across() + grown), 0,
                    Math.min(frame.deep(), foot.most().along() + grown));
            final double down = new Reaching(ground, stands).down(least, most, LEAST);
            piers.add(new Bounds(new Spot(least.across(), down, least.along()), most));
        }
        double lowest = -LEAST;
        // its apron every way, and as much further before its front as it says
        final double near = -frame.deep() - apron - with.less();
        final double far = frame.deep() + apron + with.more();
        for (double x = -frame.wide() - apron; x <= frame.wide() + apron; x += LOOKED) {
            for (double z = near; z <= far; z += LOOKED) {
                final Spot under = stands.onLand(x, z);
                lowest = Math.min(lowest, ground.solid(under.across(), under.along()) - stands.foot());
            }
        }
        // and no pier goes deeper than the block it is of, however steeply the land falls between the spots looked at
        for (final Bounds pier : piers) {
            lowest = Math.min(lowest, pier.least().up());
        }
        return new Anchors(new Bounds(new Spot(-frame.wide() - apron, lowest, near), new Spot(frame.wide() + apron, 0,
                far)), piers);
    }
}
