package melons.innocent.grounds.works.under;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Sheet;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Digs;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Formed;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.core.growing.Claim;
import melons.innocent.grounds.core.growing.Part;

import java.util.ArrayList;
import java.util.List;

/**
 * A box tunnel as it stands, from its surface and what is stated of it. Its walls stand outside its surface, on its
 * floor, and go up past its roof to hold the earth on it; a wall across the roof at either end holds that too.
 *
 * @param box it
 * @param bed its surface
 */
record BuiltBox(BoxTunnel box, Strip bed) implements Standing {

    private static final double METRE = 100;
    /** How far past its ends what is dug for it goes, in centimetres. */
    private static final double PAST = 50;

    /** Something of it all along from so far to so far, and how high over its surface it begins and ends. */
    private record Member(Strip across, double low, double high) {

        Slab slab() {
            return new Slab(across.raised(high * METRE), (high - low) * METRE);
        }
    }

    BuiltBox {
        final List<Double> places = new ArrayList<>();
        final double length = bed.along().getLast();
        places.add(box.concrete().brow() * METRE);
        places.add(length - box.concrete().brow() * METRE);
        box.windows().ifPresent(windows -> {
            for (int k = 0; k < windows.many(); k++) {
                places.add(windows.begins(k) * METRE);
                places.add((windows.begins(k) + windows.wide()) * METRE);
            }
        });
        bed = bed.told(places);
    }

    /** What there is of it where its wall has a window, or has none, and where the earth on it is held, or lies. */
    private List<Member> members(final Strip along, final boolean open, final boolean brow) {
        final BoxTunnel.Concrete thick = box.concrete();
        final List<Member> members = new ArrayList<>();
        members.add(new Member(along.sideways(thick.walls() * METRE), -thick.floor(), 0));
        members.add(new Member(along, box.high(), brow ? box.top() : box.high() + thick.roof()));
        for (final boolean right : new boolean[] {false, true}) {
            final Strip wall = right ? along.rightward(0, thick.walls() * METRE) : along.leftward(0, thick.walls()
                    * METRE);
            if (open && box.windows().orElseThrow().right() == right) {
                members.add(new Member(wall, 0, box.windows().orElseThrow().sill()));
                members.add(new Member(wall, box.windows().orElseThrow().head(), box.top()));
            } else {
                members.add(new Member(wall, 0, box.top()));
            }
        }
        return members;
    }

    private Member earth(final Strip along) {
        return new Member(along, box.high() + box.concrete().roof(), box.top());
    }

    private boolean open(final double middle) {
        return box.windows().filter(windows -> windows.open(middle / METRE)).isPresent();
    }

    private boolean brow(final double middle) {
        final double deep = box.concrete().brow() * METRE;
        return middle < deep || middle > bed.along().getLast() - deep;
    }

    @Override
    public Mass solid() {
        final List<Double> along = bed.along();
        final List<List<Cast>> casts = new ArrayList<>();
        for (int k = 0; k + 1 < along.size(); k++) {
            final double middle = (along.get(k) + along.get(k + 1)) / 2;
            final Strip piece = new Strip(bed.left().subList(k, k + 2), bed.right().subList(k, k + 2));
            final List<Member> members = members(piece, open(middle), brow(middle));
            if (!brow(middle)) {
                members.add(earth(piece));
            }
            casts.add(members.stream().flatMap(one -> one.slab().casts().stream()).flatMap(List::stream).toList());
        }
        return new Mass(bed, casts);
    }

    @Override
    public Faces faces() {
        final Cover concrete = new Cover(new Materials.Concrete());
        final List<Sheet> sheets = new ArrayList<>();
        final List<Double> along = bed.along();
        int from = 0;
        for (int k = 1; k < along.size(); k++) {
            final double middle = (along.get(from) + along.get(from + 1)) / 2;
            final boolean last = k + 1 == along.size();
            final double next = last ? middle : (along.get(k) + along.get(k + 1)) / 2;
            if (!last && open(next) == open(middle) && brow(next) == brow(middle)) {
                continue;
            }
            // as far as it goes on alike
            final Strip piece = new Strip(bed.left().subList(from, k + 1), bed.right().subList(from, k + 1));
            for (final Member member : members(piece, open(middle), brow(middle))) {
                sheets.add(member.slab().over(concrete));
                sheets.add(member.slab().sides(concrete));
                sheets.add(member.slab().under(concrete));
            }
            if (!brow(middle)) {
                sheets.add(earth(piece).slab().over(box.cover().with().cover()));
            }
            from = k;
        }
        return new Faces(List.of(), sheets);
    }

    /** How the land is dug away beside one of its walls. */
    Formed beside(final boolean right) {
        return beside(right, bed);
    }

    private Formed beside(final boolean right, final Strip along) {
        final BoxTunnel.Beside said = box.beside(right);
        final Strip from = along.sideways(box.concrete().walls() * METRE).raised(said.high() * METRE);
        return new Formed(from, said.sides().dug(from.along()), said.sides().dug(from.along()));
    }

    /** How it is dug away all round, where that is as high everywhere. */
    Formed round() {
        final Formed left = beside(false);
        return new Formed(left.bed(), left.lefts(), beside(true).rights());
    }

    /**
     * What is dug for it goes on a little past either end of it, as far as an earthwork does, so that nothing is left
     * standing between it and what is dug for whatever goes on from it; but not where a bore does, which does so
     * itself.
     */
    @Override
    public Digs dug() {
        final Strip goes = box.behind().any() ? bed : bed.longer(PAST);
        final Strip foot = goes.sideways(box.concrete().walls() * METRE).raised(-box.concrete().floor() * METRE);
        final List<Flat> flats = foot.flats();
        final List<List<Flat>> left = beside(false, goes).side(true);
        final List<List<Flat>> right = beside(true, goes).side(false);
        final List<List<Flat>> pieces = new ArrayList<>();
        for (int k = 0; k < left.size(); k++) {
            final List<Flat> piece = new ArrayList<>(flats.subList(2 * k, 2 * k + 2));
            piece.addAll(left.get(k));
            piece.addAll(right.get(k));
            if (k == 0 && box.behind().first()) {
                piece.addAll(round().end(true));
            }
            if (k + 1 == left.size() && box.behind().last()) {
                piece.addAll(round().end(false));
            }
            pieces.add(piece);
        }
        return new Digs(List.of()).of(pieces);
    }

    /**
     * The earth on its roof, between the walls that hold that at either end; all else that is dug for it; and wherever
     * it stands over the land.
     */
    @Override
    public Claim takes() {
        final double brow = box.concrete().brow() * METRE;
        final Strip whole = bed.sideways(box.concrete().walls() * METRE).raised(box.top() * METRE);
        final List<Flat> earth = bed.along().getLast() > 2 * brow ? bed.part(brow, bed.along().getLast() - brow).raised(
                box.top() * METRE).flats() : List.of();
        return new Claim().and(Part.Is.COVERED, earth).dug(dug().lengths()).and(Part.Is.RAISED, whole.flats());
    }
}
