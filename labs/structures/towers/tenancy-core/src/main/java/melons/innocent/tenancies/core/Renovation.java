package melons.innocent.tenancies.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.signs.lettering.Glyphs;

import java.util.ArrayList;
import java.util.List;

/**
 * A tenancy's fit-out, worked out as renovation is, from its room, what it may not touch and what it is to have, all
 * in its own frame and nothing else: a floor of its own at each of its levels over the lowest, cut round whatever it
 * may not touch and left open over its stair; its stair; its front and its signage; a partition along each side the
 * building leaves open; and what its fit-out puts in. And the check of it by geometry alone, in words: nothing it
 * builds lies outside its room, but that its sign may stand before its front as far as its style, or a front kept,
 * says; nothing runs
 * into what it may not touch or into another thing it builds; and its way in, where it has one, is wide enough to go
 * through.
 */
public record Renovation(Room room, Kept kept, Levels levels, Front front, Stair stair, Signage sign,
                         Fitout fitout) {

    /** How thick a floor the tenancy builds is, under its top. */
    static final double SLAB = 20;
    /** How wide a way in is at the least. */
    private static final double WAY = 110;

    /** Every piece it builds, by name: none, where its front is the building's own, kept with all the building has. */
    List<Work> works() {
        if (front instanceof Front.Kept) {
            return List.of();
        }
        final List<Work> all = new ArrayList<>(floors());
        if (stair instanceof Stair.Straight straight) {
            all.addAll(new Flights(straight, levels).works());
        }
        final Fronting fronting = new Fronting(room, levels, front, sign, new Glyphs());
        all.addAll(fronting.works());
        all.addAll(new Sides(room, kept, levels, fronting.deep()).works());
        all.addAll(new Furnishing(fitout).works());
        return all;
    }

    /** Its own floor at each level over the lowest, cut round what it may not touch and over its stair. */
    private List<Work> floors() {
        final List<Work> all = new ArrayList<>();
        final Bounds box = room.box();
        for (int level = 1; level < levels.tops().size(); level++) {
            final double top = levels.tops().get(level);
            final List<Bounds> holes = new ArrayList<>(kept.all());
            if (stair instanceof Stair.Straight straight) {
                holes.add(new Flights(straight, levels).hole(level - 1));
            }
            final List<Bounds> pieces = new Cut().without(new Bounds(new Spot(box.least().across(), top - SLAB,
                    box.least().along()), new Spot(box.most().across(), top, box.most().along())), holes);
            for (int piece = 0; piece < pieces.size(); piece++) {
                all.add(new Work("floor " + (level + 1) + " piece " + (piece + 1), new Panel(pieces.get(piece),
                        new Cover(new Materials.Concrete()))));
            }
        }
        return all;
    }

    /**
     * How its faces are laid out: every piece it builds and the pieces of its sign that are met, and what of its sign
     * is drawn only, its lettering among it.
     */
    public Faces faces() {
        return faces(new Glyphs());
    }

    /**
     * As {@link #faces()}, its lettering taken from {@code glyphs}, which keeps each character it has worked out, so
     * many tenancies' signs made together work each out once.
     */
    public Faces faces(final Glyphs glyphs) {
        final Fronting fronting = new Fronting(room, levels, front, sign, glyphs);
        final List<Panel> panels = new ArrayList<>(works().stream().map(Work::panel).toList());
        fronting.signed().forEach(piece -> panels.add(piece.panel()));
        return new Faces(panels, fronting.sheets());
    }

    /** The pieces of its sign that are met, which stand before its front: a projecting sign's, or none. */
    List<Work> signed() {
        return new Fronting(room, levels, front, sign, new Glyphs()).signed();
    }

    /** What is wrong with it, in words: nothing, where it may be built as it is said. */
    public List<String> problems() {
        final List<String> problems = new ArrayList<>();
        if (front.way() > 0 && front.way() < WAY) {
            problems.add("its way in is " + front.way() + " cm wide, and a way in is " + WAY + " cm wide at least");
        }
        if (stair instanceof Stair.Straight && levels.tops().size() < 2) {
            problems.add("it has a stair and only one floor");
        }
        final Cut cut = new Cut();
        final List<Work> works = new ArrayList<>(works());
        final int fitted = works.size();
        works.addAll(signed());
        final Bounds proudly = new Bounds(new Spot(room.box().least().across(), room.box().least().up(),
                room.box().least().along() - Math.max(sign.proud(), front.proud())), room.box().most());
        for (int one = 0; one < works.size(); one++) {
            final Work work = works.get(one);
            final Bounds at = work.panel().box();
            if (!cut.within(at, one < fitted ? room.box() : proudly)) {
                problems.add("the " + work.name() + (one < fitted ? " lies outside its room"
                        : " stands further before its front than its sign may"));
            }
            for (int other = 0; other < kept.all().size(); other++) {
                if (cut.into(at, kept.all().get(other))) {
                    problems.add("the " + work.name() + " runs into what it may not touch, the kept box "
                            + (other + 1));
                }
            }
            for (int later = one + 1; later < works.size(); later++) {
                if (cut.into(at, works.get(later).panel().box())) {
                    problems.add("the " + work.name() + " runs into the " + works.get(later).name());
                }
            }
        }
        return problems;
    }
}
