package melons.innocent.grounds.works;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Pad;
import melons.innocent.grounds.core.growing.Claim;
import melons.innocent.grounds.core.growing.Part;

import java.util.List;

/**
 * The ground that a building's groundwork takes, in the land's frame: all under the building, however far that is over
 * the land; and whatever is dug round it.
 */
record TakesOf(Attribute anchors, Attribute site, Attribute cut) implements Derivation {

    @Override
    public String name() {
        return "what ground a building's groundwork takes";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(anchors, site, cut)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> own = told.all(0, ValueObject.class);
        final Bounds block = ((Anchors) own.get(0)).block();
        final Site site = (Site) own.get(1);
        final Spot least = block.least();
        final Spot most = block.most();
        final Flat foot = new Flat(List.of(site.onLand(least.across(), least.along()), site.onLand(most.across(), least
                .along()), site.onLand(most.across(), most.along()), site.onLand(least.across(), most.along())));
        // the pit's floor, and the four sides that go up from it
        final List<Flat> pit = ((Pad) own.get(2)).flats();
        return new Claim().and(Part.Is.RAISED, List.of(foot)).and(Part.Is.DUG, pit.subList(0, 1)).and(Part.Is.CUT, pit
                .subList(1, pit.size()));
    }
}
