package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Replayed;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.driving.Facts;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.driving.Sampled;
import melons.innocent.core.driving.Told;
import melons.innocent.core.driving.balance.Balance;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.driving.balance.Met;
import melons.innocent.core.driving.four.Grip;
import melons.innocent.core.driving.four.Gripped;
import melons.innocent.core.driving.four.Why;
import melons.innocent.core.driving.rider.Rider;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.step.Explained;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;
import melons.innocent.demos.aotai.ValleyBase;
import melons.innocent.demos.minimap.MiniMap;
import melons.innocent.grounds.real.LandCover;
import melons.innocent.grounds.real.MappedWaters;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The village's road gone along with no window by all three machines, from the shops to its east end, back through the
 * village to its west end and to the shops again: by nobody at the keys, each on its pavement at every step, with
 * nothing solid over the road in its way; and by whoever is at the keys, from the one machine into the other. Passed
 * over where the valley's data is not in the cache.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Tag("slow")
class TheVillageRoadIsDrivenTest {

    private static final double CM = 100;
    private static final double G = 9.81;
    /** How far along the road the shops are, and how long it is once round. */
    private static final double SHOPS = 702;
    /** How high over the road a machine and whoever is on it take room, from and to. */
    private static final double LOW = 30;
    private static final double HIGH = 180;
    private MiniMap.Whole map;
    private double round;

    @BeforeAll
    void theMap() {
        final melons.innocent.grounds.real.Place valley = new ValleyBase().place();
        Assumptions.assumeTrue(new MappedWaters(valley).had() && new LandCover().had(valley.north(), valley.east()),
                "the valley's data is not in the cache");
        System.setProperty("ride.sound", "false");
        map = new MiniMap().whole();
        round = map.road().read().sampled().length() / 3;
    }

    /** Nothing solid is in the room a machine, and whoever is on it, takes over the road, so far round its middle. */
    private void clear(final InScene scene, final Spot at, final double reach) {
        final Bounds room = new Bounds(at.plus(new Spot(-reach, LOW, -reach)), at.plus(new Spot(reach, HIGH, reach)));
        assertEquals(Set.of(), scene.barring(room), "in the way at " + at);
    }

    @Test
    void theMotorcycleIsRiddenRoundItOnItsPavementAndMeetsNothing() {
        final Ridable road = map.road();
        final Stated.Read read = road.read();
        final InScene scene = map.walk().opened().setting();
        final Rider rider = road.rider(read);
        final Balance engine = new Balance(new Explaining(false));
        Balanced now = new Balanced(road.bike(), read.sampled(), SHOPS, 0, new Geared(), new Facts());
        Tick tick = new Tick(0, Ridable.RATE);
        int met = 0;
        long took = 0;
        double fastest = 0;
        while (now.own().along() < SHOPS + round && tick.elapsed() < 3_600) {
            final long began = System.nanoTime();
            final Explained<?, Balanced, ?> next = engine.simulated(now, tick, List.of(rider.told(now)));
            took += System.nanoTime() - began;
            now = next.state();
            met += (int) next.said().stream().filter(Met.class::isInstance).count();
            fastest = Math.max(fastest, now.speed());
            if (tick.count() % 12 == 0) {
                clear(scene, now.going().at(), 60);
            }
            tick = tick.next();
        }
        said("the motorcycle", tick, met, fastest, took);
        assertTrue(now.own().along() >= SHOPS + round, "ridden all round: " + now.own().along());
        assertEquals(0, met, "the edge never met");
    }

    private void said(final String what, final Tick tick, final int met, final double fastest, final long took) {
        System.out.println(String.format(Locale.ROOT, "VILLAGE ROAD %s: %.0f m round in %.0f s, %.1f km/h at most, the"
                + " edge met %d times; a step %.2f microseconds", what, round, tick.elapsed(), fastest * 3.6, met, took
                        / 1000.0 / tick.count()));
    }

    /** What a simple driver tells a car as it is {@code now}: slow for a bend ahead, steer for it and for its line. */
    private Told told(final Gripped now, final Sampled road) {
        final double speed = now.speed();
        final double along = now.own().along();
        double wanted = 40 / 3.6;
        for (double ahead = 0; ahead <= 60; ahead += 2) {
            final double bend = Math.abs(road.at(along + ahead).bend());
            wanted = Math.min(wanted, Math.sqrt(0.25 * G / Math.max(1e-4, bend) + 2 * 3 * ahead));
        }
        final Lie soon = road.at(along + speed * 0.3);
        final double pull = speed * speed * soon.bend() - 1.2 * now.own().aside() - 2 * speed * Math.sin(now.own()
                .off());
        final double most = now.most(pull >= 0);
        final double gather = wanted - speed + G * Math.sin(Math.atan(now.lie().climb()));
        return new Told(Math.clamp(gather / 3, 0, 1), Math.clamp(-gather / 9.5, 0, 1), most > 1e-6 ? Math.clamp(pull
                / most, -1, 1) : 0);
    }

