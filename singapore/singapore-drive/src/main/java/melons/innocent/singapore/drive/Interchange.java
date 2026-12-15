package melons.innocent.singapore.drive;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.design.Layout;
import melons.innocent.road.rising.Levels;
import melons.innocent.road.rising.Raising;
import melons.innocent.road.spec.Network;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.tiles.Roads;
import melons.innocent.singapore.roads.Around;
import melons.innocent.singapore.roads.Expressways;

import java.util.List;

/**
 * Where the Pan-Island and the Central Expressway cross: every expressway and slip road that comes near, all of each,
 * on flat ground, raised a little on earth of its own, more where one passes over another, and sunk in its tunnels;
 * their banking left in the specification, which eases their bends by it, though they are drawn and driven level
 * across. In centimetres.
 */
public record Interchange() implements StatelessFunctionalObject {

    /** Where they cross, and how far round it a road comes near. */
    static final double X = 465_000;
    static final double Z = -195_000;
    private static final double REACH = 90_000;
    /** How much higher a road passing over another is, in metres: a deck, and headroom for a lorry under it. */
    private static final double CLEAR = 6.6;
    /** How high over the ground one lies of itself, on earth made up under it. */
    private static final double RAISED = 1.2;

    /** Its specification. */
    public Raising.Raised raised() {
        final Standards standards = standards();
        final Network near = new Around(X, Z, REACH).of(new Layout(new Expressways().network(), standards));
        return new Raising(standards, new Levels(CLEAR, RAISED)).raised(near);
    }

    /** It laid out, for tiles to be made of. */
    public Roads roads() {
        return new Roads(new Layout(raised().network(), standards()));
    }

    private Standards standards() {
        return new Standards(List.of(new CommonStandard()));
    }
}
