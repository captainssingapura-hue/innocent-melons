package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.avatar.hear.Hearing;
import com.example.fxsuite.vulkan.bench.film.Encoder;
import com.example.fxsuite.vulkan.bench.film.Shots;
import com.example.fxsuite.vulkan.bench.film.Soundtrack;
import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Played;
import com.example.fxsuite.vulkan.bench.play.Replayed;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Take;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Desk;
import com.example.fxsuite.vulkan.device.Window;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Light;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import javax.imageio.ImageIO;

/**
 * The avatar walking about a place, drawn by the card: the way anything being built is gone round and looked at
 * close to. The avatar is the engine's own: it is moved by the engine's simulation, in the engine's fixed steps,
 * bumping into what the place puts in its way and sliding round it, and it holds the pose the engine's walk gives
 * it. Nothing here writes to the simulation but the keys and the mouse: what is drawn is read from it, between its
 * last two steps, as the engine's own renderer reads it. It is heard as well: the engine's own sound, its footsteps,
 * landings and bumps, made from what the simulation says happened.
 *
 * <p>The keys and the mouse are the engine's game's own, in the card's window: the mouse turns the avatar with no
 * button held, W and S go ahead and back, A and D sideways, at full speed unless Shift is held; Space jumps; F
 * takes off on the jets built into its back, or lands, and flying Space climbs and Ctrl sinks; Q and E
 * swing the view round and C puts it back; the wheel brings it nearer; Esc, or a controller's menu
 * button, stops the run where it is and lets the mouse go, and has both go on again. A
 * JavaFX window beside it says so. For a run with nobody at the keys: {@code -Dbench.script=} a script as the engine
 * writes them drives the avatar and ends the run when it ends, {@code -Dbench.settle=} so many thousandths of a
 * second ends it after that long, and {@code -Dbench.snapshot=} a file saves, as it ends, the picture the card draws
 * for its window. {@code -Dbench.checks=false} has nothing the card is told looked over as it is told, for playing and
 * for measuring how fast a place is drawn; a place being made is walked with it looked over, which finds its mistakes.
 *
 * <p>Every run is kept from its first step, in a file that goes with it, so that a stretch of it can be saved, played
 * again in the place that is open and made a film of from a console ({@link Deck}, {@link Replaying}).
 *
 * <p>A run can be kept and played again, and filmed ({@link Run}, {@link Filming}). {@code -Dbench.record=} a file
 * keeps each step of the run as it is taken, whoever drives it; {@code -Dbench.replay=} a file plays a kept run
 * back, step for step, and stops, saying where, if it goes astray. {@code -Dbench.film=} a file makes the run (a
 * script or a kept run, which end of themselves) into a video, drawn offscreen at the run's own time, with no
 * windows: {@code -Dbench.film.rate=} frames a second (30), {@code -Dbench.film.width=} and {@code
 * -Dbench.film.height=} pixels (1280 by 720), {@code -Dbench.film.shots=} a file of where the film's camera is,
 * shot by shot (as played, unless said), and {@code -Dbench.film.ffmpeg=} the encoder ({@code ffmpeg}, as found).
 * A film has the sound of a run that sounds of its own (Roaming#recording), its samples counted from the run's steps,
 * written beside the film and joined to it at the end; the old engine's recording keeps time by the clock and is not
 * used for films.
 *
 * <p>What stands in the place, and the avatar, cast shadows on the ground and on each other: the sun's own picture
 * of the ground round the avatar is drawn first each frame, and the frame is drawn reading it. A box in the JavaFX
 * window switches them off and on; {@code -Dbench.shadows=false} begins with them off. The picture is
 * {@code -Dbench.shadows.pixels=} pixels each way (4096 unless said) and covers {@code -Dbench.shadows.across=}
 * metres of ground round the avatar (120 unless said): the fewer metres, the finer a shadow's edge, and beyond
 * them there are no shadows.
 *
 * <p>Where the sun stands is set in the JavaFX window too, by two sliders: how high it is, and which way round. It
 * begins as the bench's day has it, or as {@code -Dbench.sun.high=} and {@code -Dbench.sun.round=} say, in degrees.
 * The sun keeps its brightness and its colour wherever it stands; the sky does not change with it.
 *
 * <p>A second box there makes it night, and day again: the sky dark, the moon where the sun stood and casting the
 * same shadows by a dim blue light, and little light on anything else, so that what gives light of its own (the
 * avatar's visor, its beacon, its jets) stands out. {@code -Dbench.night=true} begins by night.
 *
 * <p>Or the sun and the moon stand where they truly do, over a place on the Earth at a date and an hour, the hour
 * running on as fast as its clock is set to run ({@link Skies}); all set in the JavaFX window. {@code
 * -Dbench.sky=true} begins that way; {@code -Dbench.sky.at=} so far north, a comma, and so far east, in degrees;
 * {@code -Dbench.sky.when=} a date and an hour as {@code 2026-06-21T12:00}, by the clocks of {@code
 * -Dbench.sky.zone=}; and {@code -Dbench.sky.speed=} how many times as fast as time the clock runs.
 *
 * <p>Its brightness is true unless {@code -Dbench.bright=false} says not: the light in candelas a square metre as
 * the real sky has it, each frame drawn on a wide picture and brought to the screen as a photograph is, exposed by
 * a meter and as many stops more as {@code -Dbench.bright.stops=} says, with as much glow round what is bright as
 * {@code -Dbench.bright.glow=} says, a share ({@link Developing}); following what is in view unless
 * {@code -Dbench.bright.follows=false} says not. Its box and sliders are in the JavaFX window.
 *
 * <p>Its window is drawn on as many pixels as a screen of 1920 by 1080 has at most, and stretched where it has more:
 * {@code -Dbench.pixels=1440p} on as many as one of 2560 by 1440 has, {@code whole} on every one of its own. The choice
 * is in the JavaFX window. A film is as large as it is asked to be, whichever is said.
 *
 * <p>With brightness true, the lights the place says light what is near them ({@link Lamplighter}): by the nearest,
 * worked out whole, unless {@code -Dbench.lights=} says {@code glow} (what glows only glows, as it always did) or
 * {@code rays} (by rays to spots picked by chance); a film is lit by rays unless it says, each of its frames made
 * {@code -Dbench.film.times=} times over and gathered as light before it is developed. The list is in the JavaFX
 * window.
 *
 * <p>In its windows the run is stepped on a thread of its own, the simulation's, 120 ticks a second by the wall clock,
 * apart from the pictures, so a picture slow to draw never slows the simulation ({@link Walking}, {@link Ticker});
 * {@code -Dbench.threads=one} steps it on the pictures' own thread, as many steps before each picture as its time
 * earned, as it always was. {@code -Dbench.rate=} pictures a second paces the pictures ({@link Timed}). A film is
 * made on one thread at its own time, whichever is said. The walk's window says, task by task, where the time goes:
 * the simulation's ticks, a picture's parts, and sound, where the run has any.
 * window.
 */
