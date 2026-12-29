package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/** The crown of a tree, as a few flat faces have it. */
public sealed interface Crown {

    /** How high its top is over the tree's foot. */
    double top();

    /** Its leaves; or its boughs, where it has none. */
    Vec3 tint();

    /** The same crown with its leaves so coloured. */
    Crown tinted(Vec3 leaves);

    /**
     * Fronds from the head of the trunk, each up and over: a palm's.
     *
     * @param foot from how high they spring
     * @param fans the fronds, the lowest first
     * @param tint their leaflets
     */
    record Fronds(double foot, List<Fan> fans, Vec3 tint) implements Crown {

        public Fronds {
            fans = List.copyOf(fans);
        }

        @Override
        public double top() {
            return fans.stream().mapToDouble(fan -> Math.max(fan.up(), fan.end())).max().orElse(foot);
        }

        @Override
        public Crown tinted(final Vec3 leaves) {
            return new Fronds(foot, fans, leaves);
        }
    }

    /**
     * Fronds alike, going round.
     *
     * @param many how many
     * @param out  how far out their tips are
     * @param up   how high they are where they bend over, half way out
     * @param end  how high their tips are
     */
    record Fan(int many, double out, double up, double end) {
    }

    /**
     * One rounded lump.
     *
     * @param middle how high its middle is
     * @param out    how far out it reaches
     * @param tall   how far its top is over its middle
     * @param tint   its leaves
     */
    record Round(double middle, double out, double tall, Vec3 tint) implements Crown {

        @Override
        public double top() {
            return middle + tall;
        }

        @Override
        public Crown tinted(final Vec3 leaves) {
            return new Round(middle, out, tall, leaves);
        }
    }

    /**
     * Cones, one standing in the other.
     *
     * @param cones each of them, the lowest first
     * @param tint  its leaves
     */
    record Cones(List<Cone> cones, Vec3 tint) implements Crown {

        public Cones {
            cones = List.copyOf(cones);
        }

        @Override
        public double top() {
            return cones.stream().mapToDouble(Cone::top).max().orElse(0);
        }

        @Override
        public Crown tinted(final Vec3 leaves) {
            return new Cones(cones, leaves);
        }
    }

    /**
     * One cone.
     *
     * @param foot how high its foot is
     * @param out  how far out it is there
     * @param top  how high its point is
     */
    record Cone(double foot, double out, double top) {
    }

    /**
     * Rings one over another, from a point under them to one over them: whatever outline a crown has.
     *
     * @param under how high the point under them is
     * @param rings the rings, the lowest first
     * @param top   how high the point over them is
     * @param tint  its leaves
     */
    record Ringed(double under, List<Ring> rings, double top, Vec3 tint) implements Crown {

        public Ringed {
            rings = List.copyOf(rings);
        }

        @Override
        public Crown tinted(final Vec3 leaves) {
            return new Ringed(under, rings, top, leaves);
        }
    }

    /**
     * One ring.
     *
     * @param up  how high it is
     * @param out how far out
     */
    record Ring(double up, double out) {
    }

    /**
     * Boughs with no leaves on them, about a stem that goes on from the trunk.
     *
     * @param foot   from where up the stem goes on
     * @param top    how high its point is
     * @param whorls the boughs, the lowest first
     * @param tint   their bark
     */
    record Boughs(double foot, double top, List<Whorl> whorls, Vec3 tint) implements Crown {

        public Boughs {
            whorls = List.copyOf(whorls);
        }

        @Override
        public Crown tinted(final Vec3 leaves) {
            return new Boughs(foot, top, whorls, leaves);
        }
    }

    /**
     * Boughs that leave the stem at one height, going round it.
     *
     * @param many  how many
     * @param foot  how high they leave it
     * @param out   how far out from it their ends are
     * @param up    and how high
     * @param thick how thick one is where it leaves it
     * @param twigs how many twigs each has, as long as the half of it
     */
    record Whorl(int many, double foot, double out, double up, double thick, int twigs) {
    }
}
