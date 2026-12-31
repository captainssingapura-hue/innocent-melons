package melons.innocent.vehicles.mocks;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Wing;

/**
 * An airliner: a round body with a row of windows down either side and a flight deck in its nose, swept wings under it
 * turned up at their tips, a jet under each, a tall fin, and legs that fold. In centimetres.
 */
record Airliners() implements Look {

    private static final double CM = 100;
    /** Its rings of panes that have the flight deck's windows in them, from behind; and the first of the deck's own. */
    private static final int SIDE = 6;
    private static final int FRONT = 7;
    private static final int DECK = 5;
    /** How far one of the cabin's windows is from the next. */
    private static final double APART = 50.8;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Carried.OnWings by = (Carried.OnWings) sheet.carried();
        final Tube tube = tube();
        body(tube, to);
        windows(tube, to);
        deck(to);
        final Wing wing = by.wings().getFirst();
        new Surfaces(wing, "wing", 0.13).drawn(to);
        new Surfaces(by.wings().get(1), "tailplane", 0.1).drawn(to);
        new Surfaces(by.wings().get(2), "fin", 0.1).drawn(to);
        roots(wing, to);
        tips(wing, to);
        final List<Mesh> pylons = new ArrayList<>();
        for (int k = 0; k < by.propellers().size(); k++) {
            final FannedJet jet = new FannedJet(by.propellers().get(k).fan(), k == 0 ? "left engine" : "right engine",
                    250, 90);
            jet.drawn(to);
            pylons.add(jet.pylon(high(wing, Math.abs(by.propellers().get(k).fan().at().across()))));
        }
        to.put(Shape.Sort.BODY, "pylons", pylons);
        new Folding(by.legs().get(0), "left", 40, 43).drawn(to);
        new Folding(by.legs().get(1), "right", 40, 43).drawn(to);
        new Folding(by.legs().get(2), "nose", 19, 19).drawn(to);
        lamps(wing, to);
    }

    /** How high its wing is so far out, in centimetres. */
    private double high(final Wing wing, final double out) {
        return wing.at(out / wing.tip().across()).up() * CM;
    }

    private Tube tube() {
        return new Tube(List.of(new Tube.Ring(-2_020, 480, 14, 20), new Tube.Ring(-1_700, 443, 74, 82), new Tube.Ring(
                -1_300, 392, 134, 143), new Tube.Ring(-900, 345, 178, 189), new Tube.Ring(-620, 332, 188, 200), new
                                Tube.Ring(1_360, 332, 188, 200), new Tube.Ring(1_470, 322, 181, 186), new
                                        Tube.Ring(1_545, 311, 164, 161), new Tube.Ring(1_690, 255, 108, 75), new
                                                Tube.Ring(1_760, 247, 70, 53), new Tube.Ring(1_815, 246, 36, 26), new
                                                        Tube.Ring(1_830, 248, 6, 5)));
    }

    /** Which of its panes are the flight deck's windows: those before whoever flies it, and beside them. */
    private BiPredicate<Integer, Integer> seen() {
        return (ring, corner) -> ring == FRONT && (corner < 3 || corner >= Tube.CORNERS - 3) || ring == SIDE && (corner
                == 2 || corner == 3 || corner == Tube.CORNERS - 3 || corner == Tube.CORNERS - 4);
    }

    private void body(final Tube tube, final Shapes to) {
        to.put(Shape.Sort.BODY, "body", tube.skin(seen()));
        to.put(Shape.Sort.CABIN, "flight deck's walls", tube.lining(DECK, seen()));
        // where its wings go through it, and its wheels are folded away
        to.put(Shape.Sort.BODY, "belly", new Loft(new Rib(-560, 158, 200, 60, 130), new Rib(-400, 122, 230, 120, 186),
                new Rib(330, 122, 236, 120, 190), new Rib(560, 150, 200, 60, 130)).mesh());
        to.put(Shape.Sort.BODY, "fin's foot", new Loft(new Rib(-1_560, 470, 560, 26, 10), new Rib(-1_180, 520, 566, 16,
                8), new Rib(-960, 528, 536, 6, 4)).mesh());
    }

    private void windows(final Tube tube, final Shapes to) {
        to.put(Shape.Sort.SCREEN, "windows", tube.panes(seen(), 3));
        final Forms forms = new Forms();
        final List<Mesh> frames = new ArrayList<>();
        final Tube.Ring back = tube.rings().get(FRONT);
        final Tube.Ring front = tube.rings().get(FRONT + 1);
        for (final int corner : new int[] {-3, -2, 0, 2, 3}) {
            frames.add(forms.bar(back.corner(corner, 0), front.corner(corner, 0), corner == 0 ? 7 : 9, 9));
        }
        for (int corner = -3; corner < 3; corner++) {
            frames.add(forms.bar(front.corner(corner, 0), front.corner(corner + 1, 0), 6));
            frames.add(forms.bar(back.corner(corner, 0), back.corner(corner + 1, 0), 6));
        }
        to.put(Shape.Sort.BODY, "windows' frames", frames);
        final List<Mesh> cabin = new ArrayList<>();
        for (double along = -860; along < 1_150; along += APART) {
            final Tube.Ring here = tube.ring(along);
            // between the corner straight out and the one over it the side is flat
            final double up = here.up() + 0.19 * here.tall();
            final Vec3 under = here.corner(Tube.CORNERS / 4, 0);
            final Vec3 over = here.corner(Tube.CORNERS / 4 - 1, 0);
            final double out = under.x() + (over.x() - under.x()) * (up - under.y()) / (over.y() - under.y());
            for (final int side : new int[] {-1, 1}) {
                cabin.add(forms.box(new Vec3(side * (out - 14), up - 17, along - 12), new Vec3(side * (out + 3), up +
                        17, along + 12)));
            }
        }
        to.put(Shape.Sort.GLASS, "cabin's windows", cabin);
        final List<Mesh> doors = new ArrayList<>();
        for (final double at : new double[] {-1_010, 1_215}) {
            doors.add(tube.patch(at - 43, at + 43, 2, 5, 1.6));
            doors.add(tube.patch(at - 43, at + 43, Tube.CORNERS - 5, Tube.CORNERS - 2, 1.6));
        }
        to.put(Shape.Sort.WING, "doors", doors);
    }

    private void deck(final Shapes to) {
        final Forms forms = new Forms();
        to.put(Shape.Sort.CABIN, "deck's floor", forms.box(new Vec3(-110, 222, 1_362), new Vec3(110, 228, 1_600)), forms
                .box(new Vec3(-160, 240, 1_362), new Vec3(160, 430, 1_366)), forms.box(new Vec3(-120, 190, 1_362), new
                        Vec3(120, 480, 1_368)));
        final List<Mesh> seats = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            final double at = side * 53;
            seats.add(forms.box(new Vec3(at - 25, 268, 1_502), new Vec3(at + 25, 281, 1_552)));
            seats.add(forms.box(new Vec3(at - 25, 278, 1_490), new Vec3(at + 25, 354, 1_502)));
        }
        to.put(Shape.Sort.SEAT, "seats", seats);
        for (final int side : new int[] {-1, 1}) {
            new Crew(new Vec3(side * 53, 281, 1_520)).drawn(to);
        }
        to.put(Shape.Sort.CABIN, "instruments", forms.pane(10, new Vec3(-118, 262, 1_596), new Vec3(118, 262, 1_596),
                new Vec3(110, 312, 1_616), new Vec3(-110, 312, 1_616)), forms.box(new Vec3(-20, 228, 1_510), new
                        Vec3(20, 272, 1_600)));
    }

    /** Deeper at its roots than a plain taper has it, behind. */
    private void roots(final Wing wing, final Shapes to) {
        final List<Mesh> roots = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            final List<Vec3> in = new ArrayList<>();
            final List<Vec3> out = new ArrayList<>();
            for (final double[] at : new double[][] {{0.05, 0.6}, {0.6, 0.6}, {1.32, 0}, {0.6, -0.5}, {0.05, -0.5}}) {
                in.add(on(wing, side, 0.09, at[0], 0.12 * at[1]));
                out.add(on(wing, side, 0.31, Math.min(at[0], 0.7), 0.1 * at[1]));
            }
            roots.add(new Slab(in, out).mesh());
        }
        to.put(Shape.Sort.BODY, "wings' roots", roots);
    }

    /** A tip turned up, narrower and further back the higher it goes. */
    private void tips(final Wing wing, final Shapes to) {
        final List<Mesh> tips = new ArrayList<>();
        final double[][] round = {{0, 0}, {0.3, 0.05}, {1, 0}, {0.3, -0.05}};
        for (final int side : new int[] {-1, 1}) {
            final List<List<Vec3>> cuts = new ArrayList<>();
            // how far out, up and back, how deep, and how far over it leans
            for (final double[] cut : new double[][] {{0, 0, 0, 1, 0}, {42, 26, 42, 0.82, 0.8}, {74, 236, 168, 0.36,
                1.35}}) {
                final Vec3 at = on(wing, side, 1, 0, 0).plus(new Vec3(side * cut[0], cut[1], -cut[2]));
                final double deep = cut[3] * wing.tapers() * CM;
                cuts.add(java.util.Arrays.stream(round).map(one -> at.plus(new Vec3(side * -one[1] * deep * Math.sin(
                        cut[4]), one[1] * deep * Math.cos(cut[4]), -one[0] * deep))).toList());
            }
            tips.add(new Slab(cuts.get(0), cuts.get(1)).mesh());
            tips.add(new Slab(cuts.get(1), cuts.get(2)).mesh());
        }
        to.put(Shape.Sort.WING, "wing tips", tips);
    }

    /** Where the wing is so much of the way out, so much of its depth from its edge back, and so much over its middle.
     * */
    private Vec3 on(final Wing wing, final int side, final double share, final double back, final double over) {
        final double deep = wing.deep(share);
        final Spot at = wing.sided(wing.at(share).plus(wing.ahead().times((0.25 - back) *
                deep)).plus(wing.faces().times( over * deep)), side);
        return new Vec3(at.across(), at.up(), at.along()).times(CM);
    }

    private void lamps(final Wing wing, final Shapes to) {
        final Vec3 at = on(wing, 1, 0.14, 0, 0);
        to.pair(Shape.Sort.LAMP, "lamps", at.plus(new Vec3(-16, -5, -4)), at.plus(new Vec3(16, 7, 5)));
        to.put(Shape.Sort.TAIL, "tail lamp", new Forms().box(new Vec3(-6, 472, -2_030), new Vec3(6, 486, -2_018)));
    }
}
