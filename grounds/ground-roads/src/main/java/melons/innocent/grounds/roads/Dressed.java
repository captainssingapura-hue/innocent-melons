package melons.innocent.grounds.roads;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Sheet;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Strip;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.sections.dressing.Edging;
import melons.innocent.road.sections.dressing.Guard;
import melons.innocent.road.sections.dressing.Kerb;
import melons.innocent.road.spec.CarrierType;

import java.util.ArrayList;
import java.util.List;

/**
 * A part of a section with all that its specification says it has: its pavement, its kerbs, what stands beyond those,
 * and its lines. Nothing is chosen here.
 *
 * @param top      its pavement's top, in the part's own frame
 * @param dressing what it has besides
 * @param on       what carries it
 * @param thick    how thick its pavement is, in centimetres
 * @param begins   how far along the section it begins
 */
record Dressed(Strip top, Dressing dressing, CarrierType on, double thick, double begins) {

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
            edging(right).kerb().ifPresent(kerb -> kerbs.add(new Slab((right ? top.rightward(0, kerb.wide()) : top
                    .leftward(0, kerb.wide())).raised(kerb.high()), kerb.high() + thick)));
        }
        return kerbs;
    }

    private List<Railing> railings() {
        final List<Railing> railings = new ArrayList<>();
        for (final boolean right : new boolean[] {false, true}) {
            switch (edging(right).guard().on(on)) {
                case Guard.Nothing nothing -> { }
                case Guard.Rail rail -> railings.add(new Railing(rail, top, right, kerb(right), thick, begins));
                case Guard.Concrete concrete -> throw new UnsupportedOperationException("no concrete barrier is built"
                        + " along a section yet: there is no deck for one to stand on");
            }
        }
        return railings;
    }

    Mass solid() {
        final List<List<Cast>> casts = new ArrayList<>();
        new Slab(top, thick).casts().forEach(some -> casts.add(new ArrayList<>(some)));
        final List<List<List<Cast>>> more = new ArrayList<>(kerbs().stream().map(Slab::casts).toList());
        railings().forEach(railing -> more.add(railing.casts()));
        for (final List<List<Cast>> one : more) {
            for (int k = 0; k < casts.size(); k++) {
                casts.get(k).addAll(one.get(k));
            }
        }
        return new Mass(top, casts);
    }

    List<Sheet> faces(final Lanes lanes) {
        final Cover concrete = new Cover(new Materials.Concrete());
        final Slab pavement = new Slab(top, thick);
        final List<Sheet> sheets = new ArrayList<>(List.of(pavement.over(new Cover(new Materials.Asphalt())), pavement
                .sides(concrete)));
        for (final Slab kerb : kerbs()) {
            sheets.add(kerb.over(concrete));
            sheets.add(kerb.sides(concrete));
        }
        railings().forEach(railing -> sheets.add(railing.faces(new Cover(new Materials.Steel()))));
        sheets.addAll(new Painted(top, lanes, dressing.marks(), begins).sheets());
        return sheets;
    }
}
