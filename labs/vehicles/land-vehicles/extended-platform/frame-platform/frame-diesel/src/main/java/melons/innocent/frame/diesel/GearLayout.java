package melons.innocent.frame.diesel;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Spot;

/**
 * Where each of a diesel's gears is and how it turns, one from another: the crank's on the crank's line, the camshafts'
 * on theirs, and what is between them where their teeth just reach each other.
 *
 * @param plan  where its camshafts are
 * @param gears what its gears are made to
 */
record GearLayout(HeadPlan plan, GearFigures gears) {

    private GearFigures.Teeth teeth() {
        return gears.teeth();
    }

    /** The crank's, a tooth straight up at rest. */
    Gearing crank() {
        return new Gearing(new Spot(0, 0), teeth().crank(), gears.main(), 1, Math.PI / 2);
    }

    /** The oil pump's. */
    Gearing oil() {
        return crank().turning(beside(crank().at(), gears.places().oil(), gears.main().apart(teeth().crank(),
                teeth().oil())), teeth().oil());
    }

    /** The first idler. */
    Gearing first() {
        return crank().turning(beside(crank().at(), gears.places().first(), gears.main().apart(teeth().crank(),
                teeth().first())), teeth().first());
    }

    /** The compressor's. */
    Gearing compressor() {
        return first().turning(beside(first().at(), gears.places().compressor(), gears.main().apart(teeth().first(),
                teeth().compressor())), teeth().compressor());
    }

    /** The second idler: as far from the first and from the third as their teeth ask, on the left of both. */
    Gearing second() {
        final Spot one = first().at();
        final Spot three = thirdAt();
        final double near = gears.main().apart(teeth().first(), teeth().second());
        final double far = gears.main().apart(teeth().second(), teeth().third());
        final double apart = one.distance(three);
        if (apart >= near + far) {
            throw new IllegalArgumentException("the second idler reaches only one of the first and the third");
        }
        final Spot way = new Spot((three.u() - one.u()) / apart, (three.v() - one.v()) / apart);
        final double along = (near * near - far * far + apart * apart) / (2 * apart);
        final double off = Math.sqrt(near * near - along * along);
        return first().turning(new Spot(one.u() + way.u() * along - way.v() * off,
                one.v() + way.v() * along + way.u() * off), teeth().second());
    }

    /** The fuel pump's. */
    Gearing fuel() {
        return second().turning(beside(second().at(), gears.places().fuel(), gears.main().apart(teeth().second(),
                teeth().fuel())), teeth().fuel());
    }

    /** The third idler, where the second turns it. */
    Gearing third() {
        return second().turning(thirdAt(), teeth().third());
    }

    /** The third idler, where it turns the fifth. */
    Gearing small() {
        return third().with(teeth().small(), gears.cams());
    }

    /** The fifth idler. */
    Gearing fifth() {
        return small().turning(fifthAt(), teeth().fifth());
    }

    /** The inlets' camshaft's, or the exhausts'. */
    Gearing camshaft(final boolean in) {
        return fifth().turning(camshaftAt(in), teeth().camshaft());
    }

    private Spot thirdAt() {
        return beside(fifthAt(), gears.places().third(), gears.cams().apart(teeth().small(), teeth().fifth()));
    }

    /** Midway between the camshafts, as far under them as its teeth reach theirs. */
    private Spot fifthAt() {
        final Spot cam = camshaftAt(false);
        final double reach = gears.cams().apart(teeth().fifth(), teeth().camshaft());
        return new Spot(0, cam.v() - Math.sqrt(reach * reach - cam.u() * cam.u()));
    }

    private Spot camshaftAt(final boolean in) {
        final Vec3 at = plan.at(in, plan.swinging(in).cam(), 0);
        return new Spot(at.x(), at.y());
    }

    /** {@code apart} from {@code from}, {@code way} degrees from straight up, to the right. */
    private Spot beside(final Spot from, final double way, final double apart) {
        final double turn = Math.toRadians(way);
        return new Spot(from.u() + apart * Math.sin(turn), from.v() + apart * Math.cos(turn));
    }
}
