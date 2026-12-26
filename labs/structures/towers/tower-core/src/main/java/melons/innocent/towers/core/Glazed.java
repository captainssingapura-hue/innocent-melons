package melons.innocent.towers.core;

import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;

import java.util.List;
import java.util.function.Function;

/**
 * A panel as it is made, in its own frame: across along the wall from its edge, up from its floor, and along out of
 * the building. It knows neither which side it is on nor how high up.
 */
public record Glazed(Cell cell) {

    /** The pieces of one half of it, that half being in {@code state}: its wall's, or its pane's. */
    public List<Panel> pieces(final PanelState state, final Half half) {
        return switch (state) {
            case Intact intact -> whole().stream().filter(piece -> piece.cover().clear() == (half == Half.GLASS))
                    .toList();
            case Nothing nothing -> List.of();
            default -> throw new IllegalArgumentException("a half of a panel is whole or gone, not " + state);
        };
    }

    private Panel at(final Function<Bounds, Panel> of, final double u0, final double u1, final double v0,
                     final double v1, final double d0, final double d1) {
        return of.apply(new Made().box(u0, u1, v0, v1, d0, d1));
    }

    private List<Panel> whole() {
        final Made made = new Made();
        final double w = cell.wide();
        final double h = cell.high();
        return switch (cell.envelope()) {
            case Envelope.CurtainWall wall -> List.of(at(made::steel, 0, w, 0, 90, 0, 6),
                    at(made::steel, 0, 8, 90, h, 0, 12), at(made::glass, 8, w, 90, h, 2, 4));
            case Envelope.Mirrored wall -> List.of(at(made::steel, 0, w, 0, 90, 0, 6),
                    at(made::steel, 0, 8, 90, h, 0, 12), at(made::coated, 8, w, 90, h, 2, 4));
            case Envelope.Banded banded -> List.of(at(made::concrete, 0, w, 0, 130, 0, 20),
                    at(made::concrete, 0, w, h - 40, h, 0, 20), at(made::glass, 0, w, 130, h - 40, 6, 8));
            case Envelope.Punched punched -> List.of(at(made::brick, 0, w, 0, 100, 0, 25),
                    at(made::brick, 0, w, h - 80, h, 0, 25), at(made::brick, 0, w * 0.25, 100, h - 80, 0, 25),
                    at(made::brick, w * 0.75, w, 100, h - 80, 0, 25),
                    at(made::glass, w * 0.25, w * 0.75, 100, h - 80, 8, 10));
            case Envelope.Finned finned -> List.of(at(made::concrete, 0, w, 0, 60, 0, 10),
                    at(made::bronze, 0, 12, 0, h, 0, 60), at(made::glass, 12, w, 60, h, 0, 2));
        };
    }
}
