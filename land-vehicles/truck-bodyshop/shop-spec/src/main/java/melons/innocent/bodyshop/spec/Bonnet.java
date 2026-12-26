package melons.innocent.bodyshop.spec;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.bodyshop.existences.BonnetParts;
import melons.innocent.frame.spec.Thicknesses;

/**
 * A truck's bonnet said as figures: one moulded piece over its engine, with its wings, that tips forward on two hinges
 * low in front, and lies on two rubbers on the cab's front behind. In the truck's frame: from its middle, over the
 * ground, and ahead of its front axle.
 *
 * @param shell  its top's and its sides' lines
 * @param wings  its wings'
 * @param nose   the opening in its nose
 * @param grille the grille over that
 * @param lamp   the headlamp in its right wing
 * @param hang   what it tips on and rests on
 * @param tipped how far it is tipped forward, in degrees
 * @param thick  how thick each kind of its parts is
 */
public record Bonnet(BonnetLines shell, WingLines wings, Opening nose, GrilleLines grille, LampLines lamp,
                     BonnetHang hang, double tipped, Thicknesses thick) {

    /** As far as it tips. */
    public static final double OPEN = 60;

    /**
     * The opening in the nose, its corners round.
     *
     * @param half  how far out it reaches
     * @param low   how high its lower edge is
     * @param high  and its upper one
     * @param round how round its corners are
     */
    public record Opening(double half, double low, double high, double round) {
    }

    public Bonnet {
        if (tipped < 0 || tipped > OPEN) {
            throw new IllegalArgumentException("it tips from nought to " + OPEN + " degrees, not " + tipped);
        }
    }

    /** The day cab's, shut: moulded 4.5 mm thick, a guess at what such are, on steel. */
    public Bonnet() {
        this(new BonnetLines(), new WingLines(), new Opening(56, 99.5, 151, 5), new GrilleLines(),
                new LampLines(), new BonnetHang(), 0,
                new Thicknesses(0.45).with(new BonnetParts.BonnetHingeBracket(), 0.8)
                        .with(new BonnetParts.BonnetHingeArm(), 0.8).with(new BonnetParts.BonnetRest(), 0.5)
                        .with(new BonnetParts.Grille(), 0.3).with(new BonnetParts.GrilleScreen(), 0.15));
    }

    /** The same, tipped forward so many {@code degrees}. */
    public Bonnet tipped(final double degrees) {
        return new Bonnet(shell, wings, nose, grille, lamp, hang, degrees, thick);
    }

    /** The same, {@code part} {@code centimetres} thick. */
    public Bonnet thickened(final Leaf<?> part, final double centimetres) {
        return new Bonnet(shell, wings, nose, grille, lamp, hang, tipped, thick.with(part, centimetres));
    }

    /** Its shell's shape. */
    public BonnetRibs ribs() {
        return new BonnetRibs(shell);
    }

    /** The middle of its right wing, begun against the outside of the shell. */
    public WingFace wing() {
        return new WingFace(shell, wings, (thick.of(new BonnetParts.BonnetWing())
                + thick.of(new BonnetParts.BonnetShell())) / 2);
    }
}
