package melons.innocent.tenancies.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.signs.lettering.Fit;
import melons.innocent.signs.lettering.Glyphs;
import melons.innocent.signs.lettering.Letter;
import melons.innocent.signs.lettering.Writing;

import java.util.ArrayList;
import java.util.List;

/**
 * A shop's signage as it is built on its front, sized to the {@link Zone} it is given: what of it is drawn only, as
 * sheets, the main line's faces first; what of it is met, as pieces (a projecting sign's disc and bracket, nothing
 * else); and what its fascia is painted, where its style says.
 */
record Signboard(Zone zone, Signage signage, Glyphs glyphs) {

    /** How wide a sign is at the most, and how much it leaves of the front each side. */
    private static final double WIDEST = 1_000;
    private static final double SIDE = 50;
    /** A lit box: how deep, how far its lines keep within its edge (of its height), and how far its letters stand. */
    private static final double BOX = 15;
    private static final double PAD = 0.14;
    private static final double RAISED = 1.5;
    /** Letters standing off: how far they stand off, how thick, and the slats' thickness, width and gaps. */
    private static final double OFF = 5;
    private static final double THICK = 6;
    private static final double SLAT = 3;
    private static final double SLAT_WIDE = 7;
    private static final double SLAT_GAP = 4;
    /** How much of the lines' room the main line takes where there is a second, and the gap between. */
    private static final double MAIN = 0.6;
    private static final double GAP = 0.08;

    /** What its fascia is painted: its own colour where its letters stand off it, else {@code usual}. */
    Cover fascia(final Cover usual) {
        return switch (signage.sign()) {
            case Sign.StandOff off -> new Cover(new Materials.Render(), shade(off).red(), shade(off).green(),
                    shade(off).blue(), false);
            default -> usual;
        };
    }

    private Colour shade(final Sign.StandOff off) {
        return off.slatted() ? off.fascia().darker(0.4) : off.fascia();
    }

    /** What of it is drawn only, the main line's faces first. */
    List<Sheet> sheets() {
        final List<Sheet> all = new ArrayList<>(switch (signage.sign()) {
            case Sign.LitBox lit -> lit(lit);
            case Sign.StandOff off -> standing(off);
            case Sign.Plain plain -> List.<Sheet>of();
        });
        if (signage.projecting() instanceof Projecting.Disc disc) {
            all.addAll(new Hung(zone, disc, signage.emblem(), glyphs).sheets());
        }
        return all;
    }

    /** What of it is met: a projecting sign's disc and bracket; nothing of a sign on the front. */
    List<Work> pieces() {
        return signage.projecting() instanceof Projecting.Disc disc
                ? new Hung(zone, disc, signage.emblem(), glyphs).pieces()
                : List.of();
    }

    private double wide() {
        return Math.min(WIDEST, zone.wide() - 2 * SIDE);
    }

    private List<Sheet> lit(final Sign.LitBox lit) {
        final double tall = zone.tall() - 2 * Fronting.MARGIN;
        final double up = (zone.low() + zone.high()) / 2;
        final double front = zone.front() - BOX;
        final Sheeting sheeting = new Sheeting();
        final List<Sheet> all = new ArrayList<>(lines(lit.wording(), new Plane(zone.middle(), up, front - RAISED),
                wide() - 2 * PAD * tall, tall * (1 - 2 * PAD), RAISED, glowing(lit.letters()), glowing(lit.second())));
        all.add(new Sheet(List.of(sheeting.oblong(new Plane(zone.middle(), up, front), wide(), tall)),
                glowing(lit.face())));
        final List<Patch> sides = sheeting.box(new Bounds(new Spot(zone.middle() - wide() / 2, up - tall / 2, front),
                new Spot(zone.middle() + wide() / 2, up + tall / 2, zone.front()))).subList(2, 6);
        all.add(new Sheet(sides, painted(lit.returns())));
        return all;
    }