public final class Walk {

    private static final int WIDTH = 1100;
    private static final int HEIGHT = 620;
    private static final int LEFT = 60;
    private static final int TOP = 120;
    private static final int BESIDE = 380;
    private static final double METRE = 100;

    private final String title;
    private final BiFunction<Card, Laid, Place> placing;
    /** What moves the figures: the engine's own avatar, unless the walk is told otherwise. */
    private final Roamer roamer;
    /** Whether it is opened beside a bench whose JavaFX is already running. */
    private boolean beside;
    /** What the walk is of, as its takes say it. */
    private String about;
    /** What its run is stopped by, recorded and played again. */
    private final Deck deck = new Deck();
    /** What opens the console it is told in: a window of its own, unless it is told elsewhere. */
    private Console.Opening opening = this::window;
    /** The layouts of every look: asking rays, once the card is open, where the card answers them. */
    private Laid laid = new Laid();
    /** How the run's two windows are arranged over the screens: as they always were, until a run opens them. */
    private Arranged arranged = new Arranged(false, LEFT, TOP, BESIDE);
    /** The bench's day, for where its sun stands: where the sliders begin unless the run is told otherwise. */
    private final Light noon = new Daylight().light();
    /** What the JavaFX window asks: shadows or none, and where the sun stands; to begin with, as the run is told. */
    private final Asked asked = new Asked(1, Boolean.parseBoolean(System.getProperty("bench.shadows", "true")),
            new Asked.Sun(said("bench.sun.high", noon.sunHigh()), said("bench.sun.round", noon.sunRound())));
    /** Each frame's light and sky: by the sliders, or by the almanac and the clock. */
    private final Skies skies = new Skies(asked);
    /** How wide the ground the sun's picture covers round the avatar is, and as far through, in centimetres. */
    private final double shaded = said("bench.shadows.across", 120) * METRE;
    /** Someone playing, told what was done each frame; the run's source unless a script or a kept run is given. */
    private final Played played = new Played();
    /** A kept run told again, where the walk is one. */
    private Optional<Turning> turning = Optional.empty();
    /** How long a run with nobody watching lasts, in thousandths of a second; less than nothing, for no such run. */
    private final long settle = Long.getLong("bench.settle", -1);

