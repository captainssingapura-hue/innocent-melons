package melons.innocent.building.scene;

import com.example.fxsuite.avatar.build.Solid;
import com.example.fxsuite.avatar.sim.Vec2;
import com.example.fxsuite.building.Structure;
import com.example.fxsuite.existence.Elements;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.physics.existences.SubWorlds;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;

/**
 * A building as an umbrella object: its storeys and its roof, and in each the parts of it by their own shapes, named
 * as they were named when it was built, and the rooms the building says it has, each a space to be in. The storeys are
 * found from the building's floors where its rooms do not tell them. Nothing is said of any one building.
 *
 * <p>A building says only that there is a door in a doorway, and fills it with a board. What is hung there is for
 * whoever asks to say, and where they hang nothing the doorway stands open. A pane of glass is there, and bars whoever
 * comes at it.
 *
 * @param structure what was built
 * @param doors     what is hung in a doorway filled with such a board, and how it stands in the building; or nothing
 */
public record BuildingInScene(Structure structure, Function<Solid, Optional<Umbrella.Fitted>> doors) {

    /** What was built, every doorway standing open. */
    public BuildingInScene(final Structure structure) {
        this(structure, board -> Optional.empty());
    }

    /** How near two floors are to be one storey's, and how far under its floor a storey still has parts. */
    private static final double ONE = 120;
    private static final double UNDER = 25;
    /** How high a room is that has nothing over it. */
    private static final double OPEN = 300;

    /** How high each storey's floor is, the lowest first. */
    List<Double> storeys() {
        final List<Double> told = structure.rooms().stream().map(Structure.Room::level).distinct().sorted().toList();
        final List<Double> floors = told.isEmpty() ? structure.solids(new Elements.Floor()).stream()
                .map(this::highest).distinct().sorted().toList() : told;
        final List<Double> levels = new ArrayList<>();
        for (final double floor : floors) {
            if (levels.isEmpty() || floor > levels.getLast() + ONE) {
                levels.add(floor);
            }
        }
        return levels.isEmpty() ? List.of(0.0) : levels;
    }

    private double highest(final Solid solid) {
        return solid.corners().stream().mapToDouble(corner -> corner.up()).max().orElseThrow();
    }

    private double lowest(final Solid solid) {
        return solid.corners().stream().mapToDouble(corner -> corner.up()).min().orElseThrow();
    }

    /** What it is called that stands on the floor numbered {@code storey}. */
    private String called(final int storey) {
        return storey == 0 ? "ground floor" : "floor " + storey;
    }

    /** The building, in its own frame: its front toward along, its ground at nothing. */
    public Umbrella umbrella() {
        final List<Double> levels = storeys();
        final Map<String, Map<String, Umbrella.Fitted>> storeys = new TreeMap<>();
        for (final Structure.Part part : structure.parts()) {
            if (new PartShape(part.solid()).empty()) {
                continue;
            }
            final Optional<Umbrella.Fitted> fitted = part.element() instanceof Elements.Door
                    ? doors.apply(part.solid())
                    : Optional.of(new Umbrella.Fitted(new Frame(), new PartShape(part.solid()).umbrella()));
            fitted.ifPresent(is -> named(storeys.computeIfAbsent(over(part) ? "roof"
                    : called(storey(levels, part.solid())), empty -> new TreeMap<>()), part.solid().name(), is));
        }
        for (final Structure.Room room : structure.rooms()) {
            int at = 0;
            while (at + 1 < levels.size() && levels.get(at + 1) <= room.level() + UNDER) {
                at++;
            }
            named(storeys.computeIfAbsent(called(at), empty -> new TreeMap<>()), "room",
                    new Umbrella.Fitted(new Frame(), new Plain(bounds(room), new SubWorlds.GenericBuilding())));
        }
        final Map<String, Umbrella.Fitted> all = new TreeMap<>();
        storeys.forEach((name, parts) -> all.put(name, new Umbrella.Fitted(new Frame(), new Made(parts))));
        return new Made(all);
    }

    private boolean over(final Structure.Part part) {
        return part.element() instanceof Elements.Roof || part.element() instanceof Elements.Parapet;
    }

    /** Which storey a part is of: the highest whose floor is no higher than the part's middle, or hardly. */
    private int storey(final List<Double> levels, final Solid solid) {
        final double middle = (highest(solid) + lowest(solid)) / 2;
        int storey = 0;
        while (storey + 1 < levels.size() && levels.get(storey + 1) - UNDER <= middle) {
            storey++;
        }
        return storey;
    }

    /** Puts a part among {@code parts} by its name, and by a number besides where there is one of that name. */
    private void named(final Map<String, Umbrella.Fitted> parts, final String name,
                       final Umbrella.Fitted part) {
        String unused = name;
        for (int number = 2; parts.containsKey(unused); number++) {
            unused = name + " " + number;
        }
        parts.put(unused, part);
    }

    /** The box a room fills: round its floor's outline, and up to the lowest of whatever lies over its middle. */
    private Bounds bounds(final Structure.Room room) {
        final List<Vec2> outline = room.outline();
        final double x0 = outline.stream().mapToDouble(Vec2::x).min().orElseThrow();
        final double x1 = outline.stream().mapToDouble(Vec2::x).max().orElseThrow();
        final double z0 = outline.stream().mapToDouble(Vec2::z).min().orElseThrow();
        final double z1 = outline.stream().mapToDouble(Vec2::z).max().orElseThrow();
        final double ceiling = structure.solids().stream().filter(solid -> lowest(solid) > room.level() + UNDER)
                .filter(solid -> over(solid, (x0 + x1) / 2, (z0 + z1) / 2)).mapToDouble(this::lowest).min()
                .orElse(room.level() + OPEN);
        return new Bounds(new Spot(x0, room.level(), z0), new Spot(x1, ceiling, z1));
    }

    private boolean over(final Solid solid, final double across, final double along) {
        final Bounds round = solid.corners().stream().map(corner -> new Bounds(new Spot(corner.across(), 0,
                corner.along()), new Spot(corner.across(), 0, corner.along()))).reduce(Bounds::and).orElseThrow();
        return round.overlaps(new Bounds(new Spot(across, 0, along), 0));
    }
}
