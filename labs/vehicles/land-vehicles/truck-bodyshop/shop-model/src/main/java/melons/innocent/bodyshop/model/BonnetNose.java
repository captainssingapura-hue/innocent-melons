package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.BonnetParts;
import melons.innocent.bodyshop.spec.Bonnet;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A bonnet's nose: flat, as the shell's last rib is, over that and leaning as it leans, and on down below that as
 * wide as it is there, with an opening through it.
 *
 * @param bonnet the bonnet's figures
 */
record BonnetNose(Bonnet bonnet) {

    private static final int CORNER = 6;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    /** How far its back is off the shell's edge. */
    private static final double OFF = 0.3;

    Mesh mesh() {
        final Vec3 up = up();
        final List<Spot> round = new ArrayList<>(edge());
        round.add(new Spot(round.getLast().u(), 0));
        round.add(new Spot(round.getFirst().u(), 0));
        return new Plate(round, List.of(opening()), middle(0), ACROSS, up, thick()).mesh();
    }

    /** Its edge where the shell is, across and up it, from the right over to the left. */
    List<Spot> edge() {
        final Vec3 up = up();
        final Vec3 foot = foot();
        return rib().stream().map(p -> new Spot(p.across(), at(p).minus(foot).dot(up))).toList();
    }

    /** Where the shell is bonded to it, in the middle of its top. */
    Vec3 top() {
        final List<Place> rib = rib();
        return at(rib.get(rib.size() / 2));
    }

    /** The place {@code far} up its middle from its lower edge, {@code off} its middle, ahead. */
    Vec3 up(final double far, final double off) {
        return middle(off).plus(up().times(far));
    }

    /** The way it goes up, and the way it faces. */
    Vec3 up() {
        return top().minus(low()).unit();
    }

    Vec3 ahead() {
        return ACROSS.cross(up());
    }

    double thick() {
        return bonnet.thick().of(new BonnetParts.GrilleSurround());
    }

    private Vec3 middle(final double off) {
        return foot().plus(ahead().times(OFF + thick() / 2 + off));
    }

    /** The middle of its lower edge. */
    private Vec3 foot() {
        final Vec3 up = up();
        return low().minus(up.times((low().y() - bonnet.shell().foot()) / up.y()));
    }

    /** The middle between the shell's lower edges. */
    private Vec3 low() {
        final Place low = rib().getFirst();
        return new Vec3(0, low.up(), low.along());
    }

    private List<Place> rib() {
        return bonnet.ribs().over(bonnet.ribs().nose());
    }

    private List<Spot> opening() {
        final Bonnet.Opening is = bonnet.nose();
        final double slant = up().y();
        final double low = (is.low() - foot().y()) / slant;
        final double high = (is.high() - foot().y()) / slant;
        final List<Spot> all = new ArrayList<>();
        for (int corner = 0; corner < 4; corner++) {
            final double u = (corner == 0 || corner == 3 ? 1 : -1) * (is.half() - is.round());
            final double v = corner < 2 ? high - is.round() : low + is.round();
            for (int s = 0; s <= CORNER; s++) {
                final double turn = Math.PI / 2 * (corner + (double) s / CORNER);
                all.add(new Spot(u + is.round() * Math.cos(turn), v + is.round() * Math.sin(turn)));
            }
        }
        return all;
    }

    private Vec3 at(final Place place) {
        return new Vec3(place.across(), place.up(), place.along());
    }
}