    /**
     * A walk called {@code title}, about the place {@code placing} makes on the card it is given, with the layouts
     * it is given. The avatar starts at the world's middle, facing along the world.
     */
    public Walk(final String title, final BiFunction<Card, Laid, Place> placing) {
        this(title, placing, new Afoot());
    }

    /** The same, its figures moved as {@code roamer} moves them. */
    public Walk(final String title, final BiFunction<Card, Laid, Place> placing, final Roamer roamer) {
        this.title = title;
        this.about = title;
        this.placing = placing;
        this.roamer = roamer;
    }

    /**
     * The same walk, opened beside a bench whose JavaFX is already running: its window is shown on that, and when
     * the walk ends only its own windows go.
     */
    public Walk beside() {
        beside = true;
        return this;
    }

    /** The same walk, told in what {@code opening} opens and not in a window of its own. */
    public Walk told(final Console.Opening opening) {
        this.opening = opening;
        return this;
    }

    /** The same walk, its takes said to be of {@code scene}: they are played again only in one of the same. */
    public Walk about(final String scene) {
        this.about = scene;
        return this;
    }

    /** Its own window. */
    private Console window(final Console.Subject subject) {
        return new Shown(new Guide(subject), beside, subject
                .arranged());
    }

    /** Asked to end, as closing a window of its asks. From any thread. */
    public void stop() {
        asked.stop();
    }

    /** The walk, until a window is closed, the run or the time is up, or the validation layer speaks. */
    public void run() throws IOException {
        final String film = System.getProperty("bench.film", "");
        new AskedInWords(asked).told(film.isEmpty() ? "" : "rays");
        asked.pixels(System.getProperty("bench.pixels", "1080p"));
        asked.logged(!System.getProperty("bench.log", "").isBlank());
        final String kept = System.getProperty("bench.record", "");
        final Path file = kept.isEmpty() ? Files.createTempFile("run", ".walk") : Path.of(kept);
        try (Keeping keeping = new Keeping(file, title)) {
            deck.begun(keeping, about);
            final Noting noting = new Noting(source(), keeping);
            final Roaming roaming = roamer.roaming(noting, Optional.of(keeping), skies);
            if (film.isEmpty()) {
                walked(roaming, noting);
            } else {
                filmed(roaming, noting, Path.of(film));
            }
            roaming.ended();
        } finally {
            if (kept.isEmpty()) {
                Files.deleteIfExists(file);
            }
        }
    }

