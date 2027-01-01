package melons.innocent.parts.panels;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A panel's mock, made to its sheet alone: a plate, and on it blocks and drums of flat faces in plain colours, whose
 * knobs, hands, switches and lights move.
 *
 * @param sheet the sheet
 */
public record PanelMock(PanelSheet sheet) {

    private static final double PLATE = 0.6;
    private static final int SIDES = 12;
    private static final String METAL = "#3b4047";
    private static final String FRAME = "#15171a";
    private static final String FACE = "#22262b";
    private static final String GRIP = "#8b9198";
    private static final String MARK = "#f3ecd2";
    private static final String LIGHT = "#59616b";

    /** Its pieces, each before those that stand on it. */
    public List<Piece> pieces() {
        final List<Piece> pieces = new ArrayList<>();
        pieces.add(new Piece(Optional.empty(), Piece.Moves.STAYS, METAL, new Block(sheet.wide(), sheet.high(), 0,
                PLATE, 0.02).facets(), new Vec3(0, 0, 0)));
        sheet.fittings().forEach(one -> pieces.addAll(fitted(one)));
        return pieces;
    }

    private List<Piece> fitted(final Fitting one) {
        final double wide = one.wide();
        final double high = one.high();
        final Block frame = new Block(wide, high, PLATE, 0.3, 0.06);
        return switch (one.sort()) {
            case BUTTON -> List.of(stays(one, FRAME, frame), piece(one, Piece.Moves.LIGHTS, LIGHT, new Block(0.82
                    * wide, 0.78 * high, PLATE + 0.3, 0.5, 0.1)));
            case SWITCH -> List.of(stays(one, FRAME, frame), piece(one, Piece.Moves.THROWN, GRIP, new Block(0.4 * wide,
                    0.4 * high, PLATE + 0.3, 1.2, 0.2)));
            case KNOB -> List.of(stays(one, FRAME, round(wide, PLATE, 0.2, 0.02)), stays(one, GRIP, round(0.84 * wide,
                    PLATE + 0.2, 1.4, 0.14)), piece(one, Piece.Moves.TURNS, MARK, new Block(mark(0.05 * wide, 0.1
                            * wide, 0.34 * wide), PLATE + 1.6, 0.05, 0)));
            case LEVER -> lever(one, frame);
            case GAUGE -> List.of(stays(one, GRIP, round(wide, PLATE, 0.5, 0.05)), stays(one, FACE, round(0.9 * wide,
                    PLATE + 0.5, 0.05, 0)), piece(one, Piece.Moves.TURNS, MARK, new Block(mark(0.02 * wide, 0, 0.38
                            * wide), PLATE + 0.55, 0.1, 0)), stays(one, GRIP, round(0.1 * wide, PLATE + 0.65, 0.1,
                                    0)));
            case LAMP -> List.of(stays(one, FRAME, round(wide, PLATE, 0.3, 0.05)), piece(one, Piece.Moves.LIGHTS,
                    LIGHT, new Block(new Round(0.76 * wide, SIDES).corners(), PLATE + 0.3, 0.4, 0.3)));
            case SCREEN -> List.of(stays(one, FRAME, frame), stays(one, FACE, new Block(0.94 * wide, 0.84 * high, PLATE
                    + 0.3, 0.02, 0)));
        };
    }

    /** A slot, a mark beside it for each place its handle clicks into, and the handle over it. */
    private List<Piece> lever(final Fitting one, final Block frame) {
        final double wide = one.wide();
        final List<Piece> pieces = new ArrayList<>(List.of(stays(one, FRAME, frame), stays(one, METAL, new Block(0.12
                * wide, 0.88 * one.high(), PLATE + 0.3, 0.02, 0))));
        for (int place = 0; place < one.places(); place++) {
            final double up = one.slid(place / (one.places() - 1.0));
            pieces.add(stays(one, MARK, new Block(List.of(new double[] {0.28 * wide, up - 0.05}, new double[] {0.44
                    * wide, up - 0.05}, new double[] {0.44 * wide, up + 0.05}, new double[] {0.28 * wide, up + 0.05}),
                            PLATE + 0.3, 0.02, 0)));
        }
        pieces.add(piece(one, Piece.Moves.SLIDES, GRIP, new Block(0.5 * wide, 0.13 * one.high(), PLATE + 0.32, 1.3,
                0.12)));
        return pieces;
    }

    /** From so far up to so far up, so much to either side. */
    private List<double[]> mark(final double aside, final double from, final double to) {
        return List.of(new double[] {-aside, from}, new double[] {aside, from}, new double[] {aside, to}, new double[] {
            -aside, to});
    }

    private Block round(final double across, final double from, final double out, final double in) {
        return new Block(new Round(across, SIDES).corners(), from, out, in);
    }

    private Piece stays(final Fitting one, final String colour, final Block block) {
        return piece(one, Piece.Moves.STAYS, colour, block);
    }

    private Piece piece(final Fitting one, final Piece.Moves moves, final String colour, final Block block) {
        return new Piece(Optional.of(one), moves, colour, block.facets(), new Vec3(one.across(), one.up(), 0));
    }
}
