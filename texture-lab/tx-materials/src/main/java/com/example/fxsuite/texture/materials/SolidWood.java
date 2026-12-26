package com.example.fxsuite.texture.materials;

import com.example.fxsuite.vulkan.term.Blurred;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Scatter;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Term;
import com.example.fxsuite.vulkan.term.Turns;

import java.util.List;

/**
 * Wood as what fills a log: one function of a place in the log, which every face of every piece cut from it shows as
 * the cut meets it. A point says where it is in its log (as a {@code Cut} lays a board's points out): first how far
 * along the log, then across it two ways, the pith running near where those two are nothing. So a face that runs
 * along the rings shows arches, one that crosses them close stripes, and an end the rings themselves, and the three
 * agree along a piece's edges, being one thing.
 *
 * <p>Rings are a year each, no two as wide, and not quite round; each has paler early wood and darker late wood. In
 * the early wood are the pores, dots on an end and dashes along the grain; out from the pith run the rays, thin
 * sheets that show as flecks where a face lies along them. The outermost wood is the paler sapwood. Each fades to
 * what it averages to as a pixel comes to cover it.
 */
public record SolidWood(Species species, Felled tree) {

    /** How much more a tree of the deepest colour is of its late wood's colour, all over. */
    private static final double DEEPENS = 0.3;
    /** How tall a ray is along the grain and how long out from the pith, in centimetres; and how thin, of its turn. */
    private static final double RAY_TALL = 3.2;
    private static final double RAY_LONG = 3.5;
    private static final double RAY_THIN = 0.11;

    /** Its surface, bare. */
    public Surface surface() {
        final Seen seen = new Seen();
        final Real covers = seen.covers();
        final Point at = seen.at();
        final Real along = at.across();
        final Real one = at.up().less(swung(along, tree.wanders(), tree.phase()).times(tree.astray()));
        final Real other = at.along().less(swung(along, tree.wanders() * 1.37, tree.phase() * 2)
                .times(tree.astray() * 0.7));
        final Real out = one.times(one).plus(other.times(other)).plus(new Real(1e-4)).root();
        final Real round = one.angle(other);
        final Real years = years(out, round, along);
        final Real rate = new Real(1 / species.ring());
        // a pixel reaches so far out from the pith, so far round it, and so far across the grain in all
        final Point spreads = seen.spreads();
        final Real outward = sized(one.over(out)).times(spreads.up()).plus(sized(other.over(out))
                .times(spreads.along()));
        final Real around = sized(other.over(out)).times(spreads.up()).plus(sized(one.over(out))
                .times(spreads.along()));
        final Real across = spreads.up().plus(spreads.along());
        return new Surface(species.early().mixed(species.dark(), new Real(tree.deep() * DEEPENS)),
                List.of(spells(years), late(years, rate, outward), rays(out, round, along, around),
                        pores(years, rate, one, other, along, outward, across), sapwood(out)),
                new Colour("#fff1d6"), 28);
    }

    /** A number's size, whichever way it goes. */
    private Real sized(final Real number) {
        return number.times(number).root();
    }

    /** Spells of years, a dozen or so together, when the tree laid down darker wood. */
    private Term spells(final Real years) {
        return new Term("spells", species.dark(), years.times(0.19).plus(new Real(tree.phase())).sine()
                .plus(years.times(0.071).plus(new Real(tree.phase() * 5)).sine()).times(0.5).plus(new Real(0.35))
                .held(0, 1).times(0.3), species.ring() * 6);
    }

    private Real swung(final Real along, final double over, final double from) {
        return along.over(over).plus(new Real(from)).sine();
    }

    /** How many years out from the pith a point is: rings not quite round, and no two years as wide. */
    private Real years(final Real out, final Real round, final Real along) {
        final Real uneven = new Real(1).plus(round.times(3).plus(new Real(tree.phase())).sine().times(0.045))
                .plus(round.times(5).plus(along.over(61)).sine().times(0.02));
        final Real even = out.times(uneven).over(species.ring());
        return even.plus(even.times(0.9).plus(new Real(tree.phase())).sine().times(0.3))
                .plus(even.times(0.37).plus(new Real(tree.phase() * 3)).sine().times(0.25));
    }