    /** The dials of {@code place}, once it is there, told to whatever keeps them or turns them. */
    private void dials(final Place place, final Noting noting) {
        turning.ifPresent(told -> told.dials(place.dials()));
        noting.dials(place.dials());
    }

    /** Where the run's steps come from: a kept run, a script, or the keys and the mouse. */
    private Source source() {
        final String replay = System.getProperty("bench.replay", "");
        final String script = System.getProperty("bench.script", "");
        turning = replay.isEmpty() ? Optional.empty() : Optional.of(new Turning(new Replayed(Path.of(replay))));
        return turning.<Source>map(told -> told).orElseGet(() -> script.isEmpty() ? played : new Scripted(script));
    }

    /** The walk in its windows, the card's and JavaFX's, until it ends. */
    private void walked(final Roaming roaming, final Noting noting) throws IOException {
        try (Desk desk = new Desk();
             Card card = new Card(desk, !"false".equals(System.getProperty("bench.checks", "true")));
             Window window = card.window(title + ", drawn on " + card.name(), WIDTH, HEIGHT);
             Place place = placing.apply(card, laid = new Laid().asking(card.rays()));
             Cast cast = new Cast(card, laid);
             Shaded shadows = new Shaded(card, laid, Integer.getInteger("bench.shadows.pixels", 4096));
             Overlay overlay = new Overlay(card, laid);
             Heavenly heavens = new Heavenly(card, laid);
             Developing developing = new Developing(card);
             Lamplighter lamps = new Lamplighter(card, false);
             Carded carded = new Carded(roaming, card, laid);
             Hearing hearing = Hearing.open(roaming.ends() || settle >= 0)) {
            asked.offered(shadows.offered());
            dials(place, noting);
            // a run nobody attends keeps the windows where they have always been, and as big
            arranged = new Arranged(!roaming.ends() && settle < 0, LEFT, TOP, BESIDE);
            try (Console console = opening.opened(new Console.Subject(asked, card.name(), roamer.keys(), place.dials(),
                    roamer.panel(), arranged, deck))) {
                arranged.shown(window, desk);
                final Opened open = new Opened(desk, card, window, laid, new Staged(place, cast, shadows, overlay,
                        heavens, developing, lamps), asked, shaded, console, arranged, deck);
                final Picturing picturing = open.picturing(skies, new Captions(deck));
                new Walking(open, picturing, played, settle).replaying(new Replaying(open, roamer, hearing)).walked(
                        roaming, hearing);
                final String snapshot = System.getProperty("bench.snapshot", "");
                if (!snapshot.isEmpty()) {
                    try (Canvas canvas = card.canvas(window.width(), window.height())) {
                        picturing.frame(canvas, roaming, new Asking(roaming, 1), roaming.camera(1), 0, new Unheld(),
                                false);
                        ImageIO.write(new Picture(canvas.width(), canvas.pixels()).image(), "png",
                                new File(snapshot));
                    }
                }
            }
        }
    }

    /** In place of being walked: {@code take} shown in its window, a film cut of it as {@code cutting} asks. */
    public void cut(final Take take, final Cutting cutting) {
        new AskedInWords(asked).told("");
        asked.pixels(System.getProperty("bench.pixels", "1080p"));
        try (Desk desk = new Desk();
             Card card = new Card(desk, !"false".equals(System.getProperty("bench.checks", "true")));
             Window window = card.window(title + ": a film cut", WIDTH, HEIGHT);
             Hearing hearing = Hearing.open(settle >= 0)) {
            staged(card, false, staged -> {
                arranged = new Arranged(settle < 0, LEFT, TOP, BESIDE);
                try (Console console = opening.opened(new Console.Subject(asked, card.name(), List.of(), staged.place()
                        .dials(), new Panel(), arranged, deck))) {
                    arranged.shown(window, desk);
                    new Showing(new Opened(desk, card, window, laid, staged, asked, shaded, console, arranged, deck),
                            roamer, hearing, take, cutting, settle).shown();
                }
            });
        }
    }

