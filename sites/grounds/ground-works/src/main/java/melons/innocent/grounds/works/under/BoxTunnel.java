package melons.innocent.grounds.works.under;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.grounds.core.Ground;

import java.util.List;
import java.util.Optional;

/**
 * A box tunnel, as specified: for a road too deep in the land to lie in a cutting, and not deep enough for a round
 * tunnel. It is built from over it, in a cutting as wide as itself: a floor, two walls and a roof of concrete, and
 * earth on that as deep as the walls stand over it. One wall may have windows, where the land falls away beside it. Its
 * surface is had from what it supports. In metres.
 *
 * @param name     what it is called
 * @param supports what lies in it, one after another the way it goes
 * @param high     how high its roof is over its surface
 * @param concrete how thick it is
 * @param cover    the earth on its roof
 * @param windows  its windows; none, where the land is beside both its walls
 * @param left     how the land is dug away beside its left wall
 * @param right    and beside its right
 * @param behind   at which of its ends a round tunnel goes on from it
 */
public record BoxTunnel(String name, List<Part> supports, double high, Concrete concrete, Cover cover,
                        Optional<Windows> windows, Beside left, Beside right, Behind behind)
        implements Supporting {

    /** Earth so deep, and what it is covered with. */
    public record Cover(double deep, Ground with) implements Scalar {

        public Cover {
            if (!(deep > 0)) {
                throw new IllegalArgumentException("earth is some way deep: " + deep);
            }
        }
    }

    /** How thick its walls, its roof and its floor are; and how far a wall across its roof goes back at either end. */
    public record Concrete(double walls, double roof, double floor, double brow) implements Scalar {

        public Concrete {
            if (!(walls > 0 && roof > 0 && floor > 0 && brow > 0)) {
                throw new IllegalArgumentException("walls, a roof and a floor are some way thick");
            }
        }
    }

    /**
     * Windows along one of its walls, one after another and all alike.
     *
     * @param right whether they are in its right wall
     * @param from  how far along it the first begins
     * @param many  how many there are
     * @param wide  how wide each is
     * @param apart how far it is from one to the next
     * @param sill  how high over its surface they begin
     * @param head  and end
     */
    public record Windows(boolean right, double from, int many, double wide, double apart, double sill, double head)
            implements Scalar {

        public Windows {
            if (!(from > 0 && many > 0 && wide > 0 && apart > 0 && sill > 0 && head > sill)) {
                throw new IllegalArgumentException("windows are some way wide and high, with something between them");
            }
        }

        /** How far along it the {@code k}th begins, the first being nothing; the next ones after that. */
        public double begins(final int k) {
            return from + k * (wide + apart);
        }

        /** How far along it the last ends. */
        public double ends() {
            return begins(many - 1) + wide;
        }

        /** Whether so far along it is in one. */
        public boolean open(final double along) {
            final double gone = along - from;
            return gone > 0 && along < ends() && gone % (wide + apart) < wide;
        }
    }

    /**
     * How the land is dug away beside a wall: from the wall, so high over its surface, upward as it goes out.
     *
     * @param high   how high over its surface that begins
     * @param slopes how it goes, at places one after another
     */
    public record Beside(double high, List<Slope> slopes) implements Scalar {

        public Beside {
            slopes = List.copyOf(slopes);
        }

        /** The same, told at as few places as say it. */
        public Beside fewer() {
            return new Beside(high, sides().fewer().all().stream().map(one -> new Slope(one.along(), one.dug().steep(),
                    one.dug().out())).toList());
        }

        /** The same as the sides of an earthwork are told, with nothing banked up. */
        Sides sides() {
            return new Sides(slopes.stream().map(one -> new Sides.At(one.along(), new Sides.Side(one.steep(), one
                    .out()), new Sides.Side(1, 1))).toList());
        }
    }

    /**
     * Whether the land is dug away behind it as it is beside it: where it begins, and where it ends. It is where a
     * round tunnel goes on from it, under the land, and not where a cutting does.
     */
    public record Behind(boolean first, boolean last) implements Scalar {

        public boolean any() {
            return first || last;
        }
    }

    /** So far along: how far up it goes for a metre out, and how far out at most. */
    public record Slope(double along, double steep, double out) implements Scalar {
    }

    public BoxTunnel {
        supports = List.copyOf(supports);
        if (supports.isEmpty() || !(high > 0)) {
            throw new IllegalArgumentException(name + " supports something, under a roof some way over it");
        }
        if (windows.filter(some -> some.head() >= high).isPresent()) {
            throw new IllegalArgumentException("the windows of " + name + " end under its roof");
        }
        if (behind.any() && left.high() != right.high()) {
            throw new IllegalArgumentException("the land is dug away behind " + name + " as high as beside it");
        }
    }

    /** How high over its surface the earth on it ends, and its walls with it. */
    public double top() {
        return high + concrete.roof() + cover.deep();
    }

    Beside beside(final boolean onRight) {
        return onRight ? right : left;
    }
}
