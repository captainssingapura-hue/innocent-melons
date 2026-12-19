package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.shophouses.core.Signs;

/**
 * The sign over a shop's way in, as a style and the wording it carries, each style built once and sized to the front
 * it is on: a plain painted board with stroke letters; a lit box, a shallow box across the front whose face glows; or
 * letters standing off a fascia, solid and thick. Every style is drawn only: none is in anybody's way.
 */
public sealed interface Sign extends Scalar {

    /** How far before its front it reaches at the most, in centimetres. */
    double proud();

    /** What it says first. */
    String said();

    /** The simplest: a painted board on the fascia, its name in the engine's own stroke letters, glowing. */
    record Plain(Signs.Board board) implements Sign {

        @Override
        public double proud() {
            return 2;
        }

        @Override
        public String said() {
            return board.name();
        }
    }

    /**
     * A lit box: a shallow box across the front over its way in, 15 cm deep, its face glowing in {@code face}, its
     * main line raised a little off the face in {@code letters} and its second line under in {@code second}, thin
     * returns round its edge in {@code returns}.
     */
    record LitBox(Wording wording, Colour face, Colour letters, Colour second, Colour returns) implements Sign {

        @Override
        public double proud() {
            return 12;
        }

        @Override
        public String said() {
            return wording.main();
        }
    }

    /**
     * Letters standing off a fascia: solid letters 6 cm thick, standing 5 cm proud of a fascia painted {@code fascia},
     * plain or slatted (upright slats with gaps between); their faces glowing softly in {@code letters}, their second
     * line under in {@code second}.
     */
    record StandOff(Wording wording, Colour letters, Colour second, Colour fascia, boolean slatted) implements Sign {

        @Override
        public double proud() {
            return 12;
        }

        @Override
        public String said() {
            return wording.main();
        }
    }
}
