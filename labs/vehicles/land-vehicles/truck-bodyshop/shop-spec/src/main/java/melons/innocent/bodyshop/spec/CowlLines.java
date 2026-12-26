package melons.innocent.bodyshop.spec;

import melons.innocent.bodyshop.existences.CabParts;

import java.util.List;

/**
 * The sheet at a windscreen's foot, half as wide as it is, by how far out: from on the cowl beam ahead under the glass,
 * and on under the bonnet's back edge, lower toward its sides as that is. In the cab's own frame, in centimetres; all
 * chosen.
 *
 * @param half  how far out it goes
 * @param level how high its underside is as far as the glass, on the beam
 * @param glass how far along that is, by how far out
 * @param front and its front edge
 * @param high  how much lower that is
 */
public record CowlLines(double half, double level, Flowing glass, Flowing front, Flowing high) {

    /** How far on its front edge is as it is counted from its back, and the glass. */
    public static final double FRONT = 20;
    static final double GLASS = 10;
    /** Where its back edge leaves the beam, to go round the hinge post's front, and has; and how far along that is. */
    private static final double PAST = 90;
    private static final double ROUND = 95;
    private static final double AHEAD = 152.6;

    /** That for a day cab's and a sleeper's. */
    public CowlLines() {
        this(101.3, 86.6, new Flowing(List.of(0.0, 40.0, 60.0, 80.0, 90.0, 101.3),
                List.of(164.4, 162.2, 159.0, 154.6, 154.2, 154.2)),
                new Flowing(List.of(0.0, 34.0, 46.0, 54.0, 82.0, 93.3, 101.3),
                List.of(165.3, 165.3, 165.5, 167.0, 167.0, 157.5, 157.5)),
                new Flowing(List.of(0.0, 46.0, 57.0, 66.0, 80.0, 86.0, 93.3, 101.3),
                List.of(0.0, 0.7, 2.3, 2.7, 4.7, 7.7, 7.7, 7.7)));
    }

    /** Its top, {@code out} on the right or, less than nought, the left, {@code counted} from its back. */
    public Place at(final double out, final double counted, final SafetyCell cell) {
        final double far = Math.abs(out);
        final CrossLines.Bowed beam = cell.across().cowl();
        final double inner = cell.side().out() - cell.sections().hinge().wide() / 2;
        final double bent = Math.max(0, (far - beam.half()) / (inner - beam.half()));
        final double on = beam.side() + beam.by() * (1 - bent) + cell.sections().beam().wide() / 2 - 1.5;
        final double past = Math.clamp((far - PAST) / (ROUND - PAST), 0, 1);
        final double back = on + (AHEAD - on) * past;
        final double top = level + cell.thick().of(new CabParts.CowlPanel());
        final Place under = new Place(out, top, glass.of(far));
        if (counted <= GLASS) {
            return new Place(out, top, back + (under.along() - back) * counted / GLASS);
        }
        return under.plus(new Place(out, top - high.of(far), front.of(far)).minus(under).times((counted - GLASS)
                / (FRONT - GLASS)));
    }
}
