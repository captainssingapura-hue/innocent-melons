package melons.innocent.demos.roads.ride;

import com.example.fxsuite.avatar.sim.Clock;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Helped;
import melons.innocent.core.offroad.OffRoad;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.offroad.Wheel;
import melons.innocent.core.offroad.Why;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * A vehicle driven on its wheels wherever they take it, by the off-road engine, told from the keys ({@link RoughKeys}).
 *
 * @param hand    it
 * @param it      how it stands
 * @param keys    what the keys have come to
 * @param running its engine as it is heard
 * @param why     what the engine that moves it worked out
 */
record Rolled(InHand hand, Rough it, RoughKeys keys, Running running, Why why) implements Underway {

    /** {@code car} standing as {@code set}. */
    Rolled(final Driveable car, final Rough set) {
        this(new InHand(car), set, new RoughKeys(), new Running(set, car.drive()), Why.Unsaid.UNSAID);
    }

    @Override
    public Rolled stepped(final Step step, final Around around, final Tick tick) {
        final RoughKeys next = keys.stepped(step, Clock.STEP, it, hand.steering(), hand.dares());
        final var gone = new OffRoad(new Explaining(true), new Helped()).simulated(around.gathered(it, tick.seconds()),
                tick, List.of(next.asked(it)));
        return new Rolled(hand, gone.state(), next, running.stepped(gone.state(), tick.seconds()), gone.why());
    }

    @Override
    public Rolled set(final Rough there) {
        return new Rolled(hand, there, keys, running, why);
    }

    @Override
    public RoughShown shown(final Underway before, final double blend) {
        return new RoughShown.Between(before.it(), it, blend).shown();
    }

    @Override
    public boolean flies() {
        return it.rotor().isPresent();
    }

    @Override
    public void read(final Pass pass, final Overlay.Over over, final View view, final Optional<Laps> laps,
                     final double high) {
        new RoughReadout().drawn(pass, over, it, running.drive(), why, view, laps, high);
    }

    @Override
    public List<String> said() {
        final List<Wheel> down = it.wheels().stream().filter(Wheel::stands).toList();
        return List.of(String.format(Locale.ROOT, "%.0f km/h, gear %s, %.0f rpm", it.moves().goes().length() * 3.6, it
                .asked().drive() < 0 ? "R" : running.drive().gear(), running.drive().rpm()),
                String.format(Locale.ROOT, "%d of %d wheels down, %d sliding", down.size(), it.wheels().size(), down
                        .stream().filter(wheel -> wheel.slides() > 1).count()),
                String.format(Locale.ROOT, "Tyres hold %.0f%% of what they do on dry asphalt", 100 * down.stream()
                        .mapToDouble(wheel -> wheel.hold().grip()).average().orElse(0)));
    }

    @Override
    public String logged() {
        final Spot at = it.nought();
        return String.format("at %.1f %.1f %.1f  %5.1f km/h (wheels %5.1f)  leans %3.0f  on %d wheels, tyres"
                + " %3.0f%%  %s", at.across(), at.up(), at.along(), it.speed() * 3.6, it.wheeling()
                * 3.6, Math.toDegrees(Math.acos(Math.clamp(it.over().up(), -1, 1))), it.standing(), 100 * it.wheels()
                .stream().mapToDouble(wheel -> wheel.hold().grip()).average().orElse(0), why);
    }
}
