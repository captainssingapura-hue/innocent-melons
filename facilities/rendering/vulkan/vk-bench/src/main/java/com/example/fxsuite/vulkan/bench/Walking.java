package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.avatar.hear.Hearing;
import com.example.fxsuite.vulkan.bench.play.Played;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Desk;
import com.example.fxsuite.vulkan.device.Key;
import com.example.fxsuite.vulkan.device.Moved;
import com.example.fxsuite.vulkan.device.Refused;
import com.example.fxsuite.vulkan.device.Spent;
import com.example.fxsuite.vulkan.device.Window;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.gauges.Gauge;
import melons.innocent.core.gauges.Gauges;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * A walk in its windows, picture after picture until it ends, its run stepped beside: on a thread of its own, the
 * simulation's, 120 ticks a second whatever the pictures do ({@link Ticker}), unless {@code -Dbench.threads=one}
 * says on the pictures' own thread, before each picture as many steps as its time earned ({@link OneThread}), as a
 * walk always was, to compare the two by. Pictures are paced as {@link Timed} says.
 *
 * <p>Each picture gets its picture from the screen before it holds the run, so a picture never holds the run while
 * it waits for the screen; then, with the run held still: the keys and the mouse handed to it, how far on it is
 * read, what a picture reads of it taken (a value it hands over, or else the run itself, held until the last of the
 * picture that reads it is written down, and so too where its place is not drawn apart from it, {@link Place#apart}),
 * its place readied, and what it sounds heard. Then the picture is drawn, and the card and the screen waited for
 * while the run steps on.
 *
 * <p>Every so many pictures the walk's window is told how long a frame took, and each task's gauges, a line each:
 * the simulation, a picture (how often, what it read, how long it held the run, writing its commands, the card, the
 * screen, what it waited to keep its rate) and sound, where the run has any.
 */
final class Walking {

    private static final int EVERY = 30;
    /** The longest a frame is taken to last, for the exposure to come round by, in seconds. */
    private static final double LONGEST = 0.25;
    private static final double MILLION = 1e6;
    private static final double BILLION = 1e9;
    /** How many degrees the avatar turns, or the view tilts, for each unit the mouse moves: the engine's own. */
    private static final double SENSITIVITY = 0.15;

    private final Desk desk;
    private final Card card;
    private final Window window;
    private final Picturing picturing;
    private final Console console;
    private final Arranged arranged;
    private final Played played;
    private final long settle;
    private final Driven driven = new Driven();
    private final Gauges gauges = new Gauges();
    private final boolean threaded = !"one".equals(System.getProperty("bench.threads", ""));
    /** A picture's gauges, besides how often one begins and what it waited, which {@link Timed} keeps. */
    private final Gauge reading;
    private final Gauge holding;
    private final Gauge written;
    private final Gauge carded;
    private final Gauge screened;
    private final Timed timed;
    private boolean taken;
    /** When the picture before began, and when the window was last told, by the machine's clock; how many so far. */
    private long last;
    private long told;
    private int frames;

    /** The walk on {@code card} in {@code window}, drawn by {@code picturing}, told in {@code console}. */
    Walking(final Desk desk, final Card card, final Window window, final Picturing picturing, final Console console,
            final Arranged arranged, final Played played, final long settle) {
        this.desk = desk;
        this.card = card;
        this.window = window;
        this.picturing = picturing;
        this.console = console;
        this.arranged = arranged;
        this.played = played;
        this.settle = settle;
        // the tasks in the order they are said: the simulation, a picture, then whatever the run has of its own
        gauges.task(Simulating.TASK);
        gauges.task(Timed.TASK).gauge(Timed.BETWEEN, Timed.EVERY);
        this.reading = gauges.task(Timed.TASK).gauge("read", "read %1$s ms (%2$s at most)");
        this.holding = gauges.task(Timed.TASK).gauge("held the run", "held the run %1$s ms (%2$s at most)");
        this.written = gauges.task(Timed.TASK).gauge("wrote its commands", "wrote its commands %1$s ms");
        this.carded = gauges.task(Timed.TASK).gauge("the card", "the card %1$s ms (%2$s at most)");
        this.screened = gauges.task(Timed.TASK).gauge("the screen", "the screen %1$s ms (%2$s at most)");
        this.timed = new Timed(gauges);
    }

    /** {@code roaming} walked, heard by {@code hearing}, until a window is closed or the run or its time is up. */
    void walked(final Roaming roaming, final Hearing hearing) {
        roaming.gauged(gauges);
        roaming.inTheWay(picturing.staged().place().inTheWay());
        final Asked asked = picturing.asked();
        try (Simulating simulating = threaded ? new Ticker(roaming, gauges) : new OneThread(roaming, gauges)) {
            final Held held = threaded ? new Gauged(simulating.hold(), holding) : simulating.hold();
            final long began = System.nanoTime();
            last = began;
            told = began;
            card.spent();
            simulating.begun();
            while (window.open() && !asked.stopped() && !simulating.over()) {
                simulating.checked();
                desk.heard();
                driven.heard(window);
                played.told(driven.heard(desk.pad()));
                arranged.heard(window, desk);
                asked.pixels().ifPresent(window::pixels);
                if (!threaded) {
                    handed(roaming, asked);
                }
                final long now = timed.paced();
                if (threaded) {
                    window.awaited();
                }
                pictured(simulating, held, roaming, hearing, now);
                spent(card.spent());
                final List<String> said = card.heard();
                if (!said.isEmpty()) {
                    throw new Refused("the validation layer", String.join("\n", said));
                }
                if (settle >= 0 && (now - began) / MILLION >= settle) {
                    break;
                }
            }
            simulating.checked();
        }
    }

    /**
     * One picture begun at {@code now}: the run held still by {@code held} while it is read, the keys handed to it
     * first where its steps go on beside; and drawn.
     */
    private void pictured(final Simulating simulating, final Held held, final Roaming roaming, final Hearing hearing,
                          final long now) {
        final long asking = System.nanoTime();
        try {
            held.held();
            final double blend = simulating.held((now - last) / BILLION);
            if (threaded) {
                handed(roaming, picturing.asked());
            }
            final Optional<Pictured> value = roaming.pictured(blend);
            final Pictured pictured = value.orElseGet(() -> new Asking(roaming, blend));
            final Camera camera = pictured.camera();
            roaming.readied();
            roaming.heard(hearing, blend);
            if (++frames % EVERY == 0) {
                told(now, picturing.staged().place().said());
            }
            reading.fed((System.nanoTime() - asking) / MILLION);
            picturing.frame(window, roaming, pictured, camera, Math.min((now - last) / BILLION, LONGEST), held,
                    value.isPresent() && picturing.staged().place().apart());
        } finally {
            held.let();
        }
        last = now;
    }

    /**
     * What was done at the keys and the mouse since the last picture handed to the run's source, and its own view
     * steadied or not as the window asks: before the steps on one thread; with the run held, on two.
     */
    private void handed(final Roaming roaming, final Asked asked) {
        if (!roaming.pointing() && (driven.taken(Key.ESCAPE) || frames == 0 && !roaming.ends() && settle < 0)) {
            taken = !taken;
            window.taken(taken);
        }
        final Moved mouse = window.mouse();
        // what a click means is told to the next step with the keys pressed, so a kept run plays it again
        final List<String> pressed = new ArrayList<>(driven.pressed());
        window.clicks().forEach(click -> pressed.addAll(roaming.clicked(click, window.width(), window.height())));
        // the mouse's button held, while the mouse is the walk's, is told as a key held: the trigger
        final Set<String> held = driven.held();
        final boolean has = window.holding();
        if (has && window.pressing()) {
            held.add(new Step().trigger());
        }
        played.told(held, pressed, has ? mouse.across() * SENSITIVITY : 0,
                has ? -mouse.down() * SENSITIVITY : 0, mouse.scrolled());
        roaming.steadied(asked.steady());
    }

    /** The walk's window told how long a frame has taken since it was last told, and every gauge's line. */
    private void told(final long now, final String place) {
        console.told(new Told((now - told) / MILLION / EVERY, card.memory().said(), picturing.staged().lamps().said(),
                gauges.read(), place));
        console.sky(picturing.skies().said());
        told = now;
    }

    /** Where the card's thread's time went in a picture, fed to its gauges. */
    private void spent(final Spent spent) {
        written.fed(spent.recorded());
        carded.fed(spent.done());
        screened.fed(spent.screen());
    }
}