    /** The run made into a film in {@code film}, with no windows, drawn at the run's own time. */
    private void filmed(final Roaming roaming, final Noting noting, final Path film) throws IOException {
        if (!roaming.ends()) {
            throw new IllegalArgumentException("a film is made of a run that ends of itself: give -Dbench.script= or"
                    + " -Dbench.replay=");
        }
        final String shots = System.getProperty("bench.film.shots", "");
        final Filming filming = new Filming(said("bench.film.rate", 30), Integer.getInteger("bench.film.width", 1280),
                Integer.getInteger("bench.film.height", 720),
                shots.isEmpty() ? new Shots() : new Shots(Files.readString(Path.of(shots))));
        // the run's own sound, if it has any, written beside the film and joined to it once both are made
        final String ffmpeg = System.getProperty("bench.film.ffmpeg", "ffmpeg");
        final Soundtrack track = new Soundtrack(film, ffmpeg, roaming::recording);
        unwatched((card, staged) -> {
            final Place place = staged.place();
            dials(place, noting);
            final Picturing picturing = picturing(staged, skies);
            final Settling settling = new Settling(place);
            try (Carded carded = new Carded(roaming, card, laid);
                 Encoder encoder = filming.encoder(film, ffmpeg)) {
                carded.roaming().inTheWay(place.inTheWay());
                // a film is made on one thread, at its own time: nothing steps the run while a frame reads it
                filming.filmed(card, roaming, encoder, (target, camera, blend, time) -> {
                    settling.settled(camera);
                    picturing.frame(target, roaming, new Asking(roaming, blend), camera, 1 / filming.rate(),
                            new Unheld(), false);
                });
                System.out.printf("filmed %d frames, %.1f s of the run, to %s%n", encoder.frames(),
                        encoder.frames() / filming.rate(), film.toAbsolutePath());
            }
        });
        track.joined(roaming::ended);
    }

    /** In place of being walked: {@code films} made of {@code take}, no window opened, {@code making} told how. */
    public void films(final Take take, final List<Filmed> films, final Making making) {
        new AskedInWords(asked).told("");
        unwatched((card, staged) -> new Filmmaking(card, laid, under -> picturing(staged, under), roamer).made(take,
                films, asked, making));
    }

    private Picturing picturing(final Staged staged, final Skies under) {
        return new Picturing(staged, under, asked, laid, shaded, new Captions(deck::bare, () -> ""));
    }

    /** All there is to draw with and the place on the card, with no window, for as long as {@code drawing} draws. */
    private void unwatched(final BiConsumer<Card, Staged> drawing) {
        try (Card card = new Card()) {
            staged(card, true, staged -> drawing.accept(card, staged));
        }
    }

    /** The same on a {@code card} that is open, for a {@code film} or for a window. */
    private void staged(final Card card, final boolean film, final Consumer<Staged> drawing) {
        try (Place place = placing.apply(card, laid = new Laid().asking(card.rays()));
             Cast cast = new Cast(card, laid);
             Shaded shadows = new Shaded(card, laid, Integer.getInteger("bench.shadows.pixels", 4096));
             Overlay overlay = new Overlay(card, laid);
             Heavenly heavens = new Heavenly(card, laid);
             Developing developing = new Developing(card);
             Lamplighter lamps = new Lamplighter(card, film)) {
            asked.offered(shadows.offered());
            drawing.accept(new Staged(place, cast, shadows, overlay, heavens, developing, lamps));
        }
    }

    /** The number the run was told as {@code name}, or {@code otherwise} where it was told none. */
    private double said(final String name, final double otherwise) {
        return Double.parseDouble(System.getProperty(name, String.valueOf(otherwise)));
    }
}
