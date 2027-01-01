package melons.innocent.core.flying;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import melons.innocent.core.air.Blades;
import melons.innocent.core.air.Disc;
import melons.innocent.core.collision.Body;
import melons.innocent.core.free.Bulk;
import melons.innocent.core.free.Feelers;
import melons.innocent.core.free.Spread;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Blown;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.FanJet;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Fin;
import melons.innocent.core.vehicles.Leg;
import melons.innocent.core.vehicles.Lump;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.wing.Flow;
import melons.innocent.core.wing.Levers;
import melons.innocent.core.wing.Wings;

/**
 * An aircraft's sheet read as this engine goes by it. Its weight is spread through all of it but what is there for its
 * rotors, whose own weight is where they are.
 *
 * @param sheet the sheet
 * @param power what its rotors are turned by
 */
public record FromSheet(Sheet sheet, Power power) {

    private static final double CM = 100;
    private static final double G = 9.81;
    /** How much of what a box is hard to turn by about its length such a thing is. */
    private static final double ROUND_ITS_LENGTH = 0.85;
    /** How much of its weight the legs of what gas holds up are made for. */
    private static final double STANDS = 0.1;
    /** How fast a blade's tip goes as its rotor hovers, about, in metres a second. */
    private static final double TIP = 170;

    /** Refused, of what does not fly by rotors of a sort there is an engine for, or has no power. */
    public FromSheet(final Sheet sheet) {
        this(sheet, sheet.power().orElseThrow(() -> new IllegalArgumentException("nothing turns its rotors")));
    }

    /** What the engine goes by of it. */
    public Craft craft() {
        final Spot middle = new Spot(0, sheet.weight().high(), 0);
        return switch (sheet.carried()) {
            case Carried.ByFans by -> several(by, middle);
            case Carried.ByMainAndTail by -> tilting(by, middle);
            case Carried.ByTandem by -> paired(by, middle);
            case Carried.ByCoaxial by -> stacked(by, middle);
            case Carried.ByRotors by -> swivelled(by, middle);
            case Carried.OnWings by -> winged(by, middle);
            case Carried.ByGas by -> floating(by, middle);
            default -> throw new IllegalArgumentException("it does not fly by anything there is an engine for");
        };
    }

    private Craft several(final Carried.ByFans by, final Spot middle) {
        final List<Fan> fans = by.fans().stream().map(fan -> from(fan, middle)).toList();
        final Fan one = fans.getFirst();
        final Disc.Lift hovers = new Disc(new Blades(one.reach(), one.blade(), one.pitch()), Craft.AIR).lift(new Spot(0,
                0, 0), one.faces(), TIP / one.reach());
        final Spot turning = turning(by.fans(), Set.of(Block.Sort.BODY, Block.Sort.CABIN, Block.Sort.UNDER,
                Block.Sort.LOAD, Block.Sort.RIDER), middle);
        return new Craft(sheet.weight().mass(), middle, turning, bulk(middle), fans, new MovedBy.Speeds(new Shared(fans,
                -hovers.wrung() / hovers.lifts()).shares(), -hovers.wrung() * TIP / one.reach() / Math.sqrt(fans
                        .size()) / Math.pow(hovers.lifts(), 1.5)), by.flown(), new Nimble(0.9, 2, 4.5, 2), power
                                .watts(), power.drag(), reach(middle));
    }

    /** One a hundred times as heavy, its rotor before its body, is brought round more slowly. */
    private Craft tilting(final Carried.ByMainAndTail by, final Spot middle) {
        final Feathered main = from(by.main(), middle);
        final Feathered tail = from(by.tail(), middle);
        return new Craft(sheet.weight().mass(), middle, turning(List.of(by.main().fan(), by.tail().fan()), Set.of(
                Block.Sort.BODY, Block.Sort.CABIN), middle), bulk(rolls(by.legs()), middle), List.of(main.fan(),
                        tail.fan()),
                new MovedBy.Tilting(main, by.hub(), tail, from(by.fins(), middle)), by.flown(), new Nimble(0.4, 1.2,
                        1.9, 1.6), by.fed().limit(), power.drag(), reach(middle),
                sprung(by.legs(), middle));
    }

