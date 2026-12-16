package melons.innocent.demos.town;

import com.example.fxsuite.avatar.build.Point;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.interaction.Action;
import melons.innocent.core.interaction.Handled;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Laws;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Place;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Standing;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.core.working.Working;
import melons.innocent.doors.swing.DoorInScene;
import melons.innocent.road.surface.Strip;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The town as one scene. Each road's pavement, as its own section and course have it, is what the parts it is built of
 * bear a figure at, on every lane and shoulder all along, a spiral's turns each at its own height; every design of its
 * housing holds to the laws of an umbrella object; and a door opened in one block is open in no other of that design.
 */
class TownSceneTest {

    private final Town town = new Town();
    private final TownScene made = new TownScene(town);
    private final Scene scene = made.scene();

    /** The highest there is to stand on over the spot, no more than a step over {@code high} or under it. */
    private Optional<Double> top(final double across, final double along, final double high) {
        final Place place = new Place(new Bounds(new Spot(across, high - 50, along), new Spot(across, high + 50,
                along)));
        return scene.solids(place, 0).stream().map(scene::standing).map(solid -> solid.top(across, along, high + 50,
                100)).flatMap(Optional::stream).map(Standing.Top::high).max(Double::compare);
    }

    @Test
    void everyRoadBearsAFigureAtItsTruePavementAllAlongIt() {
        for (final Roads.Way way : town.roads().ways()) {
            final Swept pavement = new Swept(way.name(), way.kind(), way.section(), way.course(), 2, 1);
            double least = Double.POSITIVE_INFINITY;
            double most = Double.NEGATIVE_INFINITY;
            for (double far = 100; far < way.course().length() - 60; far += 137.7) {
                final Point line = way.course().at(far);
                final double heading = way.course().heading(far);
                for (int strip = 0; strip < way.section().strips().size(); strip++) {
                    final Strip laid = way.section().strips().get(strip);
                    if (laid.paved()) {
                        final double aside = way.section().edge(strip) + laid.wide() / 2;
                        final double across = line.across() + aside * Math.cos(heading);
                        final double along = line.along() - aside * Math.sin(heading);
                        final double high = pavement.under(across, along, line.up() + 60, 120).orElseThrow().high();
                        final double over = top(across, along, high).orElseThrow(() -> new AssertionError(way.name()
                                + " bears nobody " + far(way, across, along))) - high;
                        least = Math.min(least, over);
                        most = Math.max(most, over);
                    }
                }
            }
            assertTrue(least > -0.5 && most < 1.5, way.name() + ": from " + least + " to " + most + " cm over it");
        }
    }

    private String far(final Roads.Way way, final double across, final double along) {
        return "at " + across + ", " + along + " of " + way.course().length();
    }

    @Test
    void everyDesignHoldsToTheLawsWithADoorToEachFlat() {
        for (final Umbrella design : made.designs()) {
            assertEquals(List.of(), new Laws(design, 1).problems());
            assertTrue(doors(design) > 40, "its doors: " + doors(design));
        }
    }

    private int doors(final Umbrella whole) {
        return whole instanceof DoorInScene ? 1 : whole.parts(whole.bounds()).stream()
                .mapToInt(name -> doors(whole.part(name).umbrella())).sum();
    }

    @Test
    void aDoorOpenedInOneBlockIsOpenInNoOtherOfItsDesign() {
        final Housing.Block one = town.housing().getFirst();
        final Housing.Block other = town.housing().stream().skip(1).filter(block -> block.design() == one.design())
                .findFirst().orElseThrow();
        final Path door = door(new Path("block " + one.number()), made.designs().get(one.design())).orElseThrow();
        final Scene open = new Working(new Handled().bindings()).worked(scene, door, Action.OPEN);
        assertEquals(List.of(door), open.stated());
        assertTrue(open.states("block " + other.number()).none() && scene.stated().isEmpty());
        assertEquals(scene.frame(new Path("block " + other.number(), door.parts())),
                open.frame(new Path("block " + other.number(), door.parts())));
    }

    /** On a slab's corridor, at a storey up: a door's front is to the corridor, along it and at its end alike. */
    @Test
    void aDoorsFrontIsTowardWhoeverComesToIt() {
        final Path storey = new Path("block 45", "floor 4");
        final double corridor = -43_250;
        final List<String> doors = scene.umbrella(storey).parts(scene.umbrella(storey).bounds()).stream()
                .filter(name -> scene.umbrella(storey.down(name)) instanceof DoorInScene).toList();
        for (final String name : doors) {
            final Spot front = scene.frame(storey.down(name)).turned().turned(new Spot(0, 0, -1));
            final Spot at = scene.frame(storey.down(name)).at();
            final Spot ahead = at.plus(front.times(90));
            assertTrue(Math.abs(ahead.along() - corridor) < 70 && ahead.across() > 2_700 && ahead.across() < 9_000,
                    name + " at " + at + " fronts " + front);
        }
        assertTrue(doors.size() > 4, "doors: " + doors);
    }

    private Optional<Path> door(final Path path, final Umbrella whole) {
        return whole instanceof DoorInScene ? Optional.of(path) : whole.parts(whole.bounds()).stream()
                .map(name -> door(path.down(name), whole.part(name).umbrella())).flatMap(Optional::stream).findFirst();
    }
}
