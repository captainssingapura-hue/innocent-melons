package melons.innocent.vehicles.mocks;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Bent;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Wing;

/**
 * An airliner: a round body with a row of windows down either side and a flight deck in its nose, swept wings under it,
 * jets under those, a tall fin, and legs that fold. In centimetres.
 *
 * @param liner what its shape has of its own
 */
record Airliners(Liner liner) implements Look {

    private static final double CM = 100;
    /** Its rings of panes that have the flight deck's windows in them, and the first of the deck's own, counted from
     * its
     * nose. */
    private static final int SIDE = 6;
    private static final int FRONT = 5;
    private static final int DECK = 7;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Carried.OnWings by = (Carried.OnWings) sheet.carried();
        final Tube tube = liner.tube();
        body(tube, to);
        windows(tube, to);
        liner.under().ifPresent(hull -> {
            to.put(Shape.Sort.BODY, "main body", hull.tube().skin((ring, corner) -> false));
            rows("main deck's windows", "main deck's doors", hull.tube(), hull.cabin(), to);
        });
        deck(to);
        final Wing wing = by.wings().getFirst();
        new Surfaces(wing, "wing", 0.13).drawn(to);
        new Surfaces(by.wings().get(1), "tailplane", 0.1).drawn(to);
        new Surfaces(by.wings().get(2), "fin", 0.1).drawn(to);
        roots(wing, to);
        tips(wing, to);
        final List<Mesh> pylons = new ArrayList<>();
        for (int k = 0; k < by.propellers().size(); k++) {
            final FannedJet jet = new FannedJet(by.propellers().get(k).fan(), engine(k, by
                    .propellers().size()), liner.jet().back(), liner.jet().front());
            jet.drawn(to);
            pylons.add(jet.pylon(high(wing, Math.abs(by.propellers().get(k).fan().at().across()))));
        }
        to.put(Shape.Sort.BODY, "pylons", pylons);
        for (int k = 0; k < by.legs().size(); k++) {
            final Liner.Wheels wheels = liner.wheels().get(k);
            new Folding(by.legs().get(k), wheels.called(), wheels.wide(), wheels.apart()).drawn(to);
        }
        lamps(wing, to);
    }

    /** What the {@code k}th from the left is called, of so many. */
    private String engine(final int k, final int many) {
        final String side = 2 * k < many ? "left engine" : "right engine";
        return many < 3 ? side : (k == 0 || k == many - 1 ? "outer " : "inner ") + side;
    }

    /** How high its wing is so far out, in centimetres. */
    private double high(final Wing wing, final double out) {
        return wing.at(out / wing.tip().across()).up() * CM;
    }

    /** Which of its panes are the flight deck's windows: those before whoever flies it, and beside them. */
    private BiPredicate<Integer, Integer> seen() {
        final int all = liner.tube().rings().size();
        return (ring, corner) -> ring == all - FRONT && (corner < 3 || corner >= Tube.CORNERS - 3) || ring == all -
                SIDE && (corner == 2 || corner == 3 || corner == Tube.CORNERS - 3 || corner == Tube.CORNERS - 4);
    }

    private void body(final Tube tube, final Shapes to) {
        to.put(Shape.Sort.BODY, "body", tube.skin(seen()));
        to.put(Shape.Sort.CABIN, "flight deck's walls", tube.lining(tube.rings().size() - DECK, seen()));
        to.put(Shape.Sort.BODY, "belly", new Loft(0, liner.belly()).mesh());
        to.put(Shape.Sort.BODY, "fin's foot", new Loft(0, liner.foot()).mesh());
    }

    private void windows(final Tube tube, final Shapes to) {
        to.put(Shape.Sort.SCREEN, "windows", tube.panes(seen(), 3));
        final Forms forms = new Forms();
        final List<Mesh> frames = new ArrayList<>();
        final Tube.Ring back = tube.rings().get(tube.rings().size() - FRONT);
        final Tube.Ring front = tube.rings().get(tube.rings().size() - FRONT + 1);
        for (final int corner : new int[] {-3, -2, 0, 2, 3}) {
            frames.add(forms.bar(back.corner(corner, 0), front.corner(corner, 0), corner == 0 ? 7 : 9, 9));
        }
        for (int corner = -3; corner < 3; corner++) {
            frames.add(forms.bar(front.corner(corner, 0), front.corner(corner + 1, 0), 6));
            frames.add(forms.bar(back.corner(corner, 0), back.corner(corner + 1, 0), 6));
        }
        to.put(Shape.Sort.BODY, "windows' frames", frames);
        for (int k = 0; k < liner.cabins().size(); k++) {
            final String deck = k == 0 ? "" : "upper ";
            rows(deck + "cabin's windows", deck + "doors", tube, liner.cabins().get(k), to);
        }
    }

    /** Its cabin's windows and doors, down either side. */
    private void rows(final String called, final String ways, final Tube tube, final Liner.Cabin cabin,
                      final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> panes = new ArrayList<>();
        for (double along = cabin.from(); along < cabin.to(); along += cabin.apart()) {
            if (cabin.kept(along)) {
                continue;
            }
            for (final int side : new int[] {-1, 1}) {
                panes.add(new Slab(pane(tube, cabin, along - 12, side), pane(tube, cabin, along + 12, side)).mesh());
            }
        }
        to.put(Shape.Sort.GLASS, called, panes);
        final List<Mesh> doors = new ArrayList<>();
        for (final double at : cabin.doors()) {
            doors.add(tube.patch(at - cabin.wide(), at + cabin.wide(), cabin.top(), cabin.foot(), 1.6));
            doors.add(tube.patch(at - cabin.wide(), at + cabin.wide(), Tube.CORNERS - cabin.foot(), Tube.CORNERS - cabin
                    .top(), 1.6));
        }
        to.put(Shape.Sort.WING, ways, doors);
    }

    /** A window cut across: as its body's side leans there, a little out of it. */
    private List<Vec3> pane(final Tube tube, final Liner.Cabin cabin, final double along, final int side) {
        final Tube.Ring here = tube.ring(along);
        final double up = here.up() + cabin.high() * here.tall();
        int corner = Tube.CORNERS / 4 + 1;
        while (here.corner(corner - 1, 0).y() < up) {
            corner--;
        }
        final Vec3 under = here.corner(corner, 0);
        final Vec3 over = here.corner(corner - 1, 0);
        final double leans = (over.x() - under.x()) / (over.y() - under.y());
        final double out = under.x() + leans * (up - under.y());
        final double tall = cabin.tall();
        return List.of(new Vec3(side * (out - leans * tall - 14), up - tall, along), new Vec3(side * (out - leans * tall
                + 3), up - tall, along), new Vec3(side * (out + leans * tall + 3), up + tall, along), new Vec3(side
                        * (out + leans * tall - 14), up + tall, along));
    }

    private void deck(final Shapes to) {
        final Forms forms = new Forms();
        final double wall = 1_362 + liner.deck().z();
        to.put(Shape.Sort.CABIN, "deck's floor", box(110, 222, 1_362, 228, 1_600), new Slab(round(wall), round(wall
                + 5)).mesh());
        final List<Mesh> seats = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            final double at = side * 53;
            seats.add(forms.box(on(at - 25, 268, 1_502), on(at + 25, 281, 1_552)));
            seats.add(forms.box(on(at - 25, 278, 1_490), on(at + 25, 354, 1_502)));
        }
        to.put(Shape.Sort.SEAT, "seats", seats);
        for (final int side : new int[] {-1, 1}) {
            new Crew(on(side * 53, 281, 1_520)).drawn(to);
        }
        final double half = liner.roomy() * 118;
        to.put(Shape.Sort.CABIN, "instruments", forms.pane(10, on(-half, 262, 1_596), on(half, 262, 1_596), on(half - 8,
                312, 1_616), on(8 - half, 312, 1_616)), forms.box(on(-20, 228, 1_510), on(20, 272, 1_600)));
    }

    /** Its body cut across there, a little further in. */
    private List<Vec3> round(final double along) {
        final Tube.Ring ring = liner.tube().ring(along);
        return IntStream.range(0, Tube.CORNERS).mapToObj(corner -> ring.corner(corner, -5)).toList();
    }

    /** As wide to either side, so many times as wide as in the one with one aisle. */
    private Mesh box(final double half, final double low, final double back, final double high, final double front) {
        return new Forms().box(on(-half * liner.roomy(), low, back), on(half * liner.roomy(), high, front));
    }

    /** What is there in the flight deck of the one with one aisle, where it is in this one's. */
    private Vec3 on(final double across, final double up, final double along) {
        return new Vec3(across, up, along).plus(liner.deck());
    }

    /** Deeper at its roots than a plain taper has it, behind. */
    private void roots(final Wing wing, final Shapes to) {
        final List<Mesh> roots = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            roots.add(new Slab(root(wing, side, liner.roots().get(0)), root(wing, side, liner.roots().get(1))).mesh());
        }
        to.put(Shape.Sort.BODY, "wings' roots", roots);
    }

    private List<Vec3> root(final Wing wing, final int side, final Liner.Root cut) {
        final List<Vec3> all = new ArrayList<>();
        // full nearly to its end, for its leg to be folded away in it
        final double full = Math.max(0.6, 0.8 * cut.last());
        for (final double[] at : new double[][] {{0.05, 0.6}, {full, 0.6}, {cut.last(), 0}, {full, -0.5}, {0.05,
            -0.5}}) {
            all.add(on(wing, side, cut.share(), Math.min(at[0], cut.last()), cut.thick() * at[1]));
        }
        return all;
    }

    /** Its wings' tips, each going up with the last length of a wing that bends. */
    private void tips(final Wing wing, final Shapes to) {
        final List<Mesh> tips = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            final Optional<Bent> last = wing.bent().stream().filter(one -> one.side() == side).reduce((one, next) ->
                    next);
            final Vec3 by = last.map(one -> new Vec3(one.at().across(), one.at().up(), one.at().along()).times(CM))
                    .orElseGet(() -> new Vec3(0, 0, 0));
            final List<Mesh> own = new ArrayList<>();
            for (int k = 1; k < liner.tips().size(); k++) {
                own.add(new Slab(tip(wing, side, liner.tips().get(k - 1), by), tip(wing, side, liner.tips().get(k),
                        by)).mesh());
            }
            if (last.isPresent()) {
                to.spinning(Shape.Sort.WING, (side < 0 ? "left" : "right") + " wing tip", own, by, Shape.Spins.SHAFT);
            } else {
                tips.addAll(own);
            }
        }
        if (!tips.isEmpty()) {
            to.put(Shape.Sort.WING, "wing tips", tips);
        }
    }

    /** Cut across, seen from {@code by}. */
    private List<Vec3> tip(final Wing wing, final int side, final Liner.Tip cut, final Vec3 by) {
        final Vec3 at = on(wing, side, 1, 0, 0).plus(new Vec3(side * cut.out(), cut.up(), -cut.back())).minus(by);
        final double deep = cut.deep() * wing.tapers() * CM;
        return Stream.of(new double[] {0, 0}, new double[] {0.3, 0.05}, new double[] {1, 0}, new double[] {0.3, -0.05})
                .map(one -> at.plus(new Vec3(side * -one[1] * deep * Math.sin(cut.leans()), one[1] * deep * Math.cos(cut
                        .leans()), -one[0] * deep))).toList();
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
        to.put(Shape.Sort.TAIL, "tail lamp", new Forms().box(liner.tail().minus(new Vec3(6, 7, 6)),
                liner.tail().plus(new Vec3(6, 7, 6))));
    }
}
