package melons.innocent.rack.vehicles;

import melons.innocent.frame.driveline.Chassis;
import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.frame.pickup.axles.SprungOn;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.rack.loads.OnPosts;
import melons.innocent.rack.loads.Resting;
import melons.innocent.rack.loads.Stationary;
import melons.innocent.rack.loads.Weighed;
import melons.innocent.rack.spec.Heights;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Each vehicle standing still on the rack in every way there is: it comes to rest, and all its weight is there. */
class StandingStillTest {

    private static final double KERB = 10;

    private OnRack pickup(final SprungOn springs) {
        return new PickupOnRack(new Chassis(new PickupFrame(), PickupEngine.V8, springs).made());
    }

    private void everyWay(final Weighed vehicle) {
        final OnPosts posts = new OnPosts(vehicle);
        for (final Stationary one : Stationary.values()) {
            for (final double by : new double[] {KERB, 2 * KERB}) {
                final Resting free = posts.free(one.heights(2, by));
                assertEquals(vehicle.kilograms(), free.posts(), 0.01, one.title());
                final Resting held = posts.held(one.heights(2, by));
                assertEquals(vehicle.kilograms(), held.posts() + held.stands(), 0.01, one.title());
            }
        }
    }

    @ParameterizedTest
    @EnumSource(SprungOn.class)
    void thePickupOnEachOfItsSprings(final SprungOn springs) {
        everyWay(pickup(springs).weighed());
    }

    @Test
    void theHeavyPickup() {
        final OnRack heavy = new PickupOnRack(new Chassis(new PickupFrame(FrameSize.HEAVY), PickupEngine.TRUCK_V8,
                SprungOn.LEAVES).made());
        everyWay(heavy.weighed());
        final Resting level = new OnPosts(heavy.weighed()).free(new Heights(2));
        assertEquals(2 * 864, level.left().getFirst().load() + level.right().getFirst().load(), 1);
        assertEquals(0, level.up(), 0.05, "it stands as it is drawn");
    }

    @Test
    void theGlm() {
        everyWay(new GlmOnRack().weighed());
    }

    /** 800 kg in its bed: every rear wheel carries more, and it sits down behind. */
    @ParameterizedTest
    @EnumSource(SprungOn.class)
    void thePickupLaden(final SprungOn springs) {
        final Weighed laden = pickup(springs).weighed().with(new Weighed.Cargo(800, -350, 110));
        final Resting rest = new OnPosts(laden).free(new Heights(2));
        assertEquals(laden.kilograms(), rest.posts(), 0.01);
        assertTrue(rest.left().getLast().travel() > 3 && rest.pitch() > 0);
    }

    /** Two opposite wheels 20 cm up: a rear one hangs clear on coils, and a live axle keeps all four pressing. */
    @Test
    void crossedALiveAxleKeepsItsWheelsDown() {
        assertTrue(crossed(SprungOn.COILS).left().getLast().lifted());
        final Resting leaves = crossed(SprungOn.LEAVES);
        assertEquals(85, leaves.left().getLast().load(), 5);
        assertEquals(993, leaves.left().getFirst().load(), 10);
    }

    /** With a wheel off its post the other three's loads follow from its weight alone, whatever its springs. */
    @Test
    void onThreeWheelsItsSpringsDoNotMatter() {
        final Resting coils = crossed(SprungOn.COILS);
        final Resting air = crossed(SprungOn.AIR);
        assertTrue(air.left().getLast().lifted());
        assertEquals(coils.left().getFirst().load(), air.left().getFirst().load(), 1);
        assertEquals(coils.right().getLast().load(), air.right().getLast().load(), 1);
    }

    private Resting crossed(final SprungOn springs) {
        return new OnPosts(pickup(springs).weighed()).free(Stationary.CROSSED.heights(2, 2 * KERB));
    }
}
