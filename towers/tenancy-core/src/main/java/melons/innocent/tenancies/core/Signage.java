package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.shophouses.core.Signs;

/**
 * All a shop puts up over its front: its main sign, a projecting one beside it or none, and its brand's emblem or
 * none. A tenancy's {@code sign}.
 *
 * @param sign       its main sign
 * @param projecting its projecting sign, or none
 * @param emblem     its emblem, or none
 */
public record Signage(Sign sign, Projecting projecting, Emblem emblem) implements Scalar {

    /** A main sign and a projecting one, with no emblem. */
    public Signage(final Sign sign, final Projecting projecting) {
        this(sign, projecting, new Emblem());
    }

    /** A main sign alone. */
    public Signage(final Sign sign) {
        this(sign, new Projecting.None());
    }

    /** A plain board alone. */
    public Signage(final Signs.Board board) {
        this(new Sign.Plain(board));
    }

    /** What it says first. */
    public String said() {
        return sign.said();
    }

    /** How far before its front it reaches at the most, in centimetres. */
    public double proud() {
        return Math.max(sign.proud(), projecting.proud());
    }
}
