package melons.innocent.extended.existences;

import com.example.fxsuite.taxonomy.L2;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.extended.existences.DriveParts.Driveline;

/**
 * What a gearbox with gears on shafts, and a dry clutch before it, is made of, among what takes an engine's turning to
 * the wheels ({@link DriveParts}): what closes it in, its clutch, its shafts and its gears.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code GearboxParts.md}.
 * Their tree is the vehicle parts', {@link VehicleParts#tree()}.
 */
public final class GearboxParts {

    private GearboxParts() {
    }

    // GearboxCases: what a gearbox is closed in by, and what its oil lies in
    public record GearboxCases() implements L2<Driveline> { public Driveline parent() { return new Driveline(); } }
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
    public record DryClutches() implements L2<Driveline> { public Driveline parent() { return new Driveline(); } }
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
    public record GearboxShafts() implements L2<Driveline> { public Driveline parent() { return new Driveline(); } }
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
    public record GearboxGears() implements L2<Driveline> { public Driveline parent() { return new Driveline(); } }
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
