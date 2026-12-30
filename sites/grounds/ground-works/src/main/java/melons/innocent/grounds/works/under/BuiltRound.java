package melons.innocent.grounds.works.under;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Digs;
import melons.innocent.grounds.core.Faced;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Stave;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.core.growing.Claim;
import melons.innocent.grounds.core.growing.Part;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * A round tunnel as it stands, from its surface and what is stated of it: its lining in staves, as a barrel is, its
 * floor, and the walls at its ends.
 *
 * @param tunnel it
 * @param bed    its surface
 */
record BuiltRound(RoundTunnel tunnel, Strip bed) implements Standing {

    private static final double METRE = 100;
    /** How many staves go round it. */
    private static final int STAVES = 32;

    BuiltRound {
        final double thick = tunnel.mouth().thick() * METRE;
        bed = bed.told(List.of(thick, bed.along().getLast() - thick));
    }

    /** Its middle, at each of its surface's places. */
    List<Spot> line() {
        return IntStream.range(0, bed.left().size()).mapToObj(k -> bed.left().get(k).plus(bed.right().get(k)).times(0.5)
                .plus(new Spot(0, tunnel.middle() * METRE, 0))).toList();
    }

    /** The way out from its middle at a place, so many staves round from straight up. */
    private Spot out(final int place, final int stave) {
        final Spot way = bed.right().get(place).minus(bed.left().get(place));
        final double round = 2 * Math.PI * stave / STAVES;
        return new Spot(way.across(), 0, way.along()).unit().times(Math.sin(round)).plus(new Spot(0, Math.cos(round),
                0));
    }

    private Slab floor() {
        // into the lining on either side
        final double half = Math.sqrt(tunnel.wide() * tunnel.wide() - tunnel.middle() * tunnel.middle());
        final Spot across = bed.right().getFirst().minus(bed.left().getFirst());
        return new Slab(bed.sideways(half * METRE - Math.hypot(across.across(), across.along()) / 2), tunnel.floor()
                * METRE);
    }

    /** The wall at an end: what is beside its opening to either side, and what is over it. */
    private List<Slab> mouth(final boolean first) {
        final int last = bed.left().size();
        final int from = first ? 0 : last - 2;
        final Strip piece = new Strip(bed.left().subList(from, from + 2), bed.right().subList(from, from + 2));
        final Spot across = bed.right().getFirst().minus(bed.left().getFirst());
        final double beside = tunnel.bored() * METRE - Math.hypot(across.across(), across.along()) / 2;
        final double top = (tunnel.middle() + tunnel.bored()) * METRE;
        final double foot = tunnel.floor() * METRE;
        return List.of(new Slab(piece.leftward(0, beside).raised(top), top + foot), new Slab(piece.rightward(0, beside)
                .raised(top), top + foot), new Slab(piece.raised(top), top - tunnel.mouth().high() * METRE));
    }

    private Stave stave(final List<Spot> line, final int piece, final int stave) {
        final List<List<Spot>> ends = new ArrayList<>();
        for (int place = piece; place < piece + 2; place++) {
            final Spot middle = line.get(place);
            final Spot one = out(place, stave);
            final Spot next = out(place, stave + 1);
            final double in = tunnel.wide() * METRE;
            final double out = tunnel.bored() * METRE;
            ends.add(List.of(middle.plus(one.times(in)), middle.plus(next.times(in)), middle.plus(next.times(out)),
                    middle.plus(one.times(out))));
        }
        return new Stave(ends.getFirst(), ends.getLast());
    }

    @Override
    public Mass solid() {
        final List<Spot> line = line();
        final List<List<Faced>> pieces = new ArrayList<>();
        floor().casts().forEach(some -> pieces.add(new ArrayList<>(some)));
        for (int k = 0; k < pieces.size(); k++) {
            for (int stave = 0; stave < STAVES; stave++) {
                pieces.get(k).add(stave(line, k, stave));
            }
        }
        for (final boolean first : new boolean[] {true, false}) {
            final List<Faced> piece = first ? pieces.getFirst() : pieces.getLast();
            mouth(first).forEach(slab -> slab.casts().forEach(piece::addAll));
        }
        return new Mass(bed, pieces);
    }

    @Override
    public Faces faces() {
        final Cover concrete = new Cover(new Materials.Concrete());
        final List<Sheet> sheets = new ArrayList<>(List.of(floor().over(concrete), floor().under(concrete),
                new Sheet(inside(), concrete), new Sheet(ends(), concrete)));
        for (final boolean first : new boolean[] {true, false}) {
            for (final Slab slab : mouth(first)) {
                sheets.add(slab.sides(concrete));
                sheets.add(slab.under(concrete));
            }
        }
        return new Faces(List.of(), sheets);
    }

    /** Its lining as it is seen from in it, over its floor: round, though its staves are flat. */
    private List<Patch> inside() {
        final List<Spot> line = line();
        final List<Patch> patches = new ArrayList<>();
        for (int k = 0; k + 1 < line.size(); k++) {
            for (int stave = 0; stave < STAVES; stave++) {
                final int next = stave + 1;
                final double high = Math.max(out(k, stave).up(), out(k, next).up()) * tunnel.wide() + tunnel.middle();
                if (high > -tunnel.floor()) {
                    final double in = tunnel.wide() * METRE;
                    patches.add(new Patch(List.of(line.get(k).plus(out(k, stave).times(in)), line.get(k + 1).plus(out(k
                            + 1, stave).times(in)), line.get(k + 1).plus(out(k + 1, next).times(in)), line.get(k).plus(
                                    out(k, next).times(in))), List.of(out(k, stave).times(-1), out(k + 1, stave).times(
                                            -1), out(k + 1, next).times(-1), out(k, next).times(-1))));
                }
            }
        }
        return patches;
    }

    /** Its lining as it is seen from either end: a corner of what it opens into may reach past where that begins. */
    private List<Patch> ends() {
        final List<Spot> line = line();
        final int last = line.size() - 1;
        final List<Patch> patches = new ArrayList<>();
        for (int stave = 0; stave < STAVES; stave++) {
            patches.addAll(new Sheets().patches(stave(line, 0, stave).one(), line.get(0).minus(line.get(1)).unit()));
            patches.addAll(new Sheets().patches(stave(line, last - 1, stave).other(), line.get(last).minus(line.get(last
                    - 1)).unit()));
        }
        return patches;
    }

    @Override
    public Digs dug() {
        return new Digs(List.of()).bored(line(), tunnel.bored() * METRE);
    }

    /** The walls at its ends, where they come out of the land; of what is over it nothing, which lies as it did. */
    @Override
    public Claim takes() {
        final List<Flat> tops = new ArrayList<>();
        for (final boolean first : new boolean[] {true, false}) {
            mouth(first).forEach(slab -> slab.casts().forEach(some -> some.forEach(cast -> tops.add(cast.top()))));
        }
        return new Claim().and(Part.Is.RAISED, tops);
    }
}
