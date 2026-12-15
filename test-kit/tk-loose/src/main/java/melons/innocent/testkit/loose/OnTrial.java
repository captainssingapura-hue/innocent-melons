package melons.innocent.testkit.loose;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.onfoot.Beside;
import com.example.fxsuite.vulkan.onfoot.Stage;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.rest.State;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Wish;

import java.util.List;

/**
 * The loose bodies' trial as the world a walk's figure goes in: the trial's own world of things, with the core's
 * walker set down in it as the walk's own figure. A tick of it is a tick of the trial, things and walker together.
 * What is in the way is the trial's own things, so the place's stand-ins for the old avatar are not wanted.
 *
 * @param trial the trial
 */
record OnTrial(Trial trial) implements Stage {

    @Override
    public void set(final Spot feet, final double yaw) {
        trial.second().set(feet, yaw);
    }

    @Override
    public void sized(final Biped sizes) {
        trial.second().sized(sizes);
    }

    @Override
    public boolean set() {
        return trial.second().set();
    }

    @Override
    public Standing standing() {
        return trial.second().standing().orElseThrow();
    }

    @Override
    public Standing ticked(final Wish wish) {
        trial.second().wished(wish);
        trial.ticked();
        return standing();
    }

    @Override
    public State state() {
        return trial.world().state();
    }

    @Override
    public void holding(final List<Leaf<?>> kinds) {
        trial.second().holding(kinds);
    }

    @Override
    public void beside(final List<Beside> others) {
        trial.second().beside(others);
    }

    @Override
    public List<Standing> companions() {
        return trial.second().companions();
    }

    @Override
    public void marching(final Leaf<?> gait) {
        trial.second().marching(gait);
    }
}
