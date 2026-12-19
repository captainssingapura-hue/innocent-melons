package melons.innocent.tenancies.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.signs.lettering.Fit;
import melons.innocent.signs.lettering.Glyphs;
import melons.innocent.signs.lettering.Letter;
import melons.innocent.signs.lettering.Writing;

import java.util.ArrayList;
import java.util.List;

/**
 * A projecting sign as it hangs at the left end of a shop's front, square to it: a round disc whose two faces glow,
 * with its letters on each reading rightly from that side, hung by two links from a steel arm that runs out from the
 * fascia over it; its brand's emblem in place of the letters where it has one. The arm, the links and the largest
 * square within the disc are pieces that are met; the disc as it is drawn, round, and its letters are sheets. The
 * disc's middle is as high as the fascia's.
 */
record Hung(Zone zone, Projecting.Disc disc, Emblem emblem, Glyphs glyphs) {

    /** The disc's radius, thickness, and how many pieces its round is drawn in. */
    private static final double RADIUS = 35;
    private static final double THICK = 12;
    private static final int SIDES = 40;
    /** How far its middle is from the room's left, how far the disc is out from the fascia, and the arm's size. */
    private static final double IN = 30;
    private static final double OUT = 20;
    private static final double ARM = 4;
    /** How far over the disc the arm is, and how far its letters stand off its faces. */
    private static final double OVER = 6;
    private static final double RAISED = 1;

    private double across() {
        return zone.left() + IN;
    }

    private double up() {
        return (zone.low() + zone.high()) / 2;
    }

    private double along() {
        return zone.front() - OUT - RADIUS;
    }

    /** The arm, the two links and the square within the disc: what is met. */
    List<Work> pieces() {
        final Cover steel = new Cover(new Materials.Steel());
        final double top = up() + RADIUS;
        final double square = RADIUS * Math.sqrt(2) * 0.97;
        return List.of(new Work("the projecting sign's arm", new Panel(new Bounds(new Spot(across() - ARM / 2,
                        top + OVER, along() - RADIUS - 5), new Spot(across() + ARM / 2, top + OVER + ARM,
                        zone.front())),
                        steel)),
                new Work("the projecting sign's first link", link(along() - RADIUS / 2, top, steel)),
                new Work("the projecting sign's second link", link(along() + RADIUS / 2, top, steel)),
                new Work("the projecting sign's disc", new Panel(new Bounds(new Spot(across() - THICK / 2 + 1,
                        up() - square / 2, along() - square / 2), new Spot(across() + THICK / 2 - 1, up() + square / 2,
                        along() + square / 2)), glowing(disc.face()))));
    }

    private Panel link(final double at, final double top, final Cover steel) {
        final double half = ARM / 4;
        return new Panel(new Bounds(new Spot(across() - half, top - 3, at - half), new Spot(across() + half,
                top + OVER, at + half)), steel);
    }

    /** The disc drawn round, and its letters on both faces. */
    List<Sheet> sheets() {
        final Sheeting sheeting = new Sheeting();
        final List<Sheet> all = new ArrayList<>();
        final List<Patch> round = new ArrayList<>();
        for (final int side : List.of(-1, 1)) {
            final Plane face = face(side);
            round.addAll(sheeting.disc(face, RADIUS, SIDES));
            final List<Letter> drawn = new Emblems(emblem).written(RADIUS * 1.2);
            final List<Letter> letters = drawn.isEmpty() ? new Writing(glyphs).written(disc.letters(), new Fit(
                    RADIUS * 1.3, RADIUS * 0.8, true)) : drawn;
            final Colour colour = drawn.isEmpty() ? disc.colour() : emblem.colour();
            final Plane raised = face.forward(RAISED);
            all.add(sheeting.faces(letters, raised, glowing(colour)));
            all.add(sheeting.walls(letters, raised, RAISED, glowing(colour)));
        }
        round.addAll(sheeting.rim(face(-1), RADIUS, THICK, SIDES));
        all.add(new Sheet(round, glowing(disc.face())));
        return all;
    }

    /**
     * One of the disc's faces, toward the least across ({@code side} -1) or the most: its right is such that its
     * letters read rightly from that side.
     */
    private Plane face(final int side) {
        return new Plane(new Spot(across() + side * THICK / 2, up(), along()), new Spot(0, 0, side),
                new Spot(0, 1, 0), new Spot(side, 0, 0));
    }

    private Cover glowing(final Colour colour) {
        return new Cover(new Materials.LitPaper(), colour.red(), colour.green(), colour.blue(), false);
    }
}
