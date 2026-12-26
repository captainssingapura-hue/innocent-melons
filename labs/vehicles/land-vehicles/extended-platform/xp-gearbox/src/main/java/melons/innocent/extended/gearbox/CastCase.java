package melons.innocent.extended.gearbox;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * One of a gearbox's castings: a skin as thick all over, its outline changing evenly from each place along it to the
 * next, open at both ends; on that rims, holed where they stand out to be bolted to what is before it or behind, and
 * ribs, which are rims with no holes; and in it walls, holed for the shafts' bearings. How far along is how far behind
 * where the gearbox is bolted to its engine.
 *
 * @param places its outline at each place along it, the first first
 * @param middle a place inside every one of those
 * @param wall   how thick its skin is
 * @param rims   what stands out round it
 * @param walls  what goes across it inside, each where it is as large all through
 * @param round  how many spots go round it
 */
public record CastCase(List<Place> places, Spot middle, double wall, List<Rim> rims, List<Wall> walls, int round) {

    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final int BOLT_ROUND = 12;
    /** How many flat sides a bearing's hole is round in: as many as the bearing. */
    private static final int BORED = 48;

    public CastCase {
        places = List.copyOf(places);
        rims = List.copyOf(rims);
        walls = List.copyOf(walls);
        if (places.size() < 2 || wall <= 0) {
            throw new IllegalArgumentException("from one place to another, and something thick: " + wall);
        }
    }

    /**
     * What its outside is somewhere along it.
     *
     * @param at     how far along
     * @param girdle the outline there
     */
    public record Place(double at, Girdle girdle) {
    }

    /**
     * What stands out round it, where its outline is the same from its one side to its other.
     *
     * @param from  from how far along
     * @param to    to how far
     * @param out   how far out it stands
     * @param bolts its bolts' holes
     */
    public record Rim(double from, double to, double out, Bolts bolts) {
    }

    /**
     * The holes for a rim's bolts, evenly round it as seen from its case's middle, the first half a step round.
     *
     * @param count  how many; nought, and it is a rib
     * @param out    how far out from the skin their middles are
     * @param radius how far round each is
     */
    public record Bolts(int count, double out, double radius) {
        /** None. */
        public Bolts() {
            this(0, 0, 0);
        }
    }

    /**
     * What goes across it inside.
     *
     * @param from  from how far along
     * @param to    to how far
     * @param holes the holes in it
     */
    public record Wall(double from, double to, List<Girdle.Round> holes) {
        public Wall {
            holes = List.copyOf(holes);
        }
    }

    /** Its form. */
    public Mesh form() {
        final List<Mesh> all = new ArrayList<>(List.of(skin()));
        rims.forEach(rim -> all.add(rimmed(rim)));
        walls.forEach(across -> all.add(walled(across)));
        return new Shapes(round).joined(all);
    }

    /** Its outline {@code along} it, {@code out} further out. */
    public List<Spot> outline(final double along, final double out) {
        for (int i = 1; i < places.size(); i++) {
            if (along <= places.get(i).at()) {
                final Place a = places.get(i - 1);
                final Place b = places.get(i);
                final double share = (along - a.at()) / (b.at() - a.at());
                return between(a.girdle().seen(middle, round, out), b.girdle().seen(middle, round, out), share);
            }
        }
        throw new IllegalArgumentException(along + " is behind it");
    }

    private List<Spot> between(final List<Spot> a, final List<Spot> b, final double share) {
        final List<Spot> all = new ArrayList<>();
        for (int i = 0; i < a.size(); i++) {
            all.add(new Spot(a.get(i).u() + (b.get(i).u() - a.get(i).u()) * share,
                    a.get(i).v() + (b.get(i).v() - a.get(i).v()) * share));
        }
        return all;
    }

    /** Its skin: outside, inside, and what closes that at its two ends. */
    private Mesh skin() {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        final List<List<Spot>> outer = places.stream().map(p -> p.girdle().seen(middle, round, 0)).toList();
        final List<List<Spot>> inner = places.stream().map(p -> p.girdle().seen(middle, round, -wall)).toList();
        for (int i = 1; i < places.size(); i++) {
            strip(forming, new Ring(outer.get(i - 1), places.get(i - 1).at()), new Ring(outer.get(i),
                    places.get(i).at()), 1);
            strip(forming, new Ring(inner.get(i - 1), places.get(i - 1).at()), new Ring(inner.get(i),
                    places.get(i).at()), -1);
        }
        end(forming, outer.getFirst(), inner.getFirst(), new Vec3(0, 0, 1), places.getFirst().at());
        end(forming, outer.getLast(), inner.getLast(), new Vec3(0, 0, -1), places.getLast().at());
        return forming.formed();
    }

    /** One of the skin's outlines, so far along. */
    private record Ring(List<Spot> spots, double along) {
        Vec3 at(final int i) {
            final Spot spot = spots.get(i % spots.size());
            return new Vec3(spot.u(), spot.v(), -along);
        }

        /** The way straight out of it there, across it. */
        Vec3 out(final int i, final int side) {
            final Spot on = spots.get((i + spots.size() - 1) % spots.size()).to(spots.get((i + 1) % spots.size()));
            return new Vec3(side * on.v(), -side * on.u(), 0).unit();
        }
    }

    private void strip(final Forming forming, final Ring a, final Ring b, final int side) {
        for (int i = 0; i < round; i++) {
            final int p = forming.point(a.at(i), a.out(i, side));
            final int q = forming.point(a.at(i + 1), a.out(i + 1, side));
            final int r = forming.point(b.at(i + 1), b.out(i + 1, side));
            final int s = forming.point(b.at(i), b.out(i, side));
            forming.faced(p, q, r);
            forming.faced(p, r, s);
        }
    }

    private void end(final Forming forming, final List<Spot> outer, final List<Spot> inner, final Vec3 out,
                     final double along) {
        final Ring around = new Ring(outer, along);
        final Ring within = new Ring(inner, along);
        for (int i = 0; i < round; i++) {
            final int p = forming.point(around.at(i), out);
            final int q = forming.point(around.at(i + 1), out);
            final int r = forming.point(within.at(i + 1), out);
            final int s = forming.point(within.at(i), out);
            forming.faced(p, q, r);
            forming.faced(p, r, s);
        }
    }

    private Mesh rimmed(final Rim rim) {
        final double along = (rim.from() + rim.to()) / 2;
        final List<List<Spot>> holes = new ArrayList<>(List.of(outline(along, 0)));
        bolted(rim).forEach(at -> holes.add(new Outlines(BOLT_ROUND).circle(at, rim.bolts().radius())));
        return across(outline(along, rim.out()), holes, rim.from(), rim.to());
    }

    /** Where the middles of a rim's bolts are. */
    public List<Spot> bolted(final Rim rim) {
        final int count = rim.bolts().count();
        if (count == 0) {
            return List.of();
        }
        final List<Spot> line = outline((rim.from() + rim.to()) / 2, rim.bolts().out());
        final List<Spot> all = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            all.add(line.get((int) Math.round((i + 0.5) * round / count) % round));
        }
        return all;
    }

    private Mesh walled(final Wall across) {
        return across(outline((across.from() + across.to()) / 2, -wall), across.holes().stream()
                .map(h -> new Outlines(BORED).circle(h.at(), h.radius())).toList(), across.from(), across.to());
    }

    private Mesh across(final List<Spot> outline, final List<List<Spot>> holes, final double from, final double to) {
        return new Plate(outline, holes, new Vec3(0, 0, -(from + to) / 2), ACROSS, UP, to - from).mesh();
    }
}
