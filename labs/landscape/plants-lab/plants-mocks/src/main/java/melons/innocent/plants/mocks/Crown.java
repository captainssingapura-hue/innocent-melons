package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/** The crown of a tree in full leaf, as a few flat faces have it. */
public sealed interface Crown {

    /** How high its top is over the tree's foot. */
    double top();

    /** Its leaves. */
    Vec3 tint();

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
    }

    /**
     * One ring.
     *
     * @param up  how high it is
     * @param out how far out
     */
    record Ring(double up, double out) {
    }
}
