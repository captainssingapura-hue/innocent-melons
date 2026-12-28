package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Part;
import melons.innocent.powertrain.parts.ConnectingRod;
import melons.innocent.powertrain.parts.Piston;

/**
 * What moves in one cylinder, made to the engine's {@link CylinderFigures}, where the crank at rest puts it: the
 * piston, up its bore as far as its rod reaches from the pin; the gudgeon pin through it; and the connecting rod
 * between that and the crankpin.
 *
 * @param figures the engine's figures
 * @param bank    which bank, from nought
 * @param k       which cylinder in it, from nought
 */
record Cylinder(EngineFigures figures, int bank, int k) {

    private static final Vec3 ALONG = new Vec3(0, 0, 1);

    /** How near the crank's axis its piston comes, up its bore, at the bottom of its stroke: its skirt's foot. */
    double reach() {
        return new CylinderFigures(figures).reach();
    }

    /** What it is called: its bank and its place in the bank, from one. */
    String called() {
        return figures.name() + " " + (bank + 1) + "." + (k + 1);
    }

    /** The way its bore points, up from the crank. */
    Vec3 up() {
        return new BlockForm(figures).up(bank);
    }

    /** Where its crankpin is under its rod, at rest. */
    Vec3 bigEnd() {
        return bigEnd(0);
    }

    /** The same, the crank turned {@code turned} degrees on. */
    Vec3 bigEnd(final double turned) {
        return new CrankFigures(figures).pin(bank, k, turned);
    }

    /** Where its gudgeon pin is: up the bore as far as the rod reaches from the crankpin, at rest. */
    Vec3 smallEnd() {
        return smallEnd(0);
    }

    /** The same, the crank turned {@code turned} degrees on. */
    Vec3 smallEnd(final double turned) {
        final Vec3 p = bigEnd(turned);
        final Vec3 flat = new Vec3(p.x(), p.y(), 0);
        final double along = flat.dot(up());
        final double s = along + Math.sqrt(figures.rod() * figures.rod() - flat.dot(flat) + along * along);
        return up().times(s).plus(ALONG.times(p.z()));
    }

    /** Where its bore meets the deck, on the bore's axis. */
    Vec3 deck() {
        return up().times(figures.deck()).plus(ALONG.times(figures.along(bank, k)));
    }

    /** The connecting rod. */
    Part rod() {
        return new ConnectingRod(new CylinderFigures(figures).rod(), bigEnd(), smallEnd(), ALONG)
                .part(figures.name() + " rod " + where());
    }

    /** The piston. */
    Part piston() {
        return new Piston(new CylinderFigures(figures).piston(), smallEnd(), up(), ALONG)
                .part(figures.name() + " piston " + where(), deck());
    }

    /** How deep its piston's crown is dished: nought, but in a pushrod engine. */
    double dish() {
        return new CylinderFigures(figures).dish();
    }

    /** The gudgeon pin, through the piston's bosses and the rod's small end. */
    Part gudgeon() {
        return new CylinderFigures(figures).gudgeon().part(figures.name() + " gudgeon pin " + where(), smallEnd(),
                ALONG);
    }

    private String where() {
        return (bank + 1) + "." + (k + 1);
    }
}
