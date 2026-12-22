package melons.innocent.grounds.works;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Pad;
import melons.innocent.grounds.core.Relief;

import java.util.List;

/**
 * What a groundwork digs out of the land: a level floor at the foot of what it bears, with room to go round its block,
 * and sides up from there to where they come out of the land, wherever that is. It is the groundwork's own, all of it,
 * and whoever puts the two together only passes it on.
 */
public record CutOf(Attribute anchors, Attribute site, Attribute land) implements Derivation {

    /** The room left to go round the block, and how much its sides go up for as much out, in centimetres. */
    private static final double ROOM = 150;
    private static final double RISE = 1;

    /** How far clear of the land its sides end, how far apart that is looked for, and the furthest. */
    private static final double CLEAR = 50;
    private static final double STEP = 50;
    private static final double FURTHEST = 20_000;

    @Override
    public String name() {
        return "what a groundwork cuts out of the land";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(anchors, site, land)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> own = told.all(0, ValueObject.class);
        final Bounds block = ((Anchors) own.get(0)).block();
        final Site site = (Site) own.get(1);
        // round the middle of the block, which may reach further before its building than behind it, facing as it does
        final Spot middle = site.onLand(block.middle().across(), block.middle().along());
        final Site stands = new Site(middle.across(), middle.along(), site.foot(), site.facing());
        final double wide = block.most().across() - block.middle().across() + ROOM;
        final double deep = block.most().along() - block.middle().along() + ROOM;
        return new Pad(stands.across(), stands.along(), wide, deep, stands.foot(), RISE, out((Relief) own.get(2),
                stands, wide, deep), stands.facing());
    }

    /** How far out its sides go before they are clear of the land all round. */
    private double out(final Relief land, final Site stands, final double wide, final double deep) {
        for (double out = 0; out <= FURTHEST; out += STEP) {
            if (highest(land, stands, wide + out, deep + out) + CLEAR <= stands.foot() + RISE * out) {
                return out;
            }
        }
        throw new IllegalStateException("what is dug at " + stands + " never comes out of the land");
    }

    /** The highest the land is round an oblong, facing as it does. */
    private double highest(final Relief land, final Site stands, final double wide, final double deep) {
        double highest = Double.NEGATIVE_INFINITY;
        for (double share = -1; share <= 1; share += 1.0 / 16) {
            for (final int side : new int[] {-1, 1}) {
                final Spot before = stands.onLand(share * wide, side * deep);
                final Spot beside = stands.onLand(side * wide, share * deep);
                highest = Math.max(highest, Math.max(land.made(before.across(), before.along()), land.made(beside
                        .across(), beside.along())));
            }
        }
        return highest;
    }
}
