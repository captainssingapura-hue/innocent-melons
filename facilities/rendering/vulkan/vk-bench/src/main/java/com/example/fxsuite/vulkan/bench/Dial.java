package com.example.fxsuite.vulkan.bench;

import java.util.List;
import java.util.OptionalDouble;
import java.util.concurrent.atomic.AtomicLong;

/**
 * A figure of a place's that whoever walks it may set while walking: its name, the least and the most it may be,
 * and what it is now. A place says its dials and reads each as it readies a frame; the walk's window shows a slider
 * for each and sets it as the slider is moved, from another thread, so a figure can be tried by eye without
 * starting again. It is not part of a kept run: a run played again takes the dials as they then stand.
 *
 * <p>A dial may have named steps in place of a run of figures: it is then at one of them, its value the number of
 * the step it is at, the first being nothing, and the window shows a list to choose from and no slider. Or its
 * steps may be things to ask for, each done when it is chosen: a list that takes a thing away, or throws one.
 */
public final class Dial {

    private final String name;
    private final double least;
    private final double most;
    private final AtomicLong now;
    private final List<String> steps;
    /** How many times a step has been chosen, and whether choosing one asks for something to be done. */
    private final AtomicLong asks = new AtomicLong();
    private final boolean asking;
    /** Whether it says only how finely things are drawn. */
    private volatile boolean fineness;
    /** What a run was made with that was kept before there was this dial; no number, where nobody said. */
    private volatile double before = Double.NaN;

    /** A dial called {@code name}, from {@code least} to {@code most}, at {@code first} to begin with. */
    public Dial(final String name, final double least, final double most, final double first) {
        if (!(most > least)) {
            throw new IllegalArgumentException(name + " goes from some figure up to a greater: " + least + ", " + most);
        }
        this.name = name;
        this.least = least;
        this.most = most;
        this.steps = List.of();
        this.now = new AtomicLong(Double.doubleToLongBits(Math.clamp(first, least, most)));
        this.asking = false;
    }

    /** A dial called {@code name} that is at one of {@code steps}, each named, at the one numbered {@code first}. */
    public Dial(final String name, final List<String> steps, final int first) {
        if (steps.size() < 2) {
            throw new IllegalArgumentException(name + " is at one of two steps or more: " + steps);
        }
        this.name = name;
        this.least = 0;
        this.most = steps.size() - 1;
        this.steps = List.copyOf(steps);
        this.now = new AtomicLong(Double.doubleToLongBits(Math.clamp(first, 0, steps.size() - 1)));
        this.asking = false;
    }

    /**
     * A dial called {@code name} that asks: each of {@code steps} is something to be done, done each time it is
     * chosen, the same one twice running too. The window shows a list that goes back to saying nothing once one is
     * chosen; the place counts the askings ({@link #asks}) and does the one last chosen ({@link #step}).
     */
    public Dial(final String name, final List<String> steps) {
        if (steps.isEmpty()) {
            throw new IllegalArgumentException(name + " asks one thing at least");
        }
        this.name = name;
        this.least = 0;
        this.most = Math.max(1, steps.size() - 1);
        this.steps = List.copyOf(steps);
        this.now = new AtomicLong(Double.doubleToLongBits(0));
        this.asking = true;
    }

    /** The same dial, of how finely or how far off things are drawn and nothing else: no run goes otherwise by it. */
    public Dial ofFineness() {
        fineness = true;
        return this;
    }

    /** The same dial, told what a run kept before there was such a dial was made with. */
    public Dial since(final double was) {
        before = was;
        return this;
    }

    /** What a run that says nothing of it was made with, where that is known. */
    public OptionalDouble before() {
        return Double.isNaN(before) ? OptionalDouble.empty() : OptionalDouble.of(before);
    }

    /** Whether it is only of how finely things are drawn: a film may be drawn finer than the run it is of was. */
    public boolean fineness() {
        return fineness;
    }

    /** Whether each choosing of one of its steps is an asking, to be done then, and not a figure it stays at. */
    public boolean asking() {
        return asking;
    }

    /** The step numbered {@code step} chosen: it is at that step, and once more asked. From any thread. */
    public void chosen(final int step) {
        set(step);
        asks.incrementAndGet();
    }

    /** How many times one of its steps has been chosen. From any thread. */
    public long asks() {
        return asks.get();
    }

    /** Its steps by name, where it has named steps; none, where it runs from its least to its most. */
    public List<String> steps() {
        return steps;
    }

    /** The number of the step it is at, where it has named steps: its value, to the nearest whole. */
    public int step() {
        return (int) Math.round(value());
    }

    /** What it is called. */
    public String name() {
        return name;
    }

    /** The least it may be. */
    public double least() {
        return least;
    }

    /** The most it may be. */
    public double most() {
        return most;
    }

    /** What it is now. From any thread. */
    public double value() {
        return Double.longBitsToDouble(now.get());
    }

    /** Set to {@code value}, or to its least or its most where that is beyond them. From any thread. */
    public void set(final double value) {
        now.set(Double.doubleToLongBits(Math.clamp(value, least, most)));
    }
}
