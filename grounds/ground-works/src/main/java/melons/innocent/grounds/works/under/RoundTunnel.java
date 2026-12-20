package melons.innocent.grounds.works.under;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * A round tunnel, as specified: bored through a land, which is over it as it was. A lining of concrete all round, and a
 * floor across that for what lies in it. At either end a wall across it leaves open what it opens into, which is a box
 * tunnel. Its surface is had from what it supports. In metres.
 *
 * @param name     what it is called
 * @param supports what lies in it, one after another the way it goes
 * @param wide     how far from its middle its lining begins
 * @param middle   how high over its surface its middle is
 * @param lining   how thick its lining is
 * @param floor    how thick its floor is
 * @param mouth    the wall at either end
 */
public record RoundTunnel(String name, List<Part> supports, double wide, double middle, double lining, double floor,
                          Mouth mouth) implements Supporting {

    /** A wall so thick, open as wide as the tunnel's surface is, and so high over that. */
    public record Mouth(double high, double thick) implements Scalar {
    }

    public RoundTunnel {
        supports = List.copyOf(supports);
        if (supports.isEmpty() || !(wide > 0 && lining > 0 && floor > 0 && mouth.high() > 0 && mouth.thick() > 0)) {
            throw new IllegalArgumentException(name + " supports something, in a lining some way round and thick");
        }
        if (!(Math.abs(middle) < wide)) {
            throw new IllegalArgumentException("the surface of " + name + " is in it");
        }
    }

    /** How far from its middle the land begins. */
    double bored() {
        return wide + lining;
    }
}
