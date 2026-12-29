package melons.innocent.grounds.roads;

import com.example.fxsuite.texture.materials.Materials;

import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Sheet;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.works.under.Sheets;
import melons.innocent.grounds.works.under.Slab;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.sections.dressing.Edging;
import melons.innocent.road.sections.dressing.Guard;
import melons.innocent.road.sections.dressing.Kerb;
import melons.innocent.road.spec.CarrierType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * A part of a section with all that its specification says it has: its pavement, its kerbs, what stands beyond those,
 * and its lines. Nothing is chosen here.
 *
 * @param top      its pavement's top, in the part's own frame
 * @param dressing what it has besides
 * @param on       what carries it
 * @param surfaced what its pavement is of, and how thick that is
 * @param begins   how far along the section it begins
 */
record Dressed(Breadth top, Dressing dressing, CarrierType on, Surfacing surfaced, double begins) {

    /** How thick its pavement is, in centimetres. */
    private double thick() {
        return surfaced.thick();
    }

    private Edging edging(final boolean right) {
        return right ? dressing.right() : dressing.left();
    }

    /** How wide its kerb is on that side; nothing, where there is none. */
    double kerb(final boolean right) {
        return edging(right).kerb().map(Kerb::wide).orElse(0.0);
    }

    private List<Slab> kerbs() {
        final List<Slab> kerbs = new ArrayList<>();
        for (final boolean right : new boolean[] {false, true}) {
            final Strip by = top.beside(right);
            edging(right).kerb().ifPresent(kerb -> kerbs.add(new Slab((right ? by.rightward(0, kerb.wide()) : by
                    .leftward(0, kerb.wide())).raised(kerb.high()), kerb.high() + thick())));
        }
        return kerbs;
    }

    private List<Guarding> guards() {
        final List<Guarding> guards = new ArrayList<>();
        for (final boolean right : new boolean[] {false, true}) {
            final Strip by = top.beside(right);
            switch (edging(right).guard().on(on)) {
                case Guard.Nothing nothing -> { }
                case Guard.Rail rail -> guards.add(new Railing(rail, by, right, kerb(right), thick(), begins));
                case Guard.Concrete concrete -> guards.add(new Parapet(concrete, new Beside(by, right, kerb(right)),
                        thick()));
                case Guard.Fenced fenced -> {
                    final Beside square = new Beside(by, right, kerb(right), true);
                    guards.addAll(List.of(new Walling(fenced, square, thick()), new Fencing(fenced, square, begins)));
                }
            }
        }
        return guards;
    }

    /** Its pavement, a slab to each strip of it. */
    private List<Slab> pavement() {
        final List<Strip> under = top.under(thick());
        return IntStream.range(0, under.size()).mapToObj(k -> new Slab(top.each().get(k), under.get(k))).toList();
    }

    /** The underside of it all, kerbs and all: one strip, whatever is over it. */
    Strip underside() {
        return new Strip(top.beside(false).leftward(0, kerb(false)).left(), top.beside(true).rightward(0, kerb(true))
                .right()).raised(-thick());
    }

    /**
     * All of it as it is met: what is gone on, its top {@code curving} where that is told and else in flat pieces, and,
     * along that, its barriers, which are run into.
     */
    Mass solid(final Optional<Curving> curving) {
        final Strip along = top.beside(false);
        final List<List<Cast>> paved = together(pavement());
        final List<List<Cast>> beside = together(kerbs());
        Mass mass = curving.map(curved -> new Mass(along, paved, beside, curved)).orElseGet(() -> new Mass(along,
                IntStream.range(0, paved.size()).mapToObj(k -> Stream.concat(paved.get(k).stream(), beside.get(k)
                        .stream()).toList()).toList()));
        for (final Guarding guard : guards()) {
            mass = mass.barred(new Mass(top.beside(false), guard.casts()));
        }
        return mass;
    }

    /** The pieces of them all, those that are beside each other together: as many as it is told in, or none in each. */
    private List<List<Cast>> together(final List<Slab> slabs) {
        final List<List<Cast>> casts = new ArrayList<>();
        for (int k = 0; k + 1 < top.beside(false).left().size(); k++) {
            casts.add(new ArrayList<>());
        }
        for (final Slab slab : slabs) {
            final List<List<Cast>> each = slab.casts();
            for (int k = 0; k < casts.size(); k++) {
                casts.get(k).addAll(each.get(k));
            }
        }
        return casts;
    }

    List<Sheet> faces(final List<Ruling.Line> lines) {
        final Cover concrete = new Cover(new Materials.Concrete());
        final List<Sheet> sheets = new ArrayList<>(List.of(new Sheets().of(top.flats(), new Cover(surfaced
                .top())), new Slab(top.whole(), thick()).sides(new Cover(surfaced.sides()))));
        for (final Slab kerb : kerbs()) {
            sheets.add(kerb.over(concrete));
            sheets.add(kerb.sides(concrete));
        }
        guards().forEach(guard -> sheets.add(guard.faces()));
        sheets.addAll(new Painted(top.flats(), lines, dressing.marks().across().stream().map(one -> new Chequered(
                top.whole(), one, begins, top.places().getLast())).toList(), begins).sheets());
        return sheets;
    }
}
