package melons.innocent.bodyshop.spec;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.bodyshop.existences.BumperParts;
import melons.innocent.frame.spec.Thicknesses;

/**
 * A truck's front bumper said as figures: one sheet of steel, with an opening in its middle and a net across that, and
 * a fog lamp at each corner.
 *
 * @param lines its shape
 * @param holds what holds it
 * @param cup   how its lamps are let in
 * @param mesh  the net in its opening
 * @param rim   how wide the bezel round that is, and how far that goes in over it
 * @param thick how thick each kind of its parts is
 */
public record Bumper(BumperLines lines, BumperHolds holds, LampCup cup, GrilleLines.Mesh mesh, Rim rim,
                     Thicknesses thick) {

    /**
     * A bezel's width.
     *
     * @param out how far out from the opening it goes
     * @param in  and how far in over it
     */
    public record Rim(double out, double in) {
    }

    /** The day cab's: its skin 2.5 mm thick, so that it weighs what a seller says such do. */
    public Bumper() {
        this(new BumperLines(), new BumperHolds(), new LampCup(0, 0.3, 1, 0.8, 0.25, 0.35, 5), new GrilleLines.Mesh(2,
                0.25), new Rim(2.5, 0.8), new Thicknesses(0.25).with(new BumperParts.BumperBezel(), 0.3)
                .with(new BumperParts.BumperScreen(), 0.15).with(new BumperParts.BumperBracket(), 0.6)
                .with(new BumperParts.BumperStay(), 0.4));
    }

    /** The same, {@code part} {@code centimetres} thick. */
    public Bumper thickened(final Leaf<?> part, final double centimetres) {
        return new Bumper(lines, holds, cup, mesh, rim, thick.with(part, centimetres));
    }
}
