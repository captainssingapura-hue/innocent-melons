package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * One blade of a rotor that lies flat, drawn about its hub, in centimetres: broad near its root and narrow at its tip,
 * turned up far more there than here, for its tip goes so much faster; thick at the edge that goes first and sharp at
 * the other.
 *
 * @param reach how far it reaches from the hub
 * @param wide  how wide it is, one part with another
 * @param pitch how far it is turned up, three quarters of the way out, in radians
 * @param way   which way round it goes, seen from over it: one, to the right; less one, to the left
 */
record Blade(double reach, double wide, double pitch, int way) {

    /** How many places along it its shape is given at; how far out each is, how wide it is there and how turned up. */
    private static final int PLACES = 6;
    private static final double THICK = 0.13;

    /** Its form, as it stands {@code round} from straight ahead. */
    Mesh mesh(final double round) {
        final Faces faces = new Faces();
        final List<Vec3[]> all = new ArrayList<>();
        for (int place = 0; place < PLACES; place++) {
            all.add(cut(place, round));
        }
        for (int place = 0; place + 1 < PLACES; place++) {
            final Vec3[] in = all.get(place);
            final Vec3[] out = all.get(place + 1);
            for (int corner = 0; corner < in.length; corner++) {
                final int next = (corner + 1) % in.length;
                four(faces, in[corner], in[next], out[next], out[corner]);
            }
        }
        final Vec3[] root = all.getFirst();
        final Vec3[] tip = all.getLast();
        four(faces, root[3], root[2], root[1], root[0]);
        four(faces, tip[0], tip[1], tip[2], tip[3]);
        return faces.formed();
    }

    /** Four corners in order round it, whichever way round the blade goes. */
    private void four(final Faces faces, final Vec3 a, final Vec3 b, final Vec3 c, final Vec3 d) {
        if (way > 0) {
            faces.four(a, b, c, d);
        } else {
            faces.four(d, c, b, a);
        }
    }

    /** The edge that goes first, the top, the edge that goes last and the underside, at a place along it. */
    private Vec3[] cut(final int place, final double round) {
        final double share = switch (place) {
            case 0 -> 0.07;
            case 1 -> 0.2;
            case 2 -> 0.45;
            case 3 -> 0.75;
            case 4 -> 0.95;
            default -> 1;
        };
        final double chord = wide * switch (place) {
            case 0 -> 0.55;
            case 1 -> 1.25;
            case 2 -> 1.15;
            case 3 -> 0.95;
            case 4 -> 0.75;
            default -> 0.4;
        };
        // a screw's: as far up for every turn, whichever part of it goes round, but for the root, held back from it
        final double up = Math.min(Math.toRadians(38), Math.atan(0.75 * Math.tan(pitch) / share));
        final Vec3 out = new Vec3(Math.sin(round), 0, Math.cos(round));
        final Vec3 on = new Vec3(out.z(), 0, -out.x()).times(way);
        final Vec3 first = on.times(Math.cos(up)).plus(new Vec3(0, Math.sin(up), 0));
        final Vec3 over = on.times(-Math.sin(up)).plus(new Vec3(0, Math.cos(up), 0)).times(THICK * chord / 2);
        final Vec3 middle = out.times(share * reach);
        final Vec3 thickest = middle.plus(first.times(0.05 * chord));
        return new Vec3[] {middle.plus(first.times(0.3 * chord)), thickest.plus(over), middle.minus(first.times(0.7
                * chord)), thickest.minus(over)};
    }
}
