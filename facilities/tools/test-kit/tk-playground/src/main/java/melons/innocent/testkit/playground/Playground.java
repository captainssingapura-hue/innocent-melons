package melons.innocent.testkit.playground;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.Entered;
import com.example.fxsuite.vulkan.onfoot.FirstWalker;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.OnFoot;
import com.example.fxsuite.vulkan.onfoot.OnThings;
import com.example.fxsuite.vulkan.onfoot.Setting;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moves.Solid;
import melons.innocent.core.rest.Core;
import melons.innocent.core.rest.Ground;
import melons.innocent.core.rest.State;
import melons.innocent.core.rest.Still;
import melons.innocent.core.subworld.ByParts;
import melons.innocent.core.subworld.Inner;
import melons.innocent.core.subworld.Level;
import melons.innocent.core.subworld.Parted;
import melons.innocent.core.subworld.Pieces;
import melons.innocent.core.subworld.Rooms;
import melons.innocent.core.subworld.Walkable;
import melons.innocent.core.surface.Facts;
import melons.innocent.core.tick.Ticker;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Pairing;
import melons.innocent.physics.existences.SubEngines;
import melons.innocent.physics.existences.SubWorlds;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedSet;
import java.util.TreeMap;

/**
 * The playground as whatever walks in it asks: every piece of every lane a sub-world of its own in the spatial
 * index, with what there is to walk on of it, and the same pieces as things of the core's world for an engine that
 * goes by those. The walk engines that may be tried here are made here, and one is added by adding it to
 * {@link #engines}.
 */
public final class Playground implements Setting, Facts {

    private final List<Lane> lanes;
    private final Map<String, Walkable> surfaces = new TreeMap<>();
    private final Map<String, Solid> solids = new TreeMap<>();
    private final Entered entered;

    /** The playground of every station there is. */
    public Playground() {
        this(new Stations().lanes());
    }

    /** A playground of {@code lanes} alone. */
    public Playground(final List<Lane> lanes) {
        this.lanes = List.copyOf(lanes);
        final List<Inner> things = new ArrayList<>();
        for (final Piece piece : pieces()) {
            things.add(new Parted(piece.name(), piece.kind(), piece.parts()));
            surfaces.put(piece.name(), piece.surface());
            solids.put(piece.name(), new Solid(new Pieces(piece.parts()), Optional.of(piece.surface())));
        }
        this.entered = new Entered(things, Map.of(new Pairing.Pair(new SubWorlds.GenericSubWorld(),
                new SubEngines.GenericSubEngine()), new ByParts()));
    }

    /** Every lane, station by station. */
    public List<Lane> lanes() {
        return lanes;
    }

    /** Every piece of every lane. */
    public List<Piece> pieces() {
        return lanes.stream().flatMap(lane -> lane.pieces().stream()).toList();
    }

    /** The walk engines that may have charge here: those for a figure on two legs, the town's first, then the robot. */
    public Engines engines() {
        State state = new State(new Ground(), new Ticker());
        for (final Piece piece : pieces()) {
            state = state.stood(piece.rigid(), piece.placed());
        }
        return new Engines(this, List.of(new OnFoot(this),
                new SurfaceWalk(this),
                new FirstWalker(this, new OnThings(new Core<>(new Still()), state, this)), new FourWalk(this)));
    }

    /** From now on a figure is taken to be {@code share} of its full size. */
    public void sized(final double share) {
        entered.sized(share);
    }

    @Override
    public double scale() {
        return entered.scale();
    }

    @Override
    public double wide() {
        return entered.wide();
    }

    @Override
    public double tall() {
        return entered.tall();
    }

    @Override
    public Bounds figure(final Spot feet) {
        return entered.figure(feet);
    }

    @Override
    public List<Walkable> surfaces() {
        return List.of(new Level("the ground", new SubWorlds.GenericOpenGround(), 0, 1));
    }

    @Override
    public SortedSet<String> named(final Bounds where) {
        return entered.named(where);
    }

    @Override
    public List<Walkable> within(final SortedSet<String> names) {
        return names.stream().map(surfaces::get).toList();
    }

    @Override
    public List<Solid> solids(final SortedSet<String> names) {
        return names.stream().map(solids::get).toList();
    }

    @Override
    public Rooms.Near around(final Bounds perimeter) {
        return entered.around(perimeter);
    }

    @Override
    public SortedSet<String> barring(final Bounds figure) {
        return entered.barring(figure);
    }

    @Override
    public Node material(final String provider, final Spot spot) {
        return new Materials.Concrete();
    }

    @Override
    public Node condition(final String provider, final Spot spot) {
        return new Conditions.Dry();
    }
}
