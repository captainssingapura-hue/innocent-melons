package com.example.fxsuite.vulkan.shade;

import com.example.fxsuite.vulkan.layout.Layout;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Constant;
import com.example.fxsuite.vulkan.term.Direction;
import com.example.fxsuite.vulkan.term.Flakes;
import com.example.fxsuite.vulkan.term.Given;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Beyond;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Sample;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Tint;

/**
 * A surface as the light falls on it, written as terms like the surface itself, so the shader's lighting and Java's
 * are one description: the surface's colour lit by the light on everything and by the sun as far as the surface
 * faces it, the surface's shine where the sun is mirrored toward the eye, whatever light it gives of its own, and
 * as much of the sky above and the ground below as it mirrors; and, of a paint with flakes of metal in it, the
 * flakes' own wide shine, and its colour duller seen edge on. Up is the way the world's second number grows.
 * What it reads of a point is what the vertex shader hands on ({@code passed}); what it reads of the light is the
 * frame's block ({@code frame}), reached in the shader through {@code held}.
 *
 * <p>How much of the sun reaches a point is given to it as one number, {@link #sunlit}: all of it, or none where
 * something stands between the point and the sun, or part at a shadow's edge. The shader looks it up in the sun's
 * own picture of the frame; Java, which has no such picture, takes it to be all of the sun.
 */
public record Lit(Layout passed, Layout frame, String held) {

    private static final String FACES = "faces";
    private static final String FACED = "faced";
    private static final String FROM = "from";
    /** How far aside a surface that bends what is behind it reads, of the picture, where it faces level. */
    private static final double BENT = 0.06;
    /** How deep, centimetres, what is behind must lie for all of that bending. */
    private static final double SHALLOW = 60;
    private static final String SUN_TOWARDS = "sunTowards";
    private static final String SUN = "sun";
    private static final String AMBIENT = "ambient";
    private static final String SKY = "sky";
    private static final String GROUND = "ground";
    private static final String BRIGHT = "bright";
    private static final String SUNLIT = "sunlit";
    private static final String MET = "mirrorMet";
    private static final String SHOWS = "mirrorShows";
    private static final String LAMPED = "lamped";
    private static final String LAMP_SHINE = "lampShine";
    /** A surface turned from the sun by any more than a hair has no highlight at all. */
    private static final double SHARPLY = 1000;
    /**
     * How quickly, in what is mirrored, the ground gives way to the sky about the horizon: at 1, evenly from
     * straight down to straight up; more, and it is all sky or all ground sooner, so faces turned a little apart
     * mirror visibly different light, as polished things do.
     */
    private static final double HORIZON = 3;
    /** How quickly a clear skin comes to mirror everything as it is seen more nearly edge on: the usual fifth power. */
    private static final double EDGE = 5;
    /**
     * How quickly the flakes that catch the sun give way to others as a thing is turned or the eye moves: so many
     * times over, for a mirrored view swung from one side to the other.
     */
    private static final double TWINKLE = 25;
    /** How nearly what a sunk surface lets through falls off as light in water does: the more, the nearer. */
    private static final double SLOWLY = 4;
    /** How much more a haze hides through its middle than on the whole of a round clump: three halves. */
    private static final double MIDDLE = 1.5;

    public Lit {
        // asked now: a layout without what the lighting reads is refused here, by name
        passed.field(FACES);
        passed.field(FROM);
        frame.field(SUN_TOWARDS);
        frame.field(SUN);
        frame.field(AMBIENT);
        frame.field(SKY);
        frame.field(GROUND);
        frame.field(BRIGHT);
    }

    /** {@code surface}'s colour at a point, as the light leaves it. */
    public Colour of(final Surface surface) {
        return lit(surface, false);
    }

    /**
     * {@code surface}'s colour at a point as the light leaves it where brightness is true: its colours taken as the
     * shares of light they stand for, and what it gives of its own as bright as it says.
     */
    public Colour truly(final Surface surface) {
        return lit(surface, true);
    }

    /**
     * How bright the sun's glint on {@code surface} is at a point, where brightness is true: the light that is sent
     * on from its very top and never goes under it, so is not spread with the rest where light spreads under it.
     */
    public Real gleams(final Surface surface) {
        final Direction faces = new Direction(new Given(faces(surface), 3)).unit();
        final Direction toSun = new Direction(new Given(held + "." + SUN_TOWARDS, 3)).unit().negated();
        final Real falls = faces.dot(toSun).most(new Real(0));
        final Direction toEye = new Point(new Given(FROM, 3)).back();
        final Real glint = faces.mirrored(toSun).dot(toEye).most(new Real(0)).raised(surface.tightness())
                .times(falls.times(SHARPLY).least(new Real(1))).times(new Real(new Given(SUNLIT, 1)));
        return said(surface.shine(), surface, true).lit(new Colour(new Given(held + "." + SUN, 3))).scaled(glint)
                .evened();
    }

