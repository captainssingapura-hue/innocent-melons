package melons.innocent.demos.minimap;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;
import melons.innocent.grounds.villages.Home;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Opened;
import melons.innocent.testkit.umbrella.AtWork;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** The mini map gone about by a script with no window: where the figure came to, and what a step cost. */
record GoneAbout(BaseWalk map) {

    private static final double TICK = 1.0 / 120;
    /** How many steps are taken before any is timed: the machine is still making the code quick in them. */
    private static final int WARMED = 240;

    /** Where a figure's feet were after every half a second, what they were in, and how long a step took. */
    record Went(List<Spot> feet, List<Optional<Path>> in, double mean, double late, double worst) {

        Spot last() {
            return feet.getLast();
        }
    }

    /** Where a walk begins at a spot of a house's own frame, facing so many degrees round in it, as walks are told. */
    String at(final Home home, final double across, final double along, final double round, final double over) {
        final Spot spot = home.stands().outward(new Spot(across, 0, along));
        final double way = Math.toRadians(round);
        final Spot ahead = home.stands().turned().turned(new Spot(Math.sin(way), 0, Math.cos(way)));
        return String.format(Locale.ROOT, "%.2f,%.2f,%.1f,%.2f", spot.across() / 100, spot.along() / 100, Math
                .toDegrees(Math.atan2(ahead.across(), ahead.along())), over / 100);
    }

    /** What {@code script} comes to, begun {@code at}, by the bot or else by the robot dog. */
    Went went(final boolean dog, final String at, final String script, final String said) {
        final Opened opened = map.opened();
        final InScene setting = opened.setting();
        opened.walking().chosen(dog ? 1 : 0);
        final Roaming going = new AtWork(setting, opened.walking(), scene -> { }).told(new Flying(new Underneath(
                setting, -30_000), at, new KeptOut(setting), opened.walking())).roaming(new Scripted(script), Optional
                        .empty(), new Skies(new Asked(0)));
        final List<Spot> feet = new ArrayList<>();
        final List<Optional<Path>> in = new ArrayList<>();
        final List<Double> took = new ArrayList<>();
        for (int tick = 1; !going.over(); tick++) {
            final long began = System.nanoTime();
            going.stepped(TICK);
            if (tick > WARMED) {
                took.add((System.nanoTime() - began) / 1e6);
            }
            if (tick % 60 == 0) {
                feet.add(setting.scene().frame(new Path("the figure")).at());
                in.add(setting.scene().space(feet.getLast().plus(new Spot(0, 100, 0))));
            }
        }
        final double[] sorted = took.stream().mapToDouble(Double::doubleValue).sorted().toArray();
        final Went went = new Went(feet, in, Arrays.stream(sorted).average().orElse(0), sorted[(int) (sorted.length
                * 0.99)], sorted[sorted.length - 1]);
        System.out.println(String.format(Locale.ENGLISH, "MINI MAP %s, the %s: a step %.3f ms, 99 in 100 under %.3f,"
                + " %.3f at worst, of %d; from %s to %s, in %s", said, dog ? "dog" : "bot", went.mean(), went.late(),
                went.worst(), sorted.length, feet.getFirst(), feet.getLast(), in.getLast()));
        return went;
    }
}
