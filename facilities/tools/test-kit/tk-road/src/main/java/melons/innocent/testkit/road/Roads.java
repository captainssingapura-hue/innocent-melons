package melons.innocent.testkit.road;

import com.example.fxsuite.avatar.build.Point;
import com.example.fxsuite.historian.Civilization;
import com.example.fxsuite.historian.CommonEras;
import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.loose.Loose;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Core;
import melons.innocent.core.rest.Ground;
import melons.innocent.core.rest.State;
import melons.innocent.core.surface.Facts;
import melons.innocent.core.tick.Ticker;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.road.bridge.Carried;
import melons.innocent.road.bridge.ElevatedRoadSpec;
import melons.innocent.road.bridge.GenericElevatedRoad;
import melons.innocent.road.bridge.Piers;
import melons.innocent.road.objects.Elevated;
import melons.innocent.road.objects.Piece;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The road works' elevated road on the test ground, the one that is driven: a ramp of two lanes climbing 6% to
 * eleven metres, 120 m of viaduct on single piers, and a spiral ramp of a turn and a half round a core, eighteen
 * metres out. Every piece of it is an object of the core's world, and the world is these objects on level ground.
 * It also says what each is made of, the road asphalt and all else concrete, and that every surface is dry.
 */
public final class Roads implements Facts {

    /** How far before the ramp's foot a walk begins, in centimetres. */
    private static final double BEFORE = 400;

    private final List<Piece> pieces;
    /** Every piece's name, to be looked up each tick. */
    private final Set<String> names;
    private final State state;
    private final Core<?> core = new Core<>(new Loose());
    private final Spot foot;

    /** The road where the road works stand it. */
    public Roads() {
        this(new Spot(0, 0, 0));
    }

    /** The road moved so far across and along from where the road works stand it, in centimetres. */
    public Roads(final Spot moved) {
        final GenericElevatedRoad road = new GenericElevatedRoad();
        final ElevatedRoadSpec<Civilization, CommonEras.Contemporary> spec = new ElevatedRoadSpec<>(2, 350, 100,
                1_100, 0.06, 12_000, 3_000, Piers.SINGLE, 1_800, 1.5, Carried.CORE);
        final Elevated elevated = new Elevated(road, spec);
        this.pieces = elevated.pieces().stream().map(piece -> new Piece(piece.name(), piece.shape(),
                piece.placed().moved(moved))).toList();
        this.names = pieces.stream().map(Piece::name).collect(Collectors.toUnmodifiableSet());
        State stood = new State(new Ground(), new Ticker());
        for (final Piece piece : pieces) {
            stood = stood.stood(piece.rigid(), piece.placed());
        }
        this.state = stood;
        final Point at = road.ramp(spec).course().at(0);
        this.foot = new Spot(at.across(), at.up(), at.along()).plus(moved);
    }

    /** Every piece of the road, in the order the road has them. */
    public List<Piece> pieces() {
        return pieces;
    }

    /** The world as it begins: the pieces, each where it stands, on level ground. */
    public State state() {
        return state;
    }

    /** What ticks the world: its loose bodies fall and come to rest, and nothing of the road moves. */
    public Core<?> core() {
        return core;
    }

    /** Where a walk begins unless it is said: a little before the ramp's foot, facing up it; metres and degrees. */
    public String start() {
        return String.format(Locale.ROOT, "%.2f,%.2f,0", foot.across() / 100, (foot.along() - BEFORE) / 100);
    }

    /** What the piece called {@code name} is made of: the road asphalt, all else concrete. */
    public Material made(final String name) {
        return name.endsWith(" road") ? new Materials.Asphalt() : new Materials.Concrete();
    }

    @Override
    public Node material(final String provider, final Spot spot) {
        return names.contains(provider) ? made(provider)
                : new Materials.Turf();
    }

    @Override
    public Node condition(final String provider, final Spot spot) {
        return new Conditions.Dry();
    }
}