    /**
     * {@code surface} lit: its colours as they are said, its glow as said; or, {@code truly}, its colours as the
     * shares of light they stand for ({@link #said}) and its glow as bright as it says.
     */
    private Colour lit(final Surface surface, final boolean truly) {
        final Direction faces = new Direction(new Given(faces(surface), 3)).unit();
        final Direction toSun = new Direction(new Given(held + "." + SUN_TOWARDS, 3)).unit().negated();
        final Colour sun = new Colour(new Given(held + "." + SUN, 3));
        final Colour ambient = new Colour(new Given(held + "." + AMBIENT, 3));
        final Real reaches = new Real(new Given(SUNLIT, 1));
        final Real falls = faces.dot(toSun).most(new Real(0));
        final Direction toEye = new Point(new Given(FROM, 3)).back();
        final Real glint = faces.mirrored(toSun).dot(toEye).most(new Real(0)).raised(surface.tightness())
                .times(falls.times(SHARPLY).least(new Real(1))).times(reaches);
        // what a mirror would show at the point: the sky where it sends the eye upward, the ground where downward
        final Direction up = new Direction(new Constant(new double[] {0, 1, 0}));
        final Real upward = faces.mirrored(toEye).dot(up).times(HORIZON / 2).plus(new Real(0.5)).held(0, 1);
        final Colour around = new Colour(new Given(held + "." + GROUND, 3))
                .mixed(new Colour(new Given(held + "." + SKY, 3)), upward)
                // and, where a ray sent the mirror's way met something, that thing as it is lit
                .mixed(new Colour(new Given(SHOWS, 3)), new Real(new Given(MET, 1)));
        final Colour mirrored = said(mirrored(surface, faces, toEye), surface, truly);
        final Colour own = own(surface, truly, faces, toEye);
        // of the light on everything alike, and of the sun's, as much as the surface says reaches the point
        final Colour open = surface.open().map(light -> ambient.scaled(light.sky())).orElse(ambient);
        final Real sunned = surface.open().map(light -> falls.times(reaches).times(light.sun()))
                .orElse(falls.times(reaches));
        final Colour whole = own.lit(open.plus(sun.scaled(sunned)))
                .plus(said(surface.shine(), surface, truly).lit(sun).scaled(glint))
                .plus(glowing(surface, truly)).plus(mirrored.lit(around));
        final Real sunward = falls.times(SHARPLY).least(new Real(1)).times(reaches);
        if (surface.bends()) {
            return whole.plus(shown(surface, faces, toEye));
        }
        return surface.flakes().map(flakes -> whole.plus(said(flakes.colour(), surface, truly).lit(sun)
                .scaled(shining(flakes, faces, toSun, toEye, sunward)))).orElse(whole);
    }

    /**
     * {@code surface}'s own colour at a point that faces {@code faces}, seen from {@code toEye}: what light falling on
     * it is lit by. With flakes of metal in it, duller seen edge on; seen through, only as much as it does not let
     * through.
     */
    private Colour own(final Surface surface, final boolean truly, final Direction faces, final Direction toEye) {
        final Real square = faces.dot(toEye).most(new Real(0));
        final Colour unflaked = surface.flakes().map(flakes -> said(surface.colour(), surface, truly)
                .scaled(flakes.dulled(square))).orElse(said(surface.colour(), surface, truly));
        if (surface.veils().isPresent()) {
            return unflaked.scaled(surface.veils().get().held(0, 1));
        }
        return !surface.seenThrough() ? unflaked
                : unflaked.scaled(surface.haze() ? hazed(surface, square) : new Real(1).less(through(surface)));
    }

    /**
     * What lights near a point give {@code surface} there, where brightness is true, to be added to what
     * {@link #truly} says: its own colour lit by what they give a white surface ({@link #lamped}), and its shine by
     * what they give toward the eye as a mirror would send it ({@link #lampShine}); both worked out first.
     */
    public Colour lamped(final Surface surface) {
        final Direction faces = new Direction(new Given(faces(surface), 3)).unit();
        final Direction toEye = new Point(new Given(FROM, 3)).back();
        return own(surface, true, faces, toEye).lit(new Colour(new Given(LAMPED, 3)))
                .plus(said(surface.shine(), surface, true).lit(new Colour(new Given(LAMP_SHINE, 3))));
    }