    /** One twice as heavy again, with a rotor at each end, more slowly still, and turned about slowest of all. */
    private Craft paired(final Carried.ByTandem by, final Spot middle) {
        final Feathered front = from(by.front(), middle);
        final Feathered rear = from(by.rear(), middle);
        return new Craft(sheet.weight().mass(), middle, turning(List.of(by.front().fan(), by.rear().fan()), Set.of(
                Block.Sort.BODY, Block.Sort.CABIN), middle), bulk(rolls(by.legs()), middle), List.of(front.fan(),
                        rear.fan()),
                new MovedBy.Paired(front, rear, by.hub(), from(by.fins(), middle)), by.flown(), new Nimble(0.35, 1.1,
                        1.7, 1.1), by.fed().limit(), power.drag(), reach(middle),
                sprung(by.legs(), middle));
    }

    /** One with nothing far out behind it to swing round, quickly. */
    private Craft stacked(final Carried.ByCoaxial by, final Spot middle) {
        final Feathered upper = from(by.upper(), middle);
        final Feathered lower = from(by.lower(), middle);
        return new Craft(sheet.weight().mass(), middle, turning(List.of(by.upper().fan(), by.lower().fan()), Set.of(
                Block.Sort.BODY, Block.Sort.CABIN), middle), bulk(rolls(by.legs()), middle), List.of(upper.fan(),
                        lower.fan()),
                new MovedBy.Stacked(upper, lower, by.hub(), from(by.fins(), middle), by.rudder()), by.flown(),
                new Nimble(0.55, 1.4, 2.5, 2), by.fed().limit(), power.drag(), reach(middle),
                sprung(by.legs(), middle));
    }

    private Craft winged(final Carried.OnWings by, final Spot middle) {
        final List<Feathered> propellers = by.propellers().stream().map(one -> from(one, middle)).toList();
        final Optional<Blown> blown = by.blown().map(one -> new Blown(from(one.fan(), middle), one.leans(), one.tilts(),
                one.readied()));
        return new Craft(sheet.weight().mass(), middle, turning(turning(by.propellers(), by.blown()), Set.of(Block.Sort
                .BODY, Block.Sort.CABIN), middle), bulk(rolls(by.legs()), middle), turning(propellers, blown), new
                        MovedBy.Winged(new WingsFromSheet(by.wings(), propellers, middle).wings(), propellers,
                                by.speeds(), by.bears(), blown,
                                        by.fed() instanceof FanJet jet ? Optional.of(jet) : Optional.empty()),
                                                by.flown(), new Nimble(0.35,
                                        0.5, 1.6, 1.5), by .fed().limit(), power.drag(), reach(middle),
                                                sprung(by.legs(), middle));
    }

    /** All that turns on it: its propellers, and then the rotor over it, if it has one. */
    private List<Fan> turning(final List<Feathered> propellers, final Optional<Blown> blown) {
        return Stream.concat(propellers.stream().map(Feathered::fan), blown.map(Blown::fan).stream()).toList();
    }

    /** One whose rotors are far out at both its sides, slowest of all to lean. */
    private Craft swivelled(final Carried.ByRotors by, final Spot middle) {
        final Feathered left = from(by.left(), middle);
        final Feathered right = from(by.right(), middle);
        final Wings wings = new WingsFromSheet(by.wings(), List.of(), middle).wings();
        return new Craft(sheet.weight().mass(), middle, turning(List.of(by.left().fan(), by.right().fan()), Set.of(
                Block.Sort.BODY, Block.Sort.CABIN), middle), bulk(rolls(by.legs()), middle), List.of(left.fan(), right
                        .fan()), new MovedBy.Swivelled(left, right, by.pivot().minus(middle), Math.PI / 2, by.tilts(),
                                by.hub(), wings, lifts(wings)), by.flown(), new Nimble(0.35, 1.6, 1.5, 1.1), by.fed()
                                        .limit(), power.drag(), Math.max(reach(middle), right.fan().at().across()
                                                + right.fan().reach()), sprung(by.legs(), middle));
    }

