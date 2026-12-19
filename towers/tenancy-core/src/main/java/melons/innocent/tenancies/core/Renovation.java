package melons.innocent.tenancies.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.shophouses.core.Signs;

import java.util.ArrayList;
import java.util.List;

/**
 * A tenancy's fit-out, worked out as renovation is, from its room, what it may not touch and what it is to have, all
 * in its own frame and nothing else: a floor of its own at each of its levels over the lowest, cut round whatever it
 * may not touch and left open over its stair; its stair; its front and its board; a partition along each side the
 * building leaves open; and what its fit-out puts in. And the check of it by geometry alone, in words: nothing it
 * builds lies outside its room, runs into what it may not touch or into another thing it builds, and its way in, where
 * it has one, is wide enough to go through.
 */
public record Renovation(Room room, Kept kept, Levels levels, Front front, Stair stair, Signs.Board sign,
                         Fitout fitout) {

    /** How thick a floor the tenancy builds is, under its top. */
    static final double SLAB = 20;
    /** How wide a way in is at the least. */
    private static final double WAY = 110;

    /** Every piece it builds, by name. */
    List<Work> works() {
        final List<Work> all = new ArrayList<>(floors());
        if (stair instanceof Stair.Straight straight) {
            all.addAll(new Flights(straight, levels).works());
        }
        final Fronting fronting = new Fronting(room, levels, front, sign);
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

    /** How its faces are laid out: every piece it builds, and the name on its board. */
    public Faces faces() {
        return new Faces(works().stream().map(Work::panel).toList(), new Fronting(room, levels, front, sign)
                .sheets());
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
        final List<Work> works = works();
        for (int one = 0; one < works.size(); one++) {
            final Work work = works.get(one);
            final Bounds at = work.panel().box();
            if (!cut.within(at, room.box())) {
                problems.add("the " + work.name() + " lies outside its room");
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
