package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.BonnetParts;
import melons.innocent.bodyshop.spec.Bonnet;
import melons.innocent.bodyshop.spec.BonnetHang;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Hull;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a bonnet tips on and lies on, the right ones, as they are with it shut: a bracket with two ears, the arm between
 * them with the pin through it, and the shelf on the cab with its rubber.
 *
 * @param bonnet the bonnet's figures
 */
record BonnetHanging(Bonnet bonnet) {

    private static final int ROUND = 32;
    private static final double OFF = 0.05;
    /** How wide a bracket's plate is, and half as high; how much further out than the pin its eyes reach. */
    private static final double WIDE = 9;
    private static final double HALF = 6;
    private static final double EYE = 1.4;
    /** How wide an arm's foot is, how high, its web how deep and how far under the nose; a rest's likewise. */
    private static final double FOOT = 9;
    private static final double HIGH = 6;
    private static final double WEB = 1.8;
    private static final double UNDER = 0.6;
    private static final double SHELF = 8;
    private static final double PLATE = 8;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /** The bracket: a plate on the crossmember, and two ears out from it to the pin. */
    Mesh bracket() {
        final Vec3 foot = foot();
        final Vec3 pin = pin();
        final double thick = bonnet.thick().of(new BonnetParts.BonnetHingeBracket());
        final double front = foot.z() + thick;
        final List<Mesh> all = new ArrayList<>(List.of(new Blocks().box(foot.x() - WIDE / 2, foot.x() + WIDE / 2,
                foot.y() - HALF, foot.y() + HALF, foot.z() + OFF, front)));
        final List<Spot> ear = new ArrayList<>(List.of(new Spot(front, foot.y() - HALF), new Spot(front,
                foot.y() + HALF / 2)));
        ear.addAll(eye(eyed()));
        for (final int side : List.of(1, -1)) {
            all.add(upright(new Hull(ear).outline(), List.of(eye(hang().round() + OFF)),
                    pin.x() + side * hang().ears() / 2, thick));
        }
        return new Blocks().joined(all);
    }

    /** The arm: a foot flat inside the nose, a web down behind that and out under it round the pin, and the pin. */
    Mesh arm() {
        final BonnetNose nose = new BonnetNose(bonnet);
        final double thick = bonnet.thick().of(new BonnetParts.BonnetHingeArm());
        final double behind = -nose.thick() / 2 - thick / 2 - OFF;
        final Vec3 middle = nose.up(hang().inside(), behind).plus(ACROSS.times(hang().out()));
        final Vec3 pin = pin();
        final double low = -hang().inside() - UNDER;
        final List<Spot> web = beside(nose, middle, low);
        web.addAll(beside(nose, middle, HIGH / 2));
        final List<Spot> down = beside(nose, middle, low);
        down.addAll(eye(eyed()));
        final double half = hang().ears() / 2 + thick;
        return new Blocks().joined(List.of(
                new Plate(List.of(new Spot(-FOOT / 2, -HIGH / 2), new Spot(FOOT / 2, -HIGH / 2),
                        new Spot(FOOT / 2, HIGH / 2), new Spot(-FOOT / 2, HIGH / 2)), List.of(), middle, ACROSS,
                        nose.up(), thick).mesh(),
                upright(new Hull(web).outline(), List.of(), pin.x(), thick),
                upright(new Hull(down).outline(), List.of(), pin.x(), thick),
                new Shapes(ROUND).drum(pin.plus(ACROSS.times(-half)), pin.plus(ACROSS.times(half)), hang().round())));
    }

    /** The web's two edges, behind an arm's foot, {@code far} up the nose from its {@code middle}. */
    private List<Spot> beside(final BonnetNose nose, final Vec3 middle, final double far) {
        final double thick = bonnet.thick().of(new BonnetParts.BonnetHingeArm());
        final List<Spot> all = new ArrayList<>();
        for (final double off : new double[] {-thick / 2, -thick / 2 - WEB}) {
            final Vec3 at = middle.plus(nose.up().times(far)).plus(nose.ahead().times(off));
            all.add(new Spot(at.z(), at.y()));
        }
        return all;
    }

    /** The rest: a plate on the cab, a shelf ahead from its top, and a web between. */
    Mesh rest() {
        final Vec3 on = onCab();
        final double thick = bonnet.thick().of(new BonnetParts.BonnetRest());
        final double top = shelf().y();
        final double front = shelf().z() + hang().rubber() + 0.8;
        return new Blocks().joined(List.of(
                new Blocks().box(on.x() - SHELF / 2, on.x() + SHELF / 2, on.y() - PLATE / 2, top - thick,
                        on.z() + OFF, on.z() + thick),
                new Blocks().box(on.x() - SHELF / 2, on.x() + SHELF / 2, top - thick, top, on.z() + OFF, front),
                upright(List.of(new Spot(on.z() + thick, on.y() - PLATE / 2), new Spot(front, top - thick),
                        new Spot(on.z() + thick, top - thick)), List.of(), on.x(), thick)));
    }

    Mesh rubber() {
        return new Shapes(ROUND).drum(shelf().plus(UP.times(OFF)), shelf().plus(UP.times(hang().high())),
                hang().rubber());
    }

    /** Where the right one's pin is, and where its bracket is bolted on. */
    Vec3 pin() {
        return out(hang().pin());
    }

    Vec3 foot() {
        return out(hang().foot());
    }

    /** Where its arm is bolted inside the nose. */
    Vec3 bolted() {
        return new BonnetNose(bonnet).up(hang().inside(), 0).plus(ACROSS.times(hang().out()));
    }

    /** Where the rest is bolted to the cab. */
    Vec3 onCab() {
        return new Vec3(hang().rest().across(), hang().rest().up(), hang().rest().along());
    }

    /** Where the shell lies on the rubber: under it there, as low as it is over all of that. */
    Vec3 under() {
        return new Vec3(onCab().x(), lowest() - bonnet.thick().of(new BonnetParts.BonnetShell()) / 2 - OFF,
                onCab().z() + hang().reach());
    }

    /** Where the rubber stands on the shelf. */
    Vec3 shelf() {
        return under().minus(UP.times(hang().high() + OFF));
    }

    private double lowest() {
        final double far = onCab().x() + hang().rubber();
        double least = Double.MAX_VALUE;
        for (final double at : bonnet.ribs().along()) {
            if (at < onCab().z() + hang().reach() + 2 * hang().rubber()) {
                for (final Place p : bonnet.ribs().over(at)) {
                    least = p.across() >= 0 && p.across() <= far + 5 ? Math.min(least, p.up()) : least;
                }
            }
        }
        return least;
    }

    private double eyed() {
        return hang().round() + EYE;
    }

    /** A round about the pin, seen from the left: ahead to the right. */
    private List<Spot> eye(final double radius) {
        return new Outlines(ROUND).circle(new Spot(pin().z(), pin().y()), radius);
    }

    /** What is {@code drawn} along and up, {@code thick}, its middle {@code across}. */
    private Mesh upright(final List<Spot> drawn, final List<List<Spot>> holes, final double across,
                         final double thick) {
        return new Plate(drawn, holes, ACROSS.times(across), AHEAD, UP, thick).mesh();
    }

    private Vec3 out(final Place middle) {
        return new Vec3(hang().out(), middle.up(), middle.along());
    }

    private BonnetHang hang() {
        return bonnet.hang();
    }
}