    /** What the shader calls what lights near a point give a white surface there: worked out first. */
    public String lamped() {
        return LAMPED;
    }

    /** What the shader calls what lights near a point give it toward the eye, as a mirror would: worked out first. */
    public String lampShine() {
        return LAMP_SHINE;
    }

    /**
     * {@code colour}, said as a screen shows it, as the share of light it stands for: where brightness is as it
     * always was, exactly as said; where it is true, through the inverse of the screen's curve, unless the surface
     * says its colours as light already ({@link Surface#asLight}).
     */
    private Colour said(final Colour colour, final Surface surface, final boolean truly) {
        return !truly || surface.light() ? colour : colour.decoded();
    }

    /**
     * What {@code surface} gives of its own: its glow as it is said where brightness is as it always was; where it
     * is true, its glow's colour as a share of light ({@link #said}) as many times as bright as the surface says a
     * light of one is.
     */
    private Colour glowing(final Surface surface, final boolean truly) {
        if (!truly || !surface.glows()) {
            return surface.glow();
        }
        return (surface.light() ? surface.glow() : surface.glow().decoded()).scaled(new Real(surface.nits()));
    }

    /**
     * How much of what is behind {@code surface} it hides at a point: all of it, unless the surface is seen through.
     * Then it hides what it does not let through, and it lets through less the more it mirrors: so a pane seen
     * square on shows what is behind it, and seen edge on shows the sky in it and little else. This is what the
     * surface's colour is laid over what is already drawn by: its own light in full, and what was there as far as
     * it is not hidden.
     */
    public Real hides(final Surface surface) {
        if (!surface.seenThrough()) {
            return new Real(1);
        }
        if (surface.veils().isPresent()) {
            return surface.veils().get().held(0, 1);
        }
        final Direction faces = new Direction(new Given(faces(surface), 3)).unit();
        final Direction toEye = new Point(new Given(FROM, 3)).back();
        if (surface.haze()) {
            return hazed(surface, faces.dot(toEye).most(new Real(0)));
        }
        final Real hidden = hidden(surface, faces, toEye);
        // a surface that shows what is behind it by reading it hides all of what it is laid over
        return surface.bends() ? hidden.mixed(new Real(1), new Beyond().kept()) : hidden;
    }

    /** How much of what is behind a pane it hides, the pane facing {@code faces} and seen from {@code toEye}. */
    private Real hidden(final Surface surface, final Direction faces, final Direction toEye) {
        return new Real(1).less(new Real(1).less(mirrored(surface, faces, toEye).evened()).times(through(surface)));
    }

    /**
     * What is behind {@code surface} where it is read: aside of the pixel as the surface faces away from straight
     * up, so what is seen through it is bent; and not aside at all where what would be read lies nearer than the
     * surface, or the surface is shallow, so nothing before it is drawn into it.
     */
    private Beyond bent(final Surface surface) {
        return new Beyond().bent(new Direction(new Given(faces(surface), 3)).unit(), BENT, SHALLOW);
    }

    /** What shows through {@code surface} of what is behind it, read from the frame: nothing where none is kept. */
    private Colour shown(final Surface surface, final Direction faces, final Direction toEye) {
        return bent(surface).colour().scaled(new Real(1).less(hidden(surface, faces, toEye))
                .times(new Beyond().kept()));
    }

    /**
     * How much of what is behind {@code surface} it lets through at a point, seen square on: what it is said to, and
     * where it hides a bed by its depth, less the deeper the bed lies there, which the point says by the third number
     * of where on the thing it is. It falls off as light does going through water, by a curve that is near that one
     * and needs no power of a number that is not whole.
     */
    private Real through(final Surface surface) {
        if (!(surface.sinks() > 0)) {
            return new Real(surface.through());
        }
        final Real told = new Seen().at().along().most(new Real(0));
        // as deep as what is truly behind it lies, where the frame keeps that
        final Real deep = surface.bends() ? told.mixed(bent(surface).deep().most(new Real(0)), new Beyond().kept())
                : told;
        return deep.over(SLOWLY * surface.sinks()).plus(new Real(1)).raised(-SLOWLY).times(surface.through());
    }

