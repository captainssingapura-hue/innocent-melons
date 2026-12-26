package melons.innocent.towers.walk;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import melons.innocent.testkit.umbrella.AtWork;

import melons.innocent.figures.walked.Picked;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * A flight and a walk among the matrix of towers, all of it one scene: the same tower being built, in each envelope,
 * and abandoned, any panel of which is crushed by the hands. As the bot or, with
 * {@code -Dtowers.figure=dog} or by the list in its window, as the robot dog. With
 * {@code -Dtowers.many=100} (or 400, or any number) it is that many towers varied by chance, in rows of twenty, in
 * place of the matrix: for finding out what many cost. With {@code -Dfigure=shelled} or {@code framed}, its
 * figure is one of the Life unit's robots, walking by a simple gait whose feet are not planted.
 */
public final class TowersWalk {

    private TowersWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Stand stand = new Stand(Integer.getInteger("towers.many", 0));
        final InScene setting = new InScene(stand.scene());
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting),
                new FourWalk(setting)));
        new Walk("Towers: one skeleton being built, in each envelope, and abandoned; T crushes the panel at hand",
                (card, laid) -> new TowersPlace(card, laid, stand, setting::scene, Optional.of(walking)),
                new AtWork(setting, walking, scene -> { }).told(new Flying((x, z) -> 0, "0,-90,0,30",
                        new KeptOut(setting), walking, new Picked(System.getProperty("figure", "bot")).flier())))
                .run();
    }
}
