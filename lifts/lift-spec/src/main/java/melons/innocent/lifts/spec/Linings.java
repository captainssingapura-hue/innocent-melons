package melons.innocent.lifts.spec;

import java.util.List;
import java.util.Optional;

/** The linings there are to choose from, and which a lift has where nobody says. Anybody may say one of their own. */
public record Linings() {

    private static final int WARM = 0xfff0d8;
    private static final int WHITE = 0xf4f7fa;

    /** Steel panels, a hard dark floor and one flat light: what a block of flats has, and most offices. */
    public Lining plain() {
        final Finish steel = new Finish(Finish.Of.STEEL);
        return new Lining("plain", new Lining.Walls(new Finish(Finish.Of.PAINT, 0x3a3d42), 70, 0.6,
                List.of(new Lining.Course(12, new Finish(Finish.Of.PAINT, 0x3a3d42)), new Lining.Course(240, steel))),
                new Finish(Finish.Of.RUBBER), new Lining.Overhead(new Finish(Finish.Of.PAINT, 0xd9dad8),
                new Finish(Finish.Of.LAMP, WHITE), 1, 1, 0.6, 0.6),
                Optional.of(new Lining.Bars(List.of(90.0), 4, new Finish(Finish.Of.PAINT, 0x3a3d42))), Optional.empty(),
                new Lining.Fronts(steel, steel, steel, 8));
    }

    /** Timber over stone with bronze between, a stone floor, a ceiling all of light, and a stone surround. */
    public Lining luxury() {
        final Finish bronze = new Finish(Finish.Of.BRONZE);
        final Finish stone = new Finish(Finish.Of.STONE);
        return new Lining("luxury", new Lining.Walls(bronze, 60, 1.6, List.of(new Lining.Course(30, stone),
                new Lining.Course(240, new Finish(Finish.Of.TIMBER)))), stone, new Lining.Overhead(bronze,
                new Finish(Finish.Of.LAMP, WARM), 3, 3, 0.92, 0.92),
                Optional.of(new Lining.Bars(List.of(92.0), 4, bronze)), Optional.of(bronze),
                new Lining.Fronts(bronze, bronze, stone, 25));
    }

    /** Painted walls, darker where they are knocked, a steel floor, bars where a trolley strikes, strip lights. */
    public Lining industrial() {
        final Finish low = new Finish(Finish.Of.PAINT, 0x4d5f58);
        return new Lining("industrial", new Lining.Walls(low, 120, 0.8, List.of(new Lining.Course(120, low),
                new Lining.Course(240, new Finish(Finish.Of.PAINT, 0xb9beb6)))), new Finish(Finish.Of.STEEL),
                new Lining.Overhead(new Finish(Finish.Of.PAINT, 0xb9beb6), new Finish(Finish.Of.LAMP, WHITE), 2, 1,
                        0.16, 0.8),
                Optional.of(new Lining.Bars(List.of(25.0, 60.0, 95.0), 12, new Finish(Finish.Of.TIMBER))),
                Optional.empty(), new Lining.Fronts(low, new Finish(Finish.Of.PAINT, 0xc79a2b),
                new Finish(Finish.Of.STEEL), 12));
    }

    /** All of them. */
    public List<Lining> all() {
        return List.of(plain(), luxury(), industrial());
    }

    /** The one a lift has that is for {@code use}, where nobody says. */
    public Lining of(final Use use) {
        return switch (use) {
            case HOTEL -> luxury();
            case INDUSTRY, GOODS -> industrial();
            case HOMES, OFFICES -> plain();
        };
    }
}
