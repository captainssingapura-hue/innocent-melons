package melons.innocent.powertrain.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Gearbox parts: the kinds of part a gearbox behind an engine is made of, from what it is bolted to that by to the
 * flange of its last shaft. An automatic, which is seen whole, with what joins it to the engine through oil; and what
 * one with gears on shafts, and a dry clutch before it, is made of: what closes it in, its clutch, its shafts and its
 * gears. A motorcycle's, in the crankcase with its engine, is among that one's drives ({@link Transmission}).
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code GearboxParts.md}.
 */
public record GearboxParts() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("gearbox parts", new GearboxPart(), List.of(
                new AutomaticGearbox(), new TorqueConverter(), new ClutchHousing(), new GearboxCase(),
                new RangeCase(), new GearboxOilPan(), new PowerTakeOffCover(), new ClutchDisc(),
                new ClutchPressurePlate(), new ClutchRelease(), new InputShaft(), new LayShaft(), new MainShaft(),
                new OutputShaft(), new OutputFlange(), new ShaftBearing(), new ShaftGear(), new ReverseIdlerGear(),
                new ShiftSleeve(), new SunGear(), new PlanetGear(), new RingGear(), new ShiftControl()),
                Meanings.INSTANCE.beside(GearboxParts.class));
    }

    /** What a gearbox needs, any of it. */
    public record GearboxPart() implements L0 {
    }

    // Automatics: what changes gear by itself, turned through oil
    public record Automatics() implements L1<GearboxPart> { public GearboxPart parent() { return new GearboxPart(); } }
    public record AutomaticGearbox() implements Leaf<Automatics> {
        public Automatics parent() { return new Automatics(); }
    }
    public record TorqueConverter() implements Leaf<Automatics> {
        public Automatics parent() { return new Automatics(); }
    }

    // GearboxCases: what a gearbox is closed in by, and what its oil lies in
    public record GearboxCases() implements L1<GearboxPart> {
        public GearboxPart parent() { return new GearboxPart(); }
    }
    public record ClutchHousing() implements Leaf<GearboxCases> {
        public GearboxCases parent() { return new GearboxCases(); }
    }
    public record GearboxCase() implements Leaf<GearboxCases> {
        public GearboxCases parent() { return new GearboxCases(); }
    }
    public record RangeCase() implements Leaf<GearboxCases> {
        public GearboxCases parent() { return new GearboxCases(); }
    }
    public record GearboxOilPan() implements Leaf<GearboxCases> {
        public GearboxCases parent() { return new GearboxCases(); }
    }
    public record PowerTakeOffCover() implements Leaf<GearboxCases> {
        public GearboxCases parent() { return new GearboxCases(); }
    }

    // DryClutches: what lets an engine turn without the gearbox, by friction, dry
    public record DryClutches() implements L1<GearboxPart> {
        public GearboxPart parent() { return new GearboxPart(); }
    }
    public record ClutchDisc() implements Leaf<DryClutches> {
        public DryClutches parent() { return new DryClutches(); }
    }
    public record ClutchPressurePlate() implements Leaf<DryClutches> {
        public DryClutches parent() { return new DryClutches(); }
    }
    public record ClutchRelease() implements Leaf<DryClutches> {
        public DryClutches parent() { return new DryClutches(); }
    }

    // GearboxShafts: what the gears are on, what carries them and what the last one ends in
    public record GearboxShafts() implements L1<GearboxPart> {
        public GearboxPart parent() { return new GearboxPart(); }
    }
    public record InputShaft() implements Leaf<GearboxShafts> {
        public GearboxShafts parent() { return new GearboxShafts(); }
    }
    public record LayShaft() implements Leaf<GearboxShafts> {
        public GearboxShafts parent() { return new GearboxShafts(); }
    }
    public record MainShaft() implements Leaf<GearboxShafts> {
        public GearboxShafts parent() { return new GearboxShafts(); }
    }
    public record OutputShaft() implements Leaf<GearboxShafts> {
        public GearboxShafts parent() { return new GearboxShafts(); }
    }
    public record OutputFlange() implements Leaf<GearboxShafts> {
        public GearboxShafts parent() { return new GearboxShafts(); }
    }
    public record ShaftBearing() implements Leaf<GearboxShafts> {
        public GearboxShafts parent() { return new GearboxShafts(); }
    }

    // GearboxGears: the gears themselves, and what chooses among them
    public record GearboxGears() implements L1<GearboxPart> {
        public GearboxPart parent() { return new GearboxPart(); }
    }
    public record ShaftGear() implements Leaf<GearboxGears> {
        public GearboxGears parent() { return new GearboxGears(); }
    }
    public record ReverseIdlerGear() implements Leaf<GearboxGears> {
        public GearboxGears parent() { return new GearboxGears(); }
    }
    public record ShiftSleeve() implements Leaf<GearboxGears> {
        public GearboxGears parent() { return new GearboxGears(); }
    }
    public record SunGear() implements Leaf<GearboxGears> {
        public GearboxGears parent() { return new GearboxGears(); }
    }
    public record PlanetGear() implements Leaf<GearboxGears> {
        public GearboxGears parent() { return new GearboxGears(); }
    }
    public record RingGear() implements Leaf<GearboxGears> {
        public GearboxGears parent() { return new GearboxGears(); }
    }
    public record ShiftControl() implements Leaf<GearboxGears> {
        public GearboxGears parent() { return new GearboxGears(); }
    }
}