    /**
     * How much a haze hides where its outside is seen {@code square} on (one, through its middle; nothing, at its
     * rim): as much as the eye's way through it is long, which over a round clump comes on the average to two thirds
     * of the longest; so through its middle half as much again as it hides on the whole, and never more than all.
     */
    private Real hazed(final Surface surface, final Real square) {
        return square.times(MIDDLE * (1 - surface.through())).least(new Real(1));
    }

    /**
     * How much of its surroundings {@code surface} mirrors at a point that faces {@code faces}, seen from
     * {@code toEye}. A clear hard skin mirrors more the more nearly it is seen edge on: little square on, nearly
     * all at a glance.
     */
    private Colour mirrored(final Surface surface, final Direction faces, final Direction toEye) {
        final Real glancing = new Real(1).less(faces.dot(toEye).most(new Real(0))).raised(EDGE);
        return surface.glance().map(atGlance -> surface.mirror().mixed(atGlance, glancing))
                .orElse(surface.mirror());
    }

    /**
     * How much of {@code flakes}' own shine leaves a point that faces {@code faces}: wide about where the sun is
     * mirrored toward the eye, and nothing where the sun does not reach, which {@code sunward} says. Which flakes
     * catch the sun goes by the way a mirror there would send the eye, so they change as the thing or the eye turns.
     */
    private Real shining(final Flakes flakes, final Direction faces, final Direction toSun, final Direction toEye,
                         final Real sunward) {
        final Real wide = faces.mirrored(toSun).dot(toEye).most(new Real(0)).raised(flakes.spread());
        final Direction askew = new Direction(new Constant(new double[] {0.64, 0.48, 0.6}));
        return wide.times(sunward).times(flakes.caught(faces.mirrored(toEye).dot(askew).times(TWINKLE)));
    }

    /**
     * What the shader calls the way {@code surface} faces at the point: what the vertex shader hands on, the way the
     * thing's form faces; or, for a surface that says for itself which way it faces, what it says, one long, which has
     * to have been worked out first, as {@link #sunlit}. Everything the light does at the point goes by it.
     */
    public String faces(final Surface surface) {
        return surface.faces().isPresent() ? FACED : FACES;
    }

    /** What the shader calls how much of the sun reaches the point: a number it has to have worked out first. */
    public String sunlit() {
        return SUNLIT;
    }

    /**
     * What the shader calls whether a mirror at the point shows a thing and not the sky or the ground: one where a
     * ray sent the way a mirror there sends the eye met something, nothing where it met none or none was sent. A
     * number it has to have worked out first, as {@link #sunlit}.
     */
    public String met() {
        return MET;
    }

    /** What the shader calls the thing such a ray met, as it is lit: its colour, read only where one was met. */
    public String shows() {
        return SHOWS;
    }

    /**
     * {@code sample}, and what the lighting reads there: the way the surface faces, where the point is, the light.
     * The thing drawn is white, for a surface that takes its colour from the thing. A surface that says for itself
     * which way it faces is to be asked first, and what it says handed here.
     */
    public Sample given(final Sample sample, final Vec3 faces, final Vec3 from, final Light light) {
        return given(sample, faces, from, light, new Vec3(1, 1, 1));
    }

    /** The same, the thing drawn being of the colour {@code tint}: so much red, green and blue. */
    public Sample given(final Sample sample, final Vec3 faces, final Vec3 from, final Light light, final Vec3 tint) {
        return new Tint().given(sample, tint.x(), tint.y(), tint.z())
                .with(FACES, faces.x(), faces.y(), faces.z())
                .with(FACED, faces.x(), faces.y(), faces.z())
                .with(FROM, from.x(), from.y(), from.z())
                .with(held + "." + SUN_TOWARDS, light.sunTowards().x(), light.sunTowards().y(), light.sunTowards().z())
                .with(held + "." + SUN, light.sun().x(), light.sun().y(), light.sun().z())
                .with(held + "." + AMBIENT, light.ambient().x(), light.ambient().y(), light.ambient().z())
                .with(held + "." + SKY, light.sky().x(), light.sky().y(), light.sky().z())
                .with(held + "." + GROUND, light.ground().x(), light.ground().y(), light.ground().z())
                .with(held + "." + BRIGHT, 0)
                .with(SUNLIT, 1)
                .with(MET, 0)
                .with(SHOWS, 0, 0, 0)
                .with(LAMPED, 0, 0, 0)
                .with(LAMP_SHINE, 0, 0, 0);
    }
}
