package melons.innocent.powertrain.parts;

import melons.innocent.parts.core.Made;

/**
 * What a connecting rod is made to, in centimetres, but how long it is, which where its ends are says.
 *
 * @param beam  what is between its ends
 * @param big   its end round the crankpin
 * @param eye   its end round the piston's pin
 * @param round how many flat sides what is round in it is round in
 * @param made  what it is made of
 */
public record RodFigures(Beam beam, BigEnd big, Eye eye, int round, Made made) {

    /**
     * An I beam, its web in the way the rod swings.
     *
     * @param foot    how far over the crankpin's middle it begins
     * @param head    how far under the piston's pin's middle it ends
     * @param deep    how deep it is at its foot, the way it swings
     * @param shallow the same at its head
     * @param wide    how wide its flanges are, along the crank
     * @param web     how thick its web is
     * @param flange  how thick its flanges
     * @param steps   how many lengths it is drawn in
     */
    public record Beam(double foot, double head, double deep, double shallow, double wide, double web, double flange,
                       int steps) {
    }

    /**
     * Its end round the piston's pin, a ring.
     *
     * @param wide  how wide it is, along the crank
     * @param outer how far round it is
     * @param inner how far round its hole
     */
    public record Eye(double wide, double outer, double inner) {
    }

    /** Its end round the crankpin: a ring of one piece, or in two halves. */
    public sealed interface BigEnd {

        /** How wide it is, along the crank. */
        double wide();

        /** How far round its hole is. */
        double inner();
    }

    /**
     * One made with its cap on it, as one part.
     *
     * @param wide  how wide it is
     * @param outer how far round it is
     * @param inner how far round its hole
     * @param bolts how far either side its bolts are
     * @param round how far round a bolt is
     * @param down  how far under the crankpin's middle a bolt goes
     * @param up    how far over it
     */
    public record Whole(double wide, double outer, double inner, double bolts, double round, double down,
                        double up) implements BigEnd {
    }

    /**
     * One its cap comes off, a part of its own.
     *
     * @param wide   how wide it is
     * @param inner  how far round its hole is
     * @param half   how far either side it reaches where it parts
     * @param square how far over and under that it stays as wide
     * @param neck   how far either side it reaches where its beam begins, and at its cap's foot
     * @param cap    how thick its cap is under its hole
     * @param bolts  how far either side its bolts are
     * @param head   how far round a bolt's head is
     * @param high   how high a bolt's head is
     * @param sunk   how far a bolt's head is let into the cap
     */
    public record Parted(double wide, double inner, double half, double square, double neck, double cap, double bolts,
                         double head, double high, double sunk) implements BigEnd {
    }

    /** How far from the crankpin's middle its big end reaches, its bolts with it. */
    public double reach() {
        return switch (big) {
            case Whole w -> Math.max(w.outer(), Math.hypot(w.bolts() + w.round(), w.down()));
            case Parted p -> Math.max(Math.hypot(p.neck(), p.inner() + p.cap()),
                    Math.hypot(p.half(), p.square() + p.high()));
        };
    }
}
