package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.spec.CabSkins;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.bodyshop.spec.RoofLines;
import melons.innocent.bodyshop.spec.Traced;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;

import java.util.List;

/**
 * The five amber lamps on a truck's roof, over its windscreen, by which it is seen how wide and how high it is: three
 * close together in the middle, and one near each edge.
 *
 * @param skins what covers the cab, the roof among it
 */
record RoofLamps(CabSkins skins) {

    static final String MIDDLE = "middle roof lamp";
    static final String BESIDE = "roof lamp beside it";
    static final String EDGE = "roof lamp at the edge";
    private static final Vec3 OUT = new Vec3(0, 1, 0.5);
    private static final double FINE = 2;
    private static final double OFF = 0.05;
    /** Where they are along the roof, by its ribs' ends. */
    private static final double ALONG = 108;
    /** How far apart the middle ones are, and how far out the others, in centimetres. */
    private static final double APART = 16.5;
    private static final double EDGED = 80;
    /** How wide each is, how long, how high. */
    private static final double WIDE = 9;
    private static final double LONG = 3;
    private static final double HIGH = 1.6;

    List<Piece> pieces() {
        return List.of(lamp(MIDDLE, 0), lamp(BESIDE, APART), lamp(EDGE, EDGED));
    }

    List<Joint> joints() {
        return List.of(joint(MIDDLE, 0), joint(BESIDE, APART), joint(EDGE, EDGED));
    }

    private Piece lamp(final String name, final double across) {
        final double out = counted(across);
        final double half = WIDE / 2 * counted(1);
        return new Piece(name, Group.SIGNALS, new ServiceParts.MarkerLamp(), across > 0, Material.PLASTIC, roof().sheet(
                new Traced(List.of(ALONG - LONG / 2, ALONG + LONG / 2, ALONG + LONG / 2, ALONG - LONG / 2),
                        List.of(out - half, out - half, out + half, out + half)), List.of(), -HIGH, HIGH - OFF));
    }

    private Joint joint(final String name, final double across) {
        return new Joint(SkinMade.ROOF, name, roof().at(ALONG, counted(across), 0), Joining.BOLTED);
    }

    /** How a rib of the roof is counted, so far {@code across}. */
    private double counted(final double across) {
        return across * RoofLines.TURNS / skins.over(ALONG, RoofLines.TURNS).across();
    }

    /** The roof's outer face, by its ribs' ends along and how they are counted out. */
    private Faced roof() {
        return new Faced(s -> {
            final Place at = skins.over(s.u(), s.v());
            return new Vec3(at.across(), at.up(), at.along());
        }, OUT, FINE);
    }
}
