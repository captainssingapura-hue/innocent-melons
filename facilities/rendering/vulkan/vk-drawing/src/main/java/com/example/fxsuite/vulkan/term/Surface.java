package com.example.fxsuite.vulkan.term;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * How a surface is coloured before any light falls on it: a colour underneath, and terms laid over it in order, each
 * showing as much as its share says; how it shines, the colour of its highlight and how tight the highlight is; and
 * what light it gives of its own and how much it mirrors its surroundings, each of which is nothing for most
 * things; for what has a clear hard skin, how much more it mirrors when it is seen at a glancing angle; for
 * a paint with metal in it, the flakes that lie in it; and, for what is seen through, how much of what is behind
 * it shows, and whether it is a haze, which hides less toward its rim; and, for what wears a picture of a finer
 * surface than its own form has, which way that surface faces, for the light to go by, and how much of that light
 * reaches each point of it; and, for the outside of a mass of fine things, how much of what is behind it that hides;
 * and, for a card with something pictured on it, where it is there at all.
 * One description for every distance: seen close, every term in full; further off, each term fading to its average
 * as a pixel comes to cover more than its features ({@link Turns#pulse}); and for what is far enough, a coarser
 * surface made from this one, with what can no longer be seen worked out once and left out of the shader
 * ({@link #coarser}).
 */
public record Surface(Colour base, List<Term> terms, Colour shine, double tightness, Colour glow, Colour mirror,
                      Optional<Colour> glance, Optional<Flakes> flakes, double through,
                      boolean haze, double nits, boolean light, double sinks, Optional<Direction> faces,
                      Optional<Reached> open, Optional<Real> veils, Optional<Real> only, double scatters,
                      boolean bends) {

    /** A term is taken to have faded altogether once a pixel covers this many of its smallest feature. */
    private static final double FADED = 8;
    /**
     * How bright the light a surface gives of its own is, in candelas a square metre, where it is not said: as a
     * lamp's shade or a lit sign is, more or less.
     */
    private static final double GLOWS = 1000;

    public Surface {
        terms = List.copyOf(terms);
        if (!(nits > 0)) {
            throw new IllegalArgumentException("a surface's own light is some candelas a square metre, not " + nits);
        }
        if (!(through >= 0 && through <= 1)) {
            throw new IllegalArgumentException("a surface lets through none, some or all of what is behind it: "
                    + through);
        }
    }

    /**
     * The same surface, showing what is behind it as the frame has it, and not only by being laid over it: as deep
     * as what is truly behind it lies, where it sinks ({@link #sunk}), whatever its mesh says of its depth; and bent a
     * little, as the surface faces. Only where a frame keeps what was drawn before ({@link Beyond#kept}); elsewhere
     * as it was. For a surface that is seen through, drawn with a look laid out to read what is behind it.
     */
    public Surface bending() {
        return new Surface(base, terms, shine, tightness, glow, mirror, glance, flakes, through, haze, nits, light,
                sinks, faces, open, veils, only, scatters, true);
    }

    /** The same surface, showing what is behind it only by being laid over it, as a surface does unless told. */
    public Surface straight() {
        return new Surface(base, terms, shine, tightness, glow, mirror, glance, flakes, through, haze, nits, light,
                sinks, faces, open, veils, only, scatters, false);
    }

    /**
     * The same surface, with light spreading under it as it does under skin, where {@code share} is more than
     * nothing: the light on it goes a little way in and comes out round where it fell, so shade on it has soft edges,
     * all but the glint off its very top. The surface only says so beside its colour, on a wide picture; whoever
     * makes the picture spreads the light. A surface never told this spreads none.
     */
    public Surface scattering(final double share) {
        if (!(share >= 0 && share <= 1)) {
            throw new IllegalArgumentException("a surface spreads none, some or all of its light under it: " + share);
        }
        return new Surface(base, terms, shine, tightness, glow, mirror, glance, flakes, through, haze, nits, light,
                sinks, faces, open, veils, only, share, bends);
    }

    /**
     * The same surface, seen through, as a pane of glass is: of what is behind it, {@code share} shows where the
     * surface is seen square on, and less the more nearly it is seen edge on, as it comes to mirror more. Its own
     * colour shows only as much as is not let through; its shine and what it mirrors show in full. A surface
     * never told this hides whatever is behind it.
     */
    public Surface clear(final double share) {
        return new Surface(base, terms, shine, tightness, glow, mirror, glance, flakes, share, haze, nits, light,
                sinks, faces, open, veils, only, scatters, bends);
    }

    /**
     * The same surface, as what lies over a bed and is seen through less the deeper the bed is under it, as water is:
     * a point of it says how deep the bed lies under it by the third number of where on the thing it is, and of what
     * it lets through seen square on ({@link #clear}) there is about a third left where that is {@code deep}, and
     * next to nothing at three times that. A surface never told this lets through alike whatever is under it.
     */
    public Surface sunk(final double deep) {
        if (!seenThrough() || !(deep > 0)) {
            throw new IllegalStateException("only what is seen through hides a bed by its depth, some way down: "
                    + deep);
        }
        return new Surface(base, terms, shine, tightness, glow, mirror, glance, flakes, through, haze, nits, light,
                deep, faces, open, veils, only, scatters, bends);
    }

    /**
     * The same surface, facing at each point the way {@code said} says there and not the way the thing's form does:
     * a flat sheet that says it faces as a field of furrows would is lit, mirrors and is shaded as the furrows would
     * be. Said in the world's own directions, and of any length: turning the thing drawn does not turn it. A picture
     * of a way each point faces is read so ({@link Pictured#facing}). Its outline stays its form's, and nothing on it
     * hides anything else. A surface never told this faces as its form does.
     */
    public Surface facing(final Direction said) {
        return new Surface(base, terms, shine, tightness, glow, mirror, glance, flakes, through, haze, nits, light,
                sinks, Optional.of(said), open, veils, only, scatters, bends);
    }

    /**
     * The same surface, each point of it seeing {@code sky} of the open sky among what stands round it on the surface
     * it stands for, one for all of it: a flat sheet that wears a picture of furrows is so as dark in them as they
     * would be. As much of the light that falls on everything alike reaches the point, and no more; the sun's own
     * light, the lights' near it and what it mirrors are as they were. A surface never told this has all of that light
     * everywhere, whatever its form.
     */
    public Surface shaded(final Real sky) {
        return shaded(sky, new Real(1));
    }

    /**
     * The same, and of the sun's light, as it falls the way the point faces, {@code sun}: less than one where the point
     * stands for a surface that faces many ways within it, by how much shorter than one the mean of them is
     * ({@link Direction#length}), since what is turned aside has so much less of the sun.
     */
    public Surface shaded(final Real sky, final Real sun) {
        return new Surface(base, terms, shine, tightness, glow, mirror, glance, flakes, through, haze, nits, light,
                sinks, faces, Optional.of(new Reached(sky, sun)), veils, only, scatters, bends);
    }

    /**
     * The same surface, as the outside of a haze of fine things, a cloud of twigs, say, which is seen through: it
     * hides most where it is looked through its middle, which is where the eye's way through it is longest, and
     * nothing at its rim, where the way through comes to nothing; so a clump of it has no edge. Over the whole of
     * a round clump it hides what it does not let through ({@link #clear}) on the average; through its middle,
     * half as much again, and never more than all.
     */
    public Surface hazy() {
        if (!seenThrough()) {
            throw new IllegalStateException("only what is seen through is a haze: told clear first");
        }
        return new Surface(base, terms, shine, tightness, glow, mirror, glance, flakes, through, true, nits, light,
                sinks, faces, open, veils, only, scatters, bends);
    }

    /**
     * The same surface with {@code mark} laid over it besides, over all its own terms: a line painted on it, a
     * stain. The mark fades to its average far off as every term does.
     */
    public Surface marked(final Term mark) {
        final List<Term> all = new ArrayList<>(terms);
        all.add(mark);
        return new Surface(base, all, shine, tightness, glow, mirror, glance, flakes, through, haze, nits, light,
                sinks, faces, open, veils, only, scatters, bends);
    }

    /** Whether anything behind it shows through it. */
    public boolean seenThrough() {
        return through > 0 || veils.isPresent();
    }

    /** A surface that gives no light of its own. */
    public Surface(final Colour base, final List<Term> terms, final Colour shine, final double tightness) {
        this(base, terms, shine, tightness, new Colour(0, 0, 0), new Colour(0, 0, 0), Optional.empty(),
                Optional.empty(), 0, false, GLOWS, false, 0, Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), 0, false);
    }

    /**
     * The same surface, as the outside of a mass of fine things that is seen through: what of all that is behind it the
     * mass hides where it is looked into at the point is {@code share}, of one, worked out there by whatever rule its
     * author has, by where the point is and by the way it is looked at ({@link Eyeward}). Its own colour shows as much
     * as it hides. Only the outside nearest the eye is to be drawn of such a mass, once: it says all that is within.
     */
    public Surface veiling(final Real share) {
        return new Surface(base, terms, shine, tightness, glow, mirror, glance, flakes, through, haze, nits, light,
                sinks, faces, open, Optional.of(share), only, scatters, bends);
    }

    /**
     * The same surface, which is only where {@code there} is half or more, of one, and elsewhere is not there at all:
     * nothing of it is drawn there, and what is behind shows as if it were a hole. So a flat card wears the outline of
     * what is pictured on it, and hides what is behind as a solid thing does. A surface never told this is all there.
     */
    public Surface onlyWhere(final Real there) {
        return new Surface(base, terms, shine, tightness, glow, mirror, glance, flakes, through, haze, nits, light,
                sinks, faces, open, veils, Optional.of(there), scatters, bends);
    }

    /**
     * A surface as it was said before it said how bright its own light is: one whose light, if it gives any, is
     * as bright as a lit thing usually is ({@link #glowing}).
     */
    public Surface(final Colour base, final List<Term> terms, final Colour shine, final double tightness,
                   final Colour glow, final Colour mirror, final Optional<Colour> glance, final Optional<Flakes> flakes,
                   final double through, final boolean haze) {
        this(base, terms, shine, tightness, glow, mirror, glance, flakes, through, haze, GLOWS, false, 0,
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), 0, false);
    }

    /**
     * The same surface with flakes of metal lying in it, as a metallic paint has: their wide, soft shine besides
     * its own, glittering seen close, and its colour duller seen edge on.
     */
    public Surface flaked(final Flakes lying) {
        return new Surface(base, terms, shine, tightness, glow, mirror, glance, Optional.of(lying), through, haze,
                nits, light, sinks, faces, open, veils, only, scatters, bends);
    }

    /**
     * The same surface, mirroring its surroundings besides, as polished metal does: of the light that comes to it
     * from the sky and the ground it sends on {@code share}, as much of the red, the green and the blue as that
     * says, so gold sends on gold.
     */
    public Surface mirroring(final Colour share) {
        return new Surface(base, terms, shine, tightness, glow, share, glance, flakes, through, haze, nits, light,
                sinks, faces, open, veils, only, scatters, bends);
    }

    /**
     * The same surface, mirroring more of its surroundings the more nearly it is seen edge on, as anything with a
     * clear, hard skin does, a lacquered sheet or a pane of glass: seen square on it sends on what its mirroring
     * says, and seen at a glancing angle {@code atGlance}, going from the one to the other quickly near the edge.
     * A surface never told this mirrors the same from every side.
     */
    public Surface glancing(final Colour atGlance) {
        return new Surface(base, terms, shine, tightness, glow, mirror, Optional.of(atGlance), flakes, through,
                haze, nits, light, sinks, faces, open, veils, only, scatters, bends);
    }

    /**
     * The same surface, giving {@code own} light besides: it shows that much whatever light falls on it. Where
     * brightness is true, a light of one is {@link #nits} candelas a square metre: as bright as a lit thing usually
     * is, until it is said ({@link #glowing(Colour, double)}).
     */
    public Surface glowing(final Colour own) {
        return new Surface(base, terms, shine, tightness, own, mirror, glance, flakes, through, haze, nits, light,
                sinks, faces, open, veils, only, scatters, bends);
    }

    /**
     * The same, its own light {@code own} and, where brightness is true, as bright as {@code candelas} candelas a
     * square metre for a light of one: a white of one shows so bright, and a red of a half half as bright in red.
     * Where it is not, its light shows as {@code own} says, as it always did.
     */
    public Surface glowing(final Colour own, final double candelas) {
        return new Surface(base, terms, shine, tightness, own, mirror, glance, flakes, through, haze, candelas,
                light, sinks, faces, open, veils, only, scatters, bends);
    }

    /**
     * The same surface, its colours said as light, not as a screen shows them: where brightness is true they are
     * taken as they are said, and not through the inverse of the screen's curve as every other surface's are. For
     * what is laid over a picture as it is shown, and what is told its light already.
     */
    public Surface asLight() {
        return new Surface(base, terms, shine, tightness, glow, mirror, glance, flakes, through, haze, nits, true,
                sinks, faces, open, veils, only, scatters, bends);
    }

    /** Whether it gives any light of its own, seen from anywhere. */
    public boolean glows() {
        return !dark(glow);
    }

    /**
     * Whether it mirrors its surroundings at all, seen from anywhere: what a look goes by, to ask what a mirror at
     * each point would show only of a surface that shows any of it.
     */
    public boolean mirrors() {
        return !dark(mirror) || glance.map(atGlance -> !dark(atGlance)).orElse(false);
    }

    private boolean dark(final Colour colour) {
        return colour.node().folded() instanceof Constant constant && constant.numbers().stream().allMatch(
                part -> part == 0);
    }

    /** Its colour at a point, unlit: the terms laid over the base, what is of constants alone worked out already. */
    public Colour colour() {
        Colour colour = base;
        for (final Term term : terms) {
            colour = colour.mixed(term.colour(), term.shown());
        }
        return new Colour(colour.node().folded());
    }

    /**
     * The surface for where a pixel covers {@code covers} centimetres of it or more: each term whose features are
     * by then too small to see showing its average everywhere it belongs, the average worked out over the thing by
     * {@code averaged}. A term that still shows is kept as it is.
     */
    public Surface coarser(final double covers, final Averaged averaged) {
        return new Surface(base, terms.stream()
                .map(term -> covers >= FADED * term.smallest() ? term.evened(average(term, averaged)) : term)
                .toList(), shine, tightness, glow, mirror, glance, flakes, through, haze, nits, light, sinks, faces,
                open, veils, only, scatters, bends);
    }

    /**
     * Two surfaces as one: this where {@code share} is one, {@code under} where it is nothing, as a wall stands over
     * its footing. Each keeps its own terms, each belonging to its own part; the highlight is as tight as this one's.
     * Neither may have flakes lying in it, be seen through, or say which way it faces or how shaded it is: each is of a
     * whole surface, and is refused of a part of one.
     */
    public Surface above(final Surface under, final Real share) {
        if (flakes.isPresent() || under.flakes.isPresent()) {
            throw new IllegalArgumentException("a surface with flakes in it stands alone, not over or under another");
        }
        if (seenThrough() || under.seenThrough() || only.isPresent() || under.only.isPresent()) {
            throw new
                    IllegalArgumentException("a surface seen through, or not there all over, stands alone, not"
                    + " over or under another");
        }
        if (faces.isPresent() || under.faces.isPresent() || open.isPresent() || under.open.isPresent()) {
            throw new IllegalArgumentException("a surface that says which way it faces, or how shaded it is, stands"
                    + " alone, not over or under another");
        }
        final Real rest = new Real(1).less(share);
        final List<Term> all = new ArrayList<>();
        under.terms.forEach(term -> all.add(term.within(rest)));
        terms.forEach(term -> all.add(term.within(share)));
        // seen at a glance, each part mirrors what it would by itself: as square on, where it was never told more
        final Optional<Colour> atGlance = glance.isEmpty() && under.glance.isEmpty() ? Optional.empty()
                : Optional.of(under.glance.orElse(under.mirror).mixed(glance.orElse(mirror), share));
        return new Surface(under.base.mixed(base, share), all, under.shine.mixed(shine, share), tightness,
                under.glow.mixed(glow, share), under.mirror.mixed(mirror, share), atGlance, Optional.empty(), 0,
                false, Math.max(nits, under.nits), light && under.light, 0, Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), 0, false);
    }

    /** What {@code term} comes to over the part of the thing it belongs to. */
    private double average(final Term term, final Averaged averaged) {
        final double part = averaged.of(term.within());
        return part > 0 ? averaged.of(term.shown()) / part : 0;
    }
}
