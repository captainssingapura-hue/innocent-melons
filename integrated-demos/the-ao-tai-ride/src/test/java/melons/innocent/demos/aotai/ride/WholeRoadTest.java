package melons.innocent.demos.aotai.ride;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import melons.innocent.core.driving.Facts;
import melons.innocent.core.driving.Sampled;
import melons.innocent.core.driving.Told;
import melons.innocent.core.driving.balance.Balance;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.driving.balance.Met;
import melons.innocent.core.driving.rider.Rider;
import melons.innocent.core.step.Explained;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;
import org.junit.jupiter.api.Test;

/**
 * The whole Ao-Tai road ridden with nobody at the keys, end to end and back, by the rider over the GLM motorcycle and
 * its own drivetrain: on its pavement at every step, over the bridges, through the tunnels, round the spiral towers.
 */
class WholeRoadTest {

    @Test
    void theWholeRoadIsRiddenThereAndBackOnItsPavementAtEveryStep() {
        final Ridge ridge = new Ridge(0);
        final Stated.Read read = ridge.read();
        final Sampled road = read.sampled();
        final Rider rider = ridge.rider(read);
        final Balance engine = new Balance(new Explaining(false));
        final Works works = new Works();
        Balanced now = new Balanced(ridge.bike(), road, 0, 0, new Geared(), new Facts());
        Tick tick = new Tick(0, Ridge.RATE);
        final Map<String, Double> under = new LinkedHashMap<>();
        double fastest = 0;
        String where = "";
        double slowest = Double.POSITIVE_INFINITY;
        String slow = "";
        double leant = 0;
        int met = 0;
        double gone = 0;
        long worst = 0;
        long riding = 0;
        final List<Long> steps = new ArrayList<>();
        long all = 0;
        while (now.own().along() < road.length() - 1 && tick.count() < 4L * 3600 * Ridge.RATE) {
            final long began = System.nanoTime();
            final Told told = rider.told(now);
            final long asked = System.nanoTime();
            final Explained<?, Balanced, ?> next = engine.simulated(now, tick, List.of(told));
            final long took = System.nanoTime() - asked;
            riding += asked - began;
            steps.add(took);
            all += took;
            worst = tick.count() > Ridge.RATE ? Math.max(worst, took) : worst;
            now = next.state();
            met += (int) next.said().stream().filter(Met.class::isInstance).count();
            assertTrue(now.own().aside() <= now.lie().rightmost(now.bike().reach()) + 1e-9 && now.own().aside()
                    >= now.lie().leftmost(now.bike().reach()) - 1e-9, "off the road");
            if (tick.count() % 12 == 0) {
                final String at = ridge.at(read, now.own().along(), works);
                under.merge(at.substring(at.indexOf('(') + 1, at.indexOf(')')), now.own().along() - gone,
                        Double::sum);
                gone = now.own().along();
            }
            leant = Math.max(leant, Math.abs(now.leanOnTheRoad()));
            if (now.speed() > fastest) {
                fastest = now.speed();
                where = ridge.at(read, now.own().along(), works);
            }
            if (now.own().along() > 200 && now.own().along() < road.length() - 200 && now.speed() < slowest) {
                slowest = now.speed();
                slow = ridge.at(read, now.own().along(), works);
            }
            tick = tick.next();
        }
        final double seconds = tick.elapsed();
        System.out.println(String.format(Locale.ROOT, "%.1f km there and back in %.0f min %.0f s, %.1f km/h on"
                + " average; fastest %.1f km/h, %s; slowest %.1f km/h, %s; leaning %.1f degrees at most; the edge met"
                + " %d times; a step %.2f microseconds on average, %.1f at worst", road.length() / 1000, Math.floor(
                        seconds / 60), seconds % 60, road.length() / seconds * 3.6, fastest * 3.6, where, slowest * 3.6,
                slow, Math.toDegrees(leant), met, all / 1000.0 / tick.count(), worst / 1000.0));
        final List<Long> sorted = steps.stream().sorted().toList();
        System.out.println(String.format(Locale.ROOT, "  a step of the engine: %.2f microseconds at the middle, %.2f in"
                + " 999 of 1,000, %.1f at worst; the rider's telling %.2f on average; the motorcycle leans %.1f degrees"
                + " before it touches down", sorted.get(sorted.size() / 2) / 1000.0, sorted.get(sorted.size() * 999 / 1000)
                / 1000.0, sorted.getLast() / 1000.0, riding / 1000.0 / tick.count(), Math.toDegrees(now.bike().leans())));
        under.forEach((kind, metres) -> System.out.println(String.format(Locale.ROOT, "  %-14s %8.0f m", kind,
                metres)));
        assertTrue(now.own().along() >= road.length() - 1, "ridden to the end");
        assertTrue(under.containsKey("bridge") && under.containsKey("spiral tower"), "over a bridge and round a tower");
        assertTrue(under.keySet().stream().anyMatch(kind -> kind.contains("tunnel")), "through a tunnel");
    }
}