    @Test
    void bothCarsAreDrivenRoundItOnItsPavementAndMeetNothing() {
        final InScene scene = map.walk().opened().setting();
        for (final boolean saloon : new boolean[] {false, true}) {
            final CarRiding riding = new CarRiding(map.road(), map.road().read(), new GlmCar(saloon));
            final Sampled road = riding.read().sampled();
            final Grip engine = new Grip(new Explaining(true));
            Gripped now = riding.first(SHOPS);
            Tick tick = new Tick(0, Ridable.RATE);
            int met = 0;
            long took = 0;
            double fastest = 0;
            while (now.own().along() < SHOPS + round && tick.elapsed() < 3_600) {
                final long began = System.nanoTime();
                final Explained<?, Gripped, Why> next = engine.simulated(now, tick, List.of(told(now, road)));
                took += System.nanoTime() - began;
                now = next.state();
                met += (int) next.said().stream().filter(Met.class::isInstance).count();
                fastest = Math.max(fastest, now.speed());
                if (tick.count() % 12 == 0) {
                    clear(scene, now.going().at(), 130);
                }
                tick = tick.next();
            }
            said(saloon ? "the saloon" : "the large SUV", tick, met, fastest, took);
            assertTrue(now.own().along() >= SHOPS + round, "driven all round: " + now.own().along());
            assertEquals(0, met, "the edge never met");
        }
    }

    private Together run(final Source source, final Optional<Keeping> keeping, final double saloon) {
        return new InTheVillage(map.walk().opened(), map.road(), SHOPS, SHOPS - 12, saloon).going(source, keeping,
                Optional.empty()).all();
    }

    @Test
    void theFigureRidesOutOfTheVillageOnTheMotorcycleAndDrivesTheSaloonBackAndThatRunIsKept() throws IOException {
        final double there = 1_095;
        final double saloon = across(there + 14);
        final Path file = Path.of("target", "kept", "out-and-back.walk");
        Files.createDirectories(file.getParent());
        final Sampled road = map.road().read().sampled();
        final AtTheKeys keys = new AtTheKeys();
        final Vec3 last;
        try (Keeping keeping = new Keeping(file, map.walk().base().title())) {
            final Together run = run(keys, Optional.of(keeping), saloon);
            keys.at(run);
            keys.held(1.5);
            assertEquals("[T] TAKE THE MOTORCYCLE", run.hint());
            keys.pressed("T");
            final Mount bike = run.mounts().getFirst();
            final double wide = keys.driven(bike, road, SHOPS, there, 15);
            assertTrue(wide < 1.6, "in its lane: " + wide);
            keys.pressed("T");
            assertEquals("the figure", run.inHand());
            keys.held(0.5);
            final Mount santana = run.mounts().getLast();
            assertTrue(keys.walked(santana.at(), 170), "to the saloon");
            keys.pressed("T");
            assertEquals("THE SALOON", run.inHand());
            keys.held(0.5);
            final double broad = keys.driven(santana, road, saloon, across(SHOPS - 4), 15);
            assertTrue(broad < 1.6, "in its lane: " + broad);
            keys.held(0.5);
            keys.pressed("T");
            keys.held(1.5);
            assertEquals("the figure", run.inHand());
            last = run.figure().feet();
            System.out.println(String.format(Locale.ROOT, "VILLAGE ROAD out on the motorcycle and back in the"
                    + " saloon by the keys, %.1f s, %.2f and %.2f m from the lane's middle at most; ends at %s; to"
                    + " be played again with -Dride.saloon=%s", keys.steps() / 120.0, wide, broad, last, saloon));
        }
        assertTrue(Math.abs(last.x() + 24_300) < 1_500, "by the shops again: " + last);
        final Replayed again = new Replayed(file);
        final Together run = run(again, Optional.empty(), saloon);
        while (!run.over()) {
            run.stepped(1.0 / Ridable.RATE);
        }
        assertEquals(last, run.figure().feet(), "played again the same");
    }

    /** How far along the road the lane the other way is, over against {@code along}. */
    private double across(final double along) {
        final Sampled road = map.road().read().sampled();
        final Lie here = road.at(along);
        double best = 0;
        double least = Double.POSITIVE_INFINITY;
        for (double other = round / 2; other < round; other += 0.25) {
            final Lie lie = road.at(other);
            final double off = Math.hypot(lie.x() - here.x(), lie.z() - here.z());
            if (off < least) {
                least = off;
                best = other;
            }
        }
        return best;
    }
}
