package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.avatar.sim.Clock;
import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.bench.subject.Tone;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.IntConsumer;

/**
 * A run for the tests of how a walk steps and reads its run: each step told by a source and counted, and the count
 * written into two of its fields one after the other, with a little time between, so a reading made while it steps
 * can be caught out. Its camera's eye says the first and its figure where it stands the second, each with the share
 * of the way on it was asked for; handed over, both are taken at once.
 */
final class Counted implements Roaming {

    private final Source source;
    private final boolean hands;
    private final List<Step> told = new ArrayList<>();
    private IntConsumer failing = step -> { };
    private volatile long first;
    private volatile long second;
    private long steps;

    /** Told by {@code source}; handing over a value for a picture where {@code hands}. */
    Counted(final Source source, final boolean hands) {
        this.source = source;
        this.hands = hands;
    }

    /** From now on, failing as {@code failing} says at a step, told its number. */
    Counted failing(final IntConsumer failing) {
        this.failing = failing;
        return this;
    }

    @Override
    public void inTheWay(final Obstacles blocks) {
    }

    @Override
    public double stepped(final double seconds) {
        if (seconds != Clock.STEP) {
            throw new IllegalStateException("a tick is one step, not " + seconds + " s");
        }
        told.add(source.step(steps + 1, 1));
        steps++;
        failing.accept((int) steps);
        first = steps;
        final long until = System.nanoTime() + 20_000;
        while (System.nanoTime() < until) {
            Thread.onSpinWait();
        }
        second = steps;
        return 0;
    }

    /** What each step was told, in order. */
    List<Step> told() {
        return told;
    }

    /** How many steps it has taken. */
    long steps() {
        return steps;
    }

    @Override
    public boolean over() {
        return false;
    }

    @Override
    public boolean ends() {
        return false;
    }

    @Override
    public double seconds() {
        return Double.POSITIVE_INFINITY;
    }

    @Override
    public Vec3 head(final double blend) {
        return new Vec3(0, 0, 0);
    }

    @Override
    public double yaw(final double blend) {
        return 0;
    }

    @Override
    public Camera camera(final double blend) {
        return camera(first, blend);
    }

    private Camera camera(final long step, final double blend) {
        return new Camera(new Vec3(step, blend, 0), new Vec3(1, 0, 0), new Vec3(0, 1, 0), new Vec3(0, 0, 1), 48, 1);
    }

    @Override
    public Vec3 foot(final double blend) {
        return new Vec3(0, 0, 0);
    }

    @Override
    public List<Courier.Placed> figures(final double blend) {
        return figures(second, blend);
    }

    private List<Courier.Placed> figures(final long step, final double blend) {
        return List.of(new Courier.Placed(Tone.SHELL, new Mat4(new Vec3(step, blend, 0))));
    }

    @Override
    public Optional<Pictured> pictured(final double blend) {
        if (!hands) {
            return Optional.empty();
        }
        final Camera camera = camera(first, blend);
        final List<Courier.Placed> figures = figures(second, blend);
        return Optional.of(new Taken(camera, figures));
    }

    /** What a picture reads of it, taken at once. */
    private record Taken(Camera camera, List<Courier.Placed> figures) implements Pictured {

        @Override
        public Vec3 foot() {
            return new Vec3(0, 0, 0);
        }

        @Override
        public List<Courier.Placed> seen() {
            return figures;
        }

        @Override
        public Optional<melons.innocent.core.motion.Motion> motion() {
            return Optional.empty();
        }

        @Override
        public void drawn(final com.example.fxsuite.vulkan.device.Pass pass, final Camera camera) {
        }

        @Override
        public void overlaid(final com.example.fxsuite.vulkan.device.Pass pass,
                             final com.example.fxsuite.vulkan.render.Overlay.Over over) {
        }
    }
}