    /** The late wood: the last of each year, darkest at its very end, some years darker than others. */
    private Term late(final Real years, final Real rate, final Real covers) {
        final Real band = new Turns(years.plus(new Real(species.late())), rate).pulse(species.late(), covers);
        final Real edge = new Turns(years.plus(new Real(species.late() * 0.4)), rate)
                .pulse(species.late() * 0.4, covers);
        final Real year = new Scatter(years.floored(), new Real(0), 11, species.ring()).settling(covers);
        return new Term("late wood", species.dark(), band.times(0.5).plus(edge.times(0.5))
                .times(year.times(0.6).plus(new Real(0.6))).held(0, 1), species.ring() * species.late() * 0.4);
    }

    /** The pores: in the first of each year, a dot across the grain and a dash along it. */
    private Term pores(final Real years, final Real rate, final Real one, final Real other, final Real along,
                       final Real outward, final Real covers) {
        final double apart = species.pore();
        final Real across = one.over(apart);
        final Real up = other.over(apart);
        final Real run = along.over(species.poreLong())
                .plus(new Scatter(across.floored(), up.floored(), 21, apart).number()).floored();
        final Real some = new Scatter(across.floored().plus(run.times(57)), up.floored().plus(run.times(113)), 22,
                apart).some(species.pored(), covers);
        final Real offOne = across.part().less(new Real(0.5));
        final Real offOther = up.part().less(new Real(0.5));
        final Real within = new Real(1).less(offOne.times(offOne).plus(offOther.times(offOther))
                .past(new Real(0.16))).mixed(new Real(0.5), new Blurred(covers, apart).share());
        final Real early = new Turns(years, rate).pulse(0.3, outward);
        return new Term("pores", species.pores(), early.times(some).times(within).times(0.85), apart * 0.8);
    }

    /**
     * The rays: thin sheets out from the pith. Each is a lens along the grain, thickest at its middle and coming to
     * a point at each end, no two as tall or as thick; it swells and thins as it goes outward, and wavers a little,
     * so where a face lies along one it shows as a wavering ribbon and not as a band.
     */
    private Term rays(final Real out, final Real round, final Real along, final Real covers) {
        final double turn = species.rays() / (2 * Math.PI);
        final Real counted = round.times(turn).plus(along.over(5.3).plus(out.over(2.1)).sine().times(0.3));
        final Real which = counted.floored();
        final Real run = along.over(RAY_TALL).plus(new Scatter(which, new Real(0), 31, 0.1).number().times(7));
        final Real lens = run.part().times(new Real(1).less(run.part())).times(4);
        final Scatter each = new Scatter(which.plus(run.floored().times(57)), run.floored().times(113), 33, 0.1);
        final Real outward = out.over(RAY_LONG).times(6.28).plus(each.number().times(6.28)).sine().times(0.5)
                .plus(new Real(0.5));
        final Real half = lens.times(outward).times(each.number().times(0.7).plus(new Real(0.3)))
                .times(each.number().past(new Real(1 - species.rayed()))).times(RAY_THIN / 2);
        final Real off = sized(counted.part().less(new Real(0.5)));
        final Real soft = covers.times(new Real(turn).over(out.most(new Real(1)))).times(0.5)
                .plus(new Real(0.012));
        final Real shown = half.less(off).over(soft).plus(new Real(0.5)).held(0, 1);
        final double even = species.rayed() * RAY_THIN * 0.65 * 0.5 * 0.65;
        return new Term("rays", species.ray(), shown.mixed(new Real(even), new Blurred(covers, 0.3).share())
                .times(0.6), 0.06);
    }

    /** The sapwood: the outermost wood, paler. */
    private Term sapwood(final Real out) {
        return new Term("sapwood", species.sap(), out.less(new Real(tree.girth() - tree.sapwood())).over(5)
                .held(0, 1).times(0.45), 2);
    }
}