    /** What gas holds up, slowest of all in everything, and with little of its weight on its legs. */
    private Craft floating(final Carried.ByGas by, final Spot middle) {
        final Wings fins = new WingsFromSheet(by.fins(), List.of(), middle).wings();
        final MovedBy.Floating moved = new MovedBy.Floating(new Carried.ByGas(by.bag().from(middle), from(by.left(),
                middle), from(by.right(), middle), from(by.rear(), middle), from(by.aside(), middle), by.up(), by
                        .down(), by.fins(), by.flown(), by.fed(), by.legs()), 0, 0, fins, lifts(fins));
        final List<Fan> fans = moved.propellers().stream().map(Feathered::fan).toList();
        return new Craft(sheet.weight().mass(), middle, turning(Stream.of(by.left(), by.right(), by.rear(), by.aside())
                .map(Feathered::fan).toList(), Set.of(Block.Sort.BODY, Block.Sort.CABIN), middle), bulk(rolls(by
                        .legs()), middle), fans, moved, by.flown(), new Nimble(0.25, 0.35, 0.3, 0.5), by.fed().limit(),
                power.drag(), reach(middle), new LegsFromSheet(by.legs(), STANDS * sheet.weight().mass() * G, middle)
                        .sprung());
    }

    /** How much harder they lift for each radian the air comes at them steeper, for each newton a square metre of its
     * push. */
    private double lifts(final Wings wings) {
        final double steep = 0.05;
        final Levers none = new Levers(0, 0, 0, 0);
        final Spot flat = wings.does(new Flow(new Spot(0, 0, TIP), new Spot(0, 0, 0), Craft.AIR, List.of(), 1), none)
                .pushed();
        final Spot more = wings.does(new Flow(new Spot(0, -TIP * steep, TIP), new Spot(0, 0, 0), Craft.AIR, List.of(),
                1), none).pushed();
        return (more.up() - flat.up()) / steep / (0.5 * Craft.AIR * TIP * TIP);
    }

    private List<Sprung> sprung(final List<Leg> legs, final Spot middle) {
        return legs.isEmpty() ? List.of() : new LegsFromSheet(legs, sheet.weight().mass() * G, middle).sprung();
    }

    /** Its boxes but its wheels', which roll. */
    private List<Block> rolls(final List<Leg> legs) {
        return sheet.blocks().stream().filter(block -> legs.stream().noneMatch(leg -> block.bounds().overlaps(new
                Bounds(leg.at().times(CM), leg.at().times(CM))))).toList();
    }

    private List<Fin> from(final List<Fin> fins, final Spot middle) {
        return fins.stream().map(fin -> new Fin(fin.at().minus(middle), fin.faces(), fin.area())).toList();
    }

    private double reach(final Spot middle) {
        return Math.max(sheet.least().minus(middle).length(), sheet.most().minus(middle).length());
    }

    private Feathered from(final Feathered rotor, final Spot middle) {
        return new Feathered(from(rotor.fan(), middle), rotor.most(), rotor.turns());
    }

    private Fan from(final Fan fan, final Spot middle) {
        return new Fan(fan.at().minus(middle), fan.faces(), fan.reach(), fan.blades(), fan.blade(), fan.pitch(),
                fan.way(), fan.mass(), fan.heavy(), fan.wrings());
    }

    private Bulk bulk(final Spot middle) {
        return bulk(sheet.blocks(), middle);
    }

    private Bulk bulk(final List<Block> blocks, final Spot middle) {
        final Spot from = middle.times(CM);
        return new Bulk(new Body(blocks.stream().map(Block::bounds).map(box -> new Bounds(box.least().minus(
                from), box.most().minus(from))).toList()), new Feelers(blocks, middle).spots());
    }

    /** Its weight but its rotors' and its lumps' is in the boxes of those {@code sorts}. */
    private Spot turning(final List<Fan> fans, final Set<Block.Sort> sorts, final Spot middle) {
        final List<Lump> lumps = new ArrayList<>(sheet.weight().lumps());
        for (int k = 0; k < fans.size(); k++) {
            lumps.add(new Lump("rotor " + k, fans.get(k).mass(), fans.get(k).at()));
        }
        final Bounds rest = sheet.blocks().stream().filter(block -> sorts.contains(block.sort())).map(Block::bounds)
                .reduce(Bounds::and).orElseThrow();
        return new Spread(sheet.weight().mass(), lumps, ROUND_ITS_LENGTH).turning(rest.most().minus(rest.least()).times(
                1 / CM), middle);
    }
}
