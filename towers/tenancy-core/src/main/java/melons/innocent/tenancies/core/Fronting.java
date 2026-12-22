package melons.innocent.tenancies.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.shophouses.core.Lettered;
import melons.innocent.shophouses.core.Signs;
import melons.innocent.signs.lettering.Glyphs;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A tenancy's front, set within its room at the face toward the least along. A shop's: on its lowest floor glass or
 * a shutter each side of its way in, a steel post at each side of the gap, and a fascia over them with its sign on
 * it, as its signage says: a plain board with its name written on it, a lit box, or letters standing off the fascia,
 * and a projecting sign at its left end or none; on each floor above, glass from its floor to a spandrel under the
 * floor or ceiling over it. A flat's: a wall with a window in it, or a rail at the face and a glazed wall behind a
 * balcony; a flat has no sign.
 */
record Fronting(Room room, Levels levels, Front front, Signage sign, Glyphs glyphs) {

    /** How far back the glass stands from the room's front, how thick it is, and how deep a fascia or a post is. */
    private static final double BACK = 8;
    private static final double PANE = 4;
    private static final double FASCIA = 20;
    private static final double POST = 6;
    /** How high a spandrel is, and how far a board keeps within its fascia. */
    private static final double SPANDREL = 80;
    static final double MARGIN = 10;
    /** How wide a board is at the most, and how much it leaves of the front each side. */
    private static final double BOARD = 900;
    private static final double SIDE = 50;
    /** How tall a board is before a front kept. */
    private static final double NAMED = 160;
    /** How thick a flat's front wall is, how high a door in it and a rail before it, and the least worth a piece. */
    private static final double WALL = 20;
    private static final double DOOR = 220;
    private static final double RAIL = 100;
    private static final double LEAST = 2;

    private double face() {
        return room.box().least().along();
    }

    /** How far behind the room's face what its front builds reaches. */
    double deep() {
        return switch (front) {
            case Front.Balcony balcony -> balcony.deep() + WALL;
            case Front.Windowed windowed -> WALL;
            case Front.Kept kept -> 0;
            default -> BACK + FASCIA;
        };
    }

    /** How high the floor or ceiling over floor {@code level} is underneath. */
    private double over(final int level) {
        return level + 1 < levels.tops().size() ? levels.tops().get(level + 1) - Renovation.SLAB
                : room.box().most().up();
    }

    List<Work> works() {
        return switch (front) {
            case Front.Glazed glazed -> shop(glazed.door(), glazed.at(), glazed.head(), glass());
            case Front.Shuttered shut -> shop(shut.door(), shut.at(), shut.head(), steel());
            case Front.Windowed windowed -> windowed(windowed);
            case Front.Balcony balcony -> balcony(balcony);
            case Front.Kept kept -> List.of();
        };
    }

    private List<Work> shop(final double door, final double at, final double head, final Cover infill) {
        final List<Work> all = new ArrayList<>(lowest(door, at, head, infill));
        for (int level = 1; level < levels.tops().size(); level++) {
            final double low = levels.tops().get(level);
            final double high = over(level);
            all.add(pane("the glass of floor " + (level + 1), glass(), x0(), x1(), low, high - SPANDREL));
            all.add(new Work("the spandrel of floor " + (level + 1), new Panel(box(x0(), x1(), high - SPANDREL, high,
                    face() + BACK, face() + BACK + FASCIA), render())));
        }
        return all;
    }

    private List<Work> lowest(final double door, final double at, final double head, final Cover infill) {
        final double low = levels.tops().getFirst();
        final double top = low + head;
        final double left = at - door / 2;
        final double right = at + door / 2;
        final List<Work> all = new ArrayList<>();
        if (left - POST - x0() > LEAST) {
            all.add(pane("the front left of the way in", infill, x0(), left - POST, low, top));
        }
        if (x1() - right - POST > LEAST) {
            all.add(pane("the front right of the way in", infill, right + POST, x1(), low, top));
        }
        all.add(new Work("the post left of the way in", new Panel(box(left - POST, left, low, top, face() + BACK
                - POST, face() + BACK + PANE + POST), steel())));
        all.add(new Work("the post right of the way in", new Panel(box(right, right + POST, low, top, face() + BACK
                - POST, face() + BACK + PANE + POST), steel())));
        all.add(new Work("the fascia", new Panel(box(x0(), x1(), top, over(0), face() + BACK, face() + BACK
                + FASCIA), signboard(head).fascia(render()))));
        if (sign.sign() instanceof Sign.Plain plain) {
            all.add(new Work("the board", new Panel(board(head), new Cover(new Materials.GlossPaint(),
                    plain.board().red(), plain.board().green(), plain.board().blue(), false))));
        }
        return all;
    }

    /** The sign on the fascia over a way in under a fascia beginning {@code head} over the lowest floor. */
    private Signboard signboard(final double head) {
        final double top = levels.tops().getFirst() + head;
        return new Signboard(new Zone(x0(), x1(), top, over(0), face() + BACK, face()), sign, glyphs);
    }

    /** How high the fascia begins over the lowest floor; nothing, where it is no shop's front. */
    private double head() {
        return switch (front) {
            case Front.Glazed glazed -> glazed.head();
            case Front.Shuttered shut -> shut.head();
            default -> -1;
        };
    }

