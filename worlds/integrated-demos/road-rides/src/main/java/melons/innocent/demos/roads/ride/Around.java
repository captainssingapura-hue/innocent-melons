package melons.innocent.demos.roads.ride;

import melons.innocent.core.onboard.Lookout;
import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.air.Air;
import melons.innocent.core.collision.Nearby;
import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Round;
import melons.innocent.core.free.Solids;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.tick.Tick;
import melons.innocent.core.touch.Touching;
import melons.innocent.grounds.walk.Stacked;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;

/**
 * What is round a vehicle and what it draws, gathered for its engine a tick at a time from a scene: every solid it may
 * reach in the tick, the land known from all that stands on it, and how its tyres hold on what each is made of, in the
 * state the ground is in; on what does not say, as on concrete. For one vehicle, on one thread: what is round it is
 * asked of the scene as it comes to more, and so is what is round whatever it draws.
 */
final class Around {

    /** How much further than it can come is gathered, in metres. */
    private static final double MORE = 0.3;
    private static final double CM = 100;

    private final List<Nearby> nearby = new ArrayList<>();
    private final Supplier<Scene> scene;
    private final Touching touching;
    private final Controls controls;
    private final GroundIs ground;
    private final Winds winds;
    private final Lookout lies;

    /** In {@code scene} as it is each time, on the tyres {@code controls} say, which hold as {@code touching} says. */
    Around(final Supplier<Scene> scene, final Touching touching, final Controls controls, final GroundIs ground) {
        this(scene, touching, controls, ground, new Winds(), new LooksDown());
    }

    /** The same, in the air that {@code winds} say, over what {@code lies} there. */
    Around(final Supplier<Scene> scene, final Touching touching, final Controls controls, final GroundIs ground,
           final Winds winds, final Lookout lies) {
        this.lies = lies;
        this.winds = winds;
        this.scene = scene;
        this.touching = touching;
        this.controls = controls;
        this.ground = ground;
    }

    /** The same on the tyres that {@code others} say. */
    Around on(final Controls others) {
        return new Around(scene, touching, others, ground, winds, lies);
    }

    /** {@code now} with all that is round it for its next tick, {@code seconds} long, and round all it draws. */
    Rough gathered(final Rough now, final double seconds) {
        final Iterator<Nearby> next = nearby(now.all().size()).iterator();
        return now.round(one -> of(one, next.next(), seconds));
    }

    /** What is round {@code now} alone, for a tick so long. */
    Round of(final Rough now, final double seconds) {
        return of(now, nearby(1).getFirst(), seconds);
    }

    /** What is round whatever goes as {@code moves} says and asks so far round it, in metres, for a tick so long. */
    Round round(final Moves moves, final double reach, final double seconds) {
        return of(moves, reach, nearby(1).getFirst(), seconds);
    }

    /** The same round something else, that goes along with it: a load under it. */
    Round beside(final Moves moves, final double reach, final double seconds) {
        return of(moves, reach, nearby(2).getLast(), seconds);
    }

    /** What whoever flies by itself sees of it. */
    Lookout lies() {
        return lies;
    }

    /** The air {@code at} a spot, in metres, at {@code tick}. */
    Air air(final Spot at, final Tick tick) {
        return winds.at(at, tick.count() * tick.seconds());
    }

    /** As many of what looks round one as there are of them, the same ones each time. */
    private List<Nearby> nearby(final int many) {
        while (nearby.size() < many) {
            nearby.add(new Nearby(any -> true));
        }
        return nearby;
    }

    private Round of(final Rough now, final Nearby nearby, final double seconds) {
        return of(now.moves(), now.build().reach(), nearby, seconds);
    }

    private Round of(final Moves moves, final double reach, final Nearby nearby, final double seconds) {
        final Scene here = scene.get();
        final Bounds box = new Bounds(moves.at().times(CM), (reach + moves.goes().length() * seconds + MORE) * CM);
        // both as they are at this tick, whatever is set in it
        final Node tyre = controls.tyre();
        final Node state = ground.now();
        return new Solids(here, nearby.solids(here, box), box, Stacked.LAND::equals, of -> touching.hold(tyre, of
                .orElseGet(Materials.Concrete::new), state));
    }
}
