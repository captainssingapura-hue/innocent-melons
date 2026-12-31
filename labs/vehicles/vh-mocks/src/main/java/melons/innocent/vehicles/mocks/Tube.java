package melons.innocent.vehicles.mocks;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A round body, in flat panes between one ring round it and the next, in centimetres. Any of its panes may be left out,
 * for a window to be there; and any be drawn a little over it, as a door is.
 *
 * @param rings its rings, from the hindmost to the foremost
 */
record Tube(List<Ring> rings) {

    /** How many corners a ring has, the first straight up, the next to the right. */
    static final int CORNERS = 16;

    Tube {
        rings = List.copyOf(rings);
    }

    /**
     * It cut across.
     *
     * @param along where
     * @param up    how high its middle is
     * @param half  how far it reaches to either side
     * @param tall  and how far up and down
     */
    record Ring(double along, double up, double half, double tall) {

        /** Its {@code k}th corner, so much further out. */
        Vec3 corner(final int k, final double out) {
            final double round = 2 * Math.PI * k / CORNERS;
            return new Vec3((half + out) * Math.sin(round), up + (tall + out) * Math.cos(round), along);
        }

        /** So much of the way on from this to {@code other}. */
        Ring towards(final Ring other, final double share) {
            return new Ring(on(along, other.along, share), on(up, other.up, share), on(half, other.half, share), on(
                    tall, other.tall, share));
        }

        private double on(final double one, final double other, final double share) {
            return one + (other - one) * share;
        }
    }

    /** Its panes but those {@code left} out, told by which ring they begin at and which corner. */
    Mesh skin(final BiPredicate<Integer, Integer> left) {
        final Faces faces = new Faces();
        each((ring, corner) -> !left.test(ring, corner), (ring, corner) -> faces.four(at(ring, corner, 0), at(ring + 1,
                corner, 0), at(ring + 1, corner + 1, 0), at(ring, corner + 1, 0)));
        return faces.formed();
    }

    /** The same seen from within, a little further in, from the {@code from}th ring on. */
    Mesh lining(final int from, final BiPredicate<Integer, Integer> left) {
        final Faces faces = new Faces();
        each((ring, corner) -> ring >= from && !left.test(ring, corner), (ring, corner) -> faces.four(at(ring, corner,
                -4), at(ring, corner + 1, -4), at(ring + 1, corner + 1, -4), at(ring + 1, corner, -4)));
        return faces.formed();
    }

    /** Only those {@code of} it, as panes so thick. */
    List<Mesh> panes(final BiPredicate<Integer, Integer> of, final double thick) {
        final List<Mesh> panes = new ArrayList<>();
        each(of, (ring, corner) -> {
            final Forms forms = new Forms();
            // of two threes, for the four corners need not lie flat
            panes.add(forms.pane(thick, at(ring, corner, 0), at(ring, corner + 1, 0), at(ring + 1, corner + 1, 0)));
            panes.add(forms.pane(thick, at(ring, corner, 0), at(ring + 1, corner + 1, 0), at(ring + 1, corner, 0)));
        });
        return panes;
    }

    /** Where a ring is between two corners, so far on from straight up. */
    private Vec3 on(final Ring ring, final double corner, final double out) {
        final int k = (int) Math.floor(corner);
        final Vec3 from = ring.corner(k, out);
        return from.plus(ring.corner(k + 1, out).minus(from).times(corner - k));
    }

    /** A patch over it, from so far back to so far on, over those corners, so far out. */
    Mesh patch(final double back, final double front, final double from, final double to, final double out) {
        final Faces faces = new Faces();
        final Ring hind = ring(back);
        final Ring fore = ring(front);
        for (double corner = from; corner < to; corner = Math.floor(corner) + 1) {
            final double next = Math.min(to, Math.floor(corner) + 1);
            faces.four(on(hind, corner, out), on(fore, corner, out), on(fore, next, out), on(hind, next, out));
        }
        return faces.formed();
    }

    /** How it is cut across so far along. */
    Ring ring(final double along) {
        int k = 1;
        while (k < rings.size() - 1 && rings.get(k).along() < along) {
            k++;
        }
        final Ring one = rings.get(k - 1);
        return one.towards(rings.get(k), (along - one.along()) / (rings.get(k).along() - one.along()));
    }

    private Vec3 at(final int ring, final int corner, final double out) {
        return rings.get(ring).corner(corner, out);
    }

    private void each(final BiPredicate<Integer, Integer> which, final Panes does) {
        for (int ring = 0; ring + 1 < rings.size(); ring++) {
            for (int corner = 0; corner < CORNERS; corner++) {
                if (which.test(ring, corner)) {
                    does.done(ring, corner);
                }
            }
        }
    }

    private interface Panes {
        void done(int ring, int corner);
    }
}
