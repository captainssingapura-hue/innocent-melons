package melons.innocent.grounds.works.under;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.grounds.core.Slant;

import java.util.List;

/**
 * A bridge, as specified: what it supports; its deck, a slab as wide as that and a verge on either side, on a girder
 * under its middle; its piers; and how the land is dug away beside and behind it where it would be in the deck's way.
 * Its surface is had from what it supports. It is written beforehand, with the land in mind, and says nothing of it:
 * its piers go down past the land, and end there. In metres.
 *
 * @param name     what it is called
 * @param supports what lies on it, one after another the way it goes
 * @param slab     how thick its slab is
 * @param girder   the girder under that
 * @param piers    its piers, one after another the way it goes
 * @param clears   how the land is dug away, where it comes as high as the deck
 */
public record Bridge(String name, List<Part> supports, double slab, Girder girder, List<Pier> piers,
                     Sides.Side clears) implements Supporting {

    private static final double METRE = 100;

    /** A girder, so wide and so deep under the slab. */
    public record Girder(double wide, double deep) implements Scalar {

        public Girder {
            if (!(wide > 0 && deep > 0)) {
                throw new IllegalArgumentException("a girder is some way wide and deep: " + wide + ", " + deep);
            }
        }
    }

    /**
     * A pier.
     *
     * @param along how far along the bridge its middle is
     * @param wide  how wide it is across the bridge
     * @param thick and along it
     * @param down  how far its foot is under the bridge's surface
     */
    public record Pier(double along, double wide, double thick, double down) implements Scalar {

        public Pier {
            if (!(along > 0 && wide > 0 && thick > 0 && down > 0)) {
                throw new IllegalArgumentException("a pier stands somewhere along a bridge, some way wide, thick and"
                        + " deep: " + along + ", " + wide + ", " + thick + ", " + down);
            }
        }
    }

    public Bridge {
        supports = List.copyOf(supports);
        piers = List.copyOf(piers);
        if (supports.isEmpty() || !(slab > 0)) {
            throw new IllegalArgumentException(name + " supports something, on a slab some way thick");
        }
        for (int k = 1; k < piers.size(); k++) {
            if (!(piers.get(k).along() > piers.get(k - 1).along())) {
                throw new IllegalArgumentException("the piers of " + name + " are told one after another: " + piers);
            }
        }
    }

    /** How deep slab and girder are together. */
    public double deep() {
        return slab + girder.deep();
    }

    /** How the land is dug away from its deck: up from its underside. */
    Slant cleared() {
        return new Slant(clears.steep(), clears.out() * METRE);
    }
}