    /**
     * The pieces of its sign that are met, which are no part of its fit-out: a projecting sign's, or the board before a
     * front kept, or none.
     */
    List<Work> signed() {
        if (named().isPresent()) {
            final Signs.Board board = named().get();
            return List.of(new Work("the name board", new Panel(kept(), new Cover(new Materials.GlossPaint(),
                    board.red(), board.green(), board.blue(), false))));
        }
        return head() < 0 ? List.of() : signboard(head()).pieces();
    }

    /** The board with its name before a front kept: none, where its front is its own or it has no name. */
    private Optional<Signs.Board> named() {
        return front instanceof Front.Kept && sign.sign() instanceof Sign.Plain plain && !plain.board().name().isBlank()
                ? Optional.of(plain.board()) : Optional.empty();
    }

    /** Where the board before a front kept is: across its middle, at the top of its lowest storey, standing proud. */
    private Bounds kept() {
        final double middle = (x0() + x1()) / 2;
        final double half = Math.min(BOARD, x1() - x0() - 2 * SIDE) / 2;
        final double at = face() - front.proud();
        return box(middle - half, middle + half, over(0) - MARGIN - NAMED, over(0) - MARGIN, at, at + BACK);
    }

    /** A flat's wall across its face, a window in its middle. */
    private List<Work> windowed(final Front.Windowed windowed) {
        final double low = levels.tops().getFirst();
        final double top = room.box().most().up();
        final double half = (x1() - x0()) * windowed.share() / 2;
        final double middle = (x0() + x1()) / 2;
        final double sill = low + windowed.sill();
        final double head = Math.min(top - MARGIN, low + windowed.head());
        return List.of(wall("the wall under the window", x0(), x1(), low, sill, face()),
                wall("the wall over the window", x0(), x1(), head, top, face()),
                wall("the wall left of the window", x0(), middle - half, sill, head, face()),
                wall("the wall right of the window", middle + half, x1(), sill, head, face()),
                pane("the window", glass(), middle - half, middle + half, sill, head));
    }

    /** A flat's balcony: a rail at the room's face, and a wall behind with a glazed door in its middle. */
    private List<Work> balcony(final Front.Balcony balcony) {
        final double low = levels.tops().getFirst();
        final double top = room.box().most().up();
        final double half = (x1() - x0()) * balcony.share() / 2;
        final double middle = (x0() + x1()) / 2;
        final double at = face() + balcony.deep();
        final double head = Math.min(top - MARGIN, low + DOOR);
        return List.of(new Work("the balcony's rail", new Panel(box(x0(), x1(), low, low + RAIL, face(),
                        face() + PANE), steel())),
                wall("the wall over the balcony's door", x0(), x1(), head, top, at),
                wall("the wall left of the balcony's door", x0(), middle - half, low, head, at),
                wall("the wall right of the balcony's door", middle + half, x1(), low, head, at),
                new Work("the balcony's door", new Panel(box(middle - half, middle + half, low, head, at + BACK,
                        at + BACK + PANE), glass())));
    }

    private Work wall(final String name, final double from, final double to, final double low, final double high,
                      final double at) {
        return new Work(name, new Panel(box(from, to, low, high, at, at + WALL), render()));
    }

    /** The board on the fascia, before it, in the middle of the front. */
    private Bounds board(final double head) {
        final double middle = (x0() + x1()) / 2;
        final double half = Math.min(BOARD, x1() - x0() - 2 * SIDE) / 2;
        final double top = levels.tops().getFirst() + head;
        return box(middle - half, middle + half, top + MARGIN, over(0) - MARGIN, face(), face() + BACK);
    }

    /**
     * What of its sign is drawn only: a plain board's name as glowing strokes just before it, or the sheets of a lit
     * box or of letters standing off, the main line's faces first; nothing, where it is no shop's front.
     */
    List<Sheet> sheets() {
        if (named().isPresent()) {
            return List.of(new Lettered(named().get(), kept(), false).sheet());
        }
        if (head() < 0) {
            return List.of();
        }
        final List<Sheet> all = new ArrayList<>();
        if (sign.sign() instanceof Sign.Plain plain) {
            all.add(new Lettered(plain.board(), board(head()), false).sheet());
        }
        all.addAll(signboard(head()).sheets());
        return all;
    }

    private Work pane(final String name, final Cover cover, final double from, final double to, final double low,
                      final double high) {
        return new Work(name, new Panel(box(from, to, low, high, face() + BACK, face() + BACK + PANE), cover));
    }

    private double x0() {
        return room.box().least().across();
    }

    private double x1() {
        return room.box().most().across();
    }

    private Cover glass() {
        return new Cover(new Materials.Glass(), 1, 1, 1, true);
    }

    private Cover steel() {
        return new Cover(new Materials.BrushedSteel());
    }

    private Cover render() {
        return new Cover(new Materials.Render(), 0.93, 0.91, 0.86, false);
    }

    private Bounds box(final double x0, final double x1, final double y0, final double y1, final double z0,
                       final double z1) {
        return new Bounds(new Spot(Math.min(x0, x1), Math.min(y0, y1), Math.min(z0, z1)), new Spot(Math.max(x0, x1),
                Math.max(y0, y1), Math.max(z0, z1)));
    }
}
