package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.vulkan.bench.play.Step;

import java.util.Optional;
import java.util.function.DoubleBinaryOperator;

/**
 * What grounds a flight's figure as it stood at one step, for a picture: whether the figure was afoot, how far it had
 * walked, and how much higher the ground is under each of its feet, as what it then stood among said. A value, read
 * while the steps after it go on; never stepped itself.
 *
 * @param afoot  whether the figure was on its feet
 * @param strode how far it had walked in all, in centimetres
 * @param rising how much higher the ground is so far across and along than under the figure, in centimetres
 */
public record Still(boolean afoot, double strode, DoubleBinaryOperator rising) implements Grounding {

    @Override
    public Optional<Aloft> walked(final Aloft before, final Step told, final double seconds) {
        throw new IllegalStateException("what grounds a figure as it stood, for a picture, is never stepped");
    }

    @Override
    public double rise(final double across, final double along) {
        return rising.applyAsDouble(across, along);
    }

    @Override
    public Optional<Grounding> still() {
        return Optional.of(this);
    }
}