    private List<Sheet> standing(final Sign.StandOff off) {
        final double behind = off.slatted() ? zone.front() - SLAT : zone.front();
        final double tall = zone.tall() - 2 * Fronting.MARGIN;
        final double up = (zone.low() + zone.high()) / 2;
        final List<Sheet> all = new ArrayList<>(lines(off.wording(), new Plane(zone.middle(), up, behind - OFF
                - THICK), wide(), tall * (1 - PAD), THICK, glowing(off.letters()), glowing(off.second())));
        if (off.slatted()) {
            final List<Patch> slats = new ArrayList<>();
            for (double at = zone.left() + SLAT_GAP; at + SLAT_WIDE <= zone.right() - SLAT_GAP;
                 at += SLAT_WIDE + SLAT_GAP) {
                slats.addAll(new Sheeting().box(new Bounds(new Spot(at, zone.low(), behind), new Spot(at + SLAT_WIDE,
                        zone.high(), zone.front()))));
            }
            all.add(new Sheet(slats, new Cover(new Materials.Render(), off.fascia().red(), off.fascia().green(),
                    off.fascia().blue(), false)));
        }
        return all;
    }

    /**
     * Its wording in {@code plane}, standing {@code deep} out of it: the main line, and the second under it where
     * there is one; the main line's faces first, then their walls, then the second line's.
     */
    private List<Sheet> lines(final Wording wording, final Plane plane, final double wide, final double tall,
                              final double deep, final Cover main, final Cover second) {
        final Writing writing = new Writing(glyphs);
        final Sheeting sheeting = new Sheeting();
        final List<Sheet> all = new ArrayList<>();
        final double first = wording.seconded() ? MAIN * tall : tall;
        final Plane top = new Plane(plane.middle().plus(new Spot(0, (tall - first) / 2, 0)), plane.right(),
                plane.up(), plane.out());
        final List<Letter> emblem = new Emblems(signage.emblem()).written(first);
        final double beside = emblem.isEmpty() ? 0 : first * (1 + GAP);
        final List<Letter> letters = writing.written(wording.main(), new Fit(wide - beside, first, true));
        final double left = letters.stream().mapToDouble(one -> one.reach()[0]).min().orElse(0);
        final double right = letters.stream().mapToDouble(one -> one.reach()[2]).max().orElse(0);
        final double whole = right - left + beside;
        final Plane text = top.aside(emblem.isEmpty() ? 0 : -whole / 2 + beside - left);
        all.add(sheeting.faces(letters, text, main));
        all.add(sheeting.walls(letters, text, deep, walled(main)));
        if (!emblem.isEmpty()) {
            final Plane at = top.aside(-whole / 2 + first / 2);
            final Cover drawn = glowing(signage.emblem().colour());
            all.add(sheeting.faces(emblem, at, drawn));
            all.add(sheeting.walls(emblem, at, deep, walled(drawn)));
        }
        if (wording.seconded()) {
            final double under = tall * (1 - MAIN - GAP);
            final Plane low = new Plane(plane.middle().plus(new Spot(0, -(tall - under) / 2, 0)), plane.right(),
                    plane.up(), plane.out());
            final List<Letter> more = writing.written(wording.second(), new Fit(wide, under, true));
            all.add(sheeting.faces(more, low, second));
            all.add(sheeting.walls(more, low, deep, walled(second)));
        }
        return all;
    }

    private Cover glowing(final Colour colour) {
        return new Cover(new Materials.LitPaper(), colour.red(), colour.green(), colour.blue(), false);
    }

    private Cover painted(final Colour colour) {
        return new Cover(new Materials.GlossPaint(), colour.red(), colour.green(), colour.blue(), false);
    }

    /** The walls round glowing letters: painted their colour, a little darker, not glowing. */
    private Cover walled(final Cover face) {
        return new Cover(new Materials.GlossPaint(), face.red() * 0.75, face.green() * 0.75, face.blue() * 0.75,
                false);
    }
}
