package melons.innocent.core.flying;

import java.util.ArrayList;
import java.util.List;

import melons.innocent.core.air.Blades;
import melons.innocent.core.air.Disc;
import melons.innocent.core.collision.Body;
import melons.innocent.core.free.Bulk;
import melons.innocent.core.free.Feelers;
import melons.innocent.core.free.Spread;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Lump;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;

/**
 * An aircraft's sheet read as this engine goes by it. Its weight is spread through all of it but what is there for its
 * rotors, whose own weight is where they are.
 *
 * @param sheet the sheet
 * @param by    its rotors
 * @param power what they are turned by
 */
public record FromSheet(Sheet sheet, Carried.ByFans by, Power power) {

    private static final double CM = 100;
    /** How much of what a box is hard to turn by about its length such a thing is. */
    private static final double ROUND_ITS_LENGTH = 0.85;
    /** How fast a blade's tip goes as its rotor hovers, about, in metres a second. */
    private static final double TIP = 170;

    /** Refused, of what does not fly by rotors of that sort, or has no power. */
    public FromSheet(final Sheet sheet) {
        if (!(sheet.carried() instanceof Carried.ByFans by)) {
            throw new IllegalArgumentException("it does not fly by rotors that do not tilt");
        }
        this(sheet, by, sheet.power().orElseThrow(() -> new IllegalArgumentException("nothing turns its rotors")));
    }

    /** What the engine goes by of it. */
    public Craft craft() {
        final Spot middle = new Spot(0, sheet.weight().high(), 0);
        final List<Fan> fans = by.fans().stream().map(fan -> from(fan, middle)).toList();
        final Fan one = fans.getFirst();
        final Disc.Lift hovers = new Disc(new Blades(one.reach(), one.blade(), one.pitch()), Craft.AIR).lift(new Spot(0,
                0, 0), one.faces(), TIP / one.reach());
        final Spot least = sheet.least().minus(middle);
        final Spot most = sheet.most().minus(middle);
        return new Craft(sheet.weight().mass(), middle, turning(middle), new Bulk(fills(middle), new Feelers(sheet
                .blocks(), middle).spots()), fans, new Shared(fans, -hovers.wrung() / hovers.lifts()).shares(), by
                        .flown(), power.watts(), -hovers.wrung() * TIP / one.reach() / Math.sqrt(fans.size()) /
                                Math.pow( hovers.lifts(), 1.5), power.drag(), Math.max(least.length(), most.length()));
    }

    private Fan from(final Fan fan, final Spot middle) {
        return new Fan(fan.at().minus(middle), fan.faces(), fan.reach(), fan.blades(), fan.blade(), fan.pitch(),
                fan.way(), fan .mass(), fan.heavy(), fan.wrings());
    }

    private Body fills(final Spot middle) {
        final Spot from = middle.times(CM);
        return new Body(sheet.blocks().stream().map(Block::bounds).map(box -> new Bounds(box.least().minus(from), box
                .most().minus(from))).toList());
    }

    private Spot turning(final Spot middle) {
        final List<Lump> lumps = new ArrayList<>(sheet.weight().lumps());
        for (int k = 0; k < by.fans().size(); k++) {
            lumps.add(new Lump("rotor " + k, by.fans().get(k).mass(), by.fans().get(k).at()));
        }
        final Bounds rest = sheet.blocks().stream().filter(block -> block.sort() != Block.Sort.WING).map(Block::bounds)
                .reduce(Bounds::and).orElseThrow();
        return new Spread(sheet.weight().mass(), lumps, ROUND_ITS_LENGTH).turning(rest.most().minus(rest.least()).times(
                1 / CM), middle);
    }
}
