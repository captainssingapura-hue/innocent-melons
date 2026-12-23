package melons.innocent.houses.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * What a roof is covered with, but its tiles: the deck of boards on the purlins, a slope each side, which is all of it
 * that is met; and what is put there for the tiles' sake, a fillet along the eaves that holds up the lowest course, a
 * board up each verge that closes the side of the outermost covers, and the mortar that the ridge's row is bedded in
 * and both slopes' uppermost courses run into.
 */
record Covering(Roofline line, Tiled tiles) {

    /** The boards up the verges: how thick, and how far under the deck they reach. */
    private static final double BOARD = 3;
    private static final double BELOW = 9;
    /** The fillet: how far from the deck's edge, and how wide. */
    private static final double IN = 0.5;
    private static final double FILLET = 4;
    private static final double HAIR = 0.05;
    /** The mortar: how far it reaches each side of the ridge, how far in it narrows, and how far short of the ends. */
    private static final double BED = 8.5;
    private static final double NARROW = 4;
    private static final double ENDS = 2;

    Fabric fabric() {
        final Spot across = new Spot(2 * line.wide(), 0, 0);
        final List<Prism> deck = both(List.of(line.at(0, 0), line.over(0), line.over(-Roofline.DECK),
                line.at(0, -Roofline.DECK)), -line.wide(), across, timber());
        final List<Prism> lining = new ArrayList<>(both(List.of(line.at(IN, 0), line.at(IN + FILLET, 0),
                line.at(IN + FILLET, under(IN + FILLET)), line.at(IN, under(IN))), -line.wide(), across, timber()));
        final double top = edge();
        final List<Spot> board = List.of(line.at(0, top), line.over(top), line.over(-Roofline.DECK - BELOW),
                line.at(0, -Roofline.DECK - BELOW));
        lining.addAll(both(board, -line.wide() - BOARD, new Spot(BOARD, 0, 0), timber()));
        lining.addAll(both(board, line.wide(), new Spot(BOARD, 0, 0), timber()));
        lining.addAll(mortar());
        return new Fabric(List.of(), deck, List.of(), lining);
    }

    /** How high the lowest course's pans are off the deck, {@code up} it from its edge. */
    private double under(final double up) {
        final Courses courses = tiles.up();
        return (tiles.arc().tile().length() - (up - courses.first()) / Math.cos(courses.tilt()))
                * Math.sin(courses.tilt()) - HAIR;
    }

    /** How high the lowest of the outermost covers' edges is off the deck. */
    private double edge() {
        final Arc arc = tiles.arc();
        return (tiles.covers() + arc.outer() * Math.cos(arc.half())) * Math.cos(tiles.up().tilt()) - HAIR;
    }

    /** The mortar along the ridge: from the decks up into the hollow of the ridge's own row. */
    private List<Prism> mortar() {
        final Arc arc = tiles.arc();
        final double middle = tiles.ridge().foot().up() + tiles.caps() * Math.cos(tiles.along().tilt());
        final double less = Math.cos(tiles.along().tilt());
        final double edge = middle + less * arc.inner() * Math.cos(arc.half()) - HAIR;
        final double high = middle + less * Math.sqrt(arc.inner() * arc.inner() - NARROW * NARROW) - HAIR;
        final double low = line.ridge() - BED * line.sine() / line.cosine();
        final Spot swept = new Spot(2 * (line.wide() - ENDS), 0, 0);
        final List<Prism> all = new ArrayList<>(both(List.of(new Spot(0, line.ridge(), 0), new Spot(0, edge, 0),
                new Spot(0, edge, BED), new Spot(0, low, BED)), ENDS - line.wide(), swept, lime()));
        all.add(new Prism(List.of(new Spot(ENDS - line.wide(), edge, -BED), new Spot(ENDS - line.wide(), edge, BED),
                new Spot(ENDS - line.wide(), high, NARROW), new Spot(ENDS - line.wide(), high, -NARROW)), swept,
                lime()));
        return all;
    }

    /** A length begun at {@code from} across with that outline in front of the middle, and its like behind it. */
    private List<Prism> both(final List<Spot> outline, final double from, final Spot swept, final Cover cover) {
        return Stream.of(1, -1).map(side -> new Prism(outline.stream().map(at -> new Spot(from, at.up(), side
                * at.along())).toList(), swept, cover)).toList();
    }

    private Cover timber() {
        return new Cover(new Materials.Timber());
    }

    private Cover lime() {
        return new Cover(new Materials.Render(), 0.78, 0.77, 0.72, false);
    }
}
