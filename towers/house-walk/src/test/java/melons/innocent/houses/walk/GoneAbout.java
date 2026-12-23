package melons.innocent.houses.walk;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.houses.core.House;
import melons.innocent.testkit.umbrella.AtWork;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** One house by itself, gone about by a script with no window: where the figure came to, and what a step cost. */
record GoneAbout(House house, Map<Attribute, ValueObject> given) {

    static final String CALLED = "the house";
    private static final double TICK = 1.0 / 120;
    /** How many steps are taken before any is timed: the machine is still making the code quick in them. */
    private static final int WARMED = 240;

    /** Where a figure's feet were after every half a second, and how long a step took, in milliseconds. */
    record Went(List<Spot> feet, double mean, double worst, double late, Scene scene) {

        Spot last() {
            return feet.getLast();
        }
    }

    Scene scene() {
        return stand().scene();
    }

    Stand stand() {
        return new Stand(house, new Matrix(new Tower(), List.of(new Matrix.Stood(house.existence(CALLED, given),
                "houses", "a house", 0, 0))));
    }

    /** What {@code script} comes to, begun {@code at}, by the bot or else by the robot dog. */
    Went went(final boolean dog, final String at, final String script, final String said) {
        final InScene setting = new InScene(scene());
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        engines.chosen(dog ? 1 : 0);
        final Roaming going = new AtWork(setting, engines, scene -> { }).told(new Flying((x, z) -> 0, at,
                new KeptOut(setting), engines)).roaming(new Scripted(script), Optional.empty(), new Skies(
                        new Asked(0)));
        final List<Spot> feet = new ArrayList<>();
        final List<Double> took = new ArrayList<>();
        for (int tick = 1; !going.over(); tick++) {
            final long began = System.nanoTime();
            going.stepped(TICK);
            if (tick > WARMED) {
                took.add((System.nanoTime() - began) / 1e6);
            }
            if (tick % 60 == 0) {
                feet.add(setting.scene().frame(new Path("the figure")).at());
            }
        }
        final double[] sorted = took.stream().mapToDouble(Double::doubleValue).sorted().toArray();
        final Went went = new Went(feet, Arrays.stream(sorted).average().orElse(0), sorted[sorted.length - 1],
                sorted[(int) (sorted.length * 0.99)], setting.scene());
        System.out.println(String.format(Locale.ENGLISH, "HOUSE %s, the %s: a step %.3f ms, 99 in 100 under %.3f,"
                + " %.3f at worst, of %d; feet %s", said, dog ? "dog" : "bot", went.mean(), went.late(), went.worst(),
                sorted.length, feet.stream().map(spot -> String.format(Locale.ENGLISH, "(%.0f %.0f %.0f)",
                        spot.across(), spot.up(), spot.along())).toList()));
        return went;
    }
}
