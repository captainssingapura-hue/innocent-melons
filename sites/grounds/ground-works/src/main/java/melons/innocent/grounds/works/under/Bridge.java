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

    /**
     * A girder under the slab.
     *
     * @param wide  how wide it is
     * @param deeps how deep, at places one after another; as deep before the first and after the last as there, and
     *              between two of them curved, going on level from the one that is less deep
     */
    public record Girder(double wide, List<Deep> deeps) implements Scalar {

        public Girder {
            deeps = List.copyOf(deeps);
            if (!(wide > 0) || deeps.isEmpty()) {
                throw new IllegalArgumentException("a girder is some way wide and deep: " + wide + ", " + deeps);
            }
            for (int k = 1; k < deeps.size(); k++) {
                if (!(deeps.get(k).along() > deeps.get(k - 1).along())) {
                    throw new IllegalArgumentException("a girder's depths are told one after another: " + deeps);
                }
            }
        }

        /** One as deep everywhere. */
        public Girder(final double wide, final double deep) {
            this(wide, List.of(new Deep(0, deep)));
        }

        /** How deep it is so far along the bridge. */
        public double deepAt(final double along) {
            if (along <= deeps.getFirst().along()) {
                return deeps.getFirst().deep();
            }
            for (int k = 1; k < deeps.size(); k++) {
                final Deep from = deeps.get(k - 1);
                final Deep to = deeps.get(k);
                if (along <= to.along()) {
                    final double gone = (along - from.along()) / (to.along() - from.along());
                    final double off = from.deep() < to.deep() ? gone : 1 - gone;
                    return Math.min(from.deep(), to.deep()) + Math.abs(to.deep() - from.deep()) * off * off;
                }
            }
            return deeps.getLast().deep();
        }
    }

    /** How deep a girder is, so far along the bridge. */
    public record Deep(double along, double deep) implements Scalar {

        public Deep {
            if (!(along >= 0 && deep > 0)) {
                throw new IllegalArgumentException("some way deep, somewhere along a bridge: " + along + ", " + deep);
            }
        }
    }

    /**
     * A pier.
     *
     * @param along  how far along the bridge its middle is
     * @param wide   how wide its head is across the bridge
     * @param thick  and along it
     * @param down   how far its foot is under the bridge's surface
     * @param spread how far each of its sides goes out for each metre down; nothing, where it is upright
     */
    public record Pier(double along, double wide, double thick, double down, double spread) implements Scalar {

        public Pier {
            if (!(along > 0 && wide > 0 && thick > 0 && down > 0 && spread >= 0)) {
                throw new IllegalArgumentException("a pier stands somewhere along a bridge, some way wide, thick and"
                        + " deep: " + along + ", " + wide + ", " + thick + ", " + down + ", " + spread);
            }
        }

        /** One that is upright. */
        public Pier(final double along, final double wide, final double thick, final double down) {
            this(along, wide, thick, down, 0);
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

    /** How deep slab and girder are together, so far along it. */
    public double deepAt(final double along) {
        return slab + girder.deepAt(along);
    }

    /** How the land is dug away from its deck: up from its underside. */
    Slant cleared() {
        return new Slant(clears.steep(), clears.out() * METRE);
    }
}
