package melons.innocent.extended.gearbox;

import melons.innocent.vehiclelab.forms.Spot;

/**
 * How big a dry clutch with one disc is, in centimetres; along it, from the face of the flywheel it is bolted to.
 *
 * @param facing how far round what the disc is gripped by is, outside and inside
 * @param thick  how thick the disc is there
 * @param hub    its hub: how far round, and how far round the shaft in it
 * @param along  from where to where its hub is, ahead less than nought: in the flywheel's hollow
 * @param drum   the two plates its springs are between: how far round, and how thick each is
 * @param sprung from where to where those are
 * @param spring its springs: how far from its middle, and how far round
 * @param count  how many it has
 * @param cover  what is bolted to the flywheel
 * @param press  what is pressed on the disc
 */
public record ClutchFigures(Spot facing, double thick, Spot hub, Spot along, Spot drum, Spot sprung, Spot spring,
                            int count, Cover cover, Press press) {

    /**
     * What is bolted to the flywheel round the disc and holds the spring.
     *
     * @param flange how far round what it is bolted by is, outside and inside
     * @param bolts  how far from its middle its bolts are, and how far round
     * @param drum   how far round what goes behind from that is
     * @param sheet  how thick it is
     * @param deep   how far behind the flywheel it ends
     * @param mouth  how far round the hole in its end is
     */
    public record Cover(Spot flange, Spot bolts, double drum, double sheet, double deep, double mouth) {
    }

    /**
     * What is pressed on the disc, and the spring that presses it, dished like a plate and slit from its middle.
     *
     * @param plate how far round it is, outside and inside
     * @param thick how thick it is
     * @param ridge what the spring presses on: its middle's way out, and how far it stands behind the plate
     * @param sheet how thick the spring is
     * @param reach how far round the spring is, and how far round the hole in it
     * @param slits how many fingers it is slit into
     */
    public record Press(Spot plate, double thick, Spot ridge, double sheet, Spot reach, int slits) {
    }

    /** How far behind the flywheel the spring's fingers end, where they are pushed. */
    public double fingers() {
        return thick + press.thick() + press.ridge().v() + press.sheet();
    }
}
