package melons.innocent.powertrain.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.L2;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Engine parts: the kinds of part an engine needs, by what each does in it. The blocks the cylinders are bored in and
 * the crank is carried by; the cranks, what turns and what goes up and down; the heads and what works the valves in
 * them; the covers; the electrics; the drives, from the crank to the cams and, in a motorcycle, on through its primary
 * drive, its clutch and its gearbox, each a group of its own ({@link Transmission}); the fluids, its oil, its water, its
 * air, its fuel and its burnt gas ({@link AirAndFuel}); and what the belt on its front turns ({@link AccessoryParts}).
 *
 * <p>A part is one kind whatever engine it is in, and is made to that engine's figures: a car's piston and a truck's
 * are both a {@link Piston}. Only where one cannot be made so is there a second kind, called after what is different in
 * it or what it is for, {@link InlineBlockForDiesel}, never after a vehicle; and the two are then under one branch,
 * {@link InlineBlocks}, so to ask for that is to ask for either.
 *
 * <p>Only the kinds the engines need are here, made so far or wanted next. Each node is a record, its parent in its
 * type; what each means is beside this class, in {@code EngineParts.md}.
 */
public record EngineParts() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("engine parts", new EnginePart(), List.of(
                new InlineBlock(), new InlineBlockForDiesel(), new VeeBlock(), new BoxerBlock(),
                new TwinCrankcase(), new CylinderBarrel(), new CylinderLiner(), new MainBearingCap(),
                new Crankshaft(), new SplitPinCrankshaft(), new BearingShells(), new ConnectingRod(), new RodCap(),
                new Piston(), new PistonRing(), new GudgeonPin(), new PrimaryBalancer(), new SecondaryBalancer(),
                new Flywheel(), new StarterRing(), new CrankDamper(),
                new CylinderHead(), new TwinCamHead(), new WedgeHead(), new CylinderHeadForDiesel(), new HeadGasket(),
                new HeadBolt(), new CamTower(), new CamshaftHousing(), new CamshaftCap(), new Camshaft(),
                new BlockCamshaft(), new CamPhaser(), new Valve(), new SodiumValve(), new ValveSeat(),
                new ValveGuide(), new ValveSpring(), new ValveBridge(), new HydraulicTappet(), new RollerLifter(),
                new Pushrod(), new RockerArm(), new RockerArmForEngineBrake(), new RockerShaft(), new RockerSpacer(),
                new AdjustingScrew(), new BridgePin(), new EngineBrakePiston(), new EngineBrakeSpring(),
                new EngineBrakeSpringBar(), new EngineBrakeSolenoid(),
                new HeadCover(), new CamCover(), new TimingCover(), new TimingCoverForGears(), new TrimCover(),
                new ClutchCover(), new AlternatorCover(), new FrontCover(), new FlywheelHousing(),
                new CoilPack(), new SparkPlug(), new Alternator(), new StarterMotor(),
                new TimingChain(), new CamChain(), new ChainGuide(), new ChainTensioner(),
                new TimingGear(), new IdlerGear(), new AccessoryGear(), new IdlerShaft(), new GearPlate(),
                new Transmission.ScissorGear(), new Transmission.ClutchGear(),
                new Transmission.ClutchBasket(), new Transmission.ClutchHub(), new Transmission.FrictionPlate(),
                new Transmission.SteelPlate(), new Transmission.PressurePlate(), new Transmission.ClutchSpring(),
                new Transmission.SlipperRamp(),
                new Transmission.Mainshaft(), new Transmission.Countershaft(), new Transmission.FixedGear(),
                new Transmission.FreeGear(), new Transmission.SlidingGear(), new Transmission.ShiftDrum(),
                new Transmission.ShiftFork(), new Transmission.ShiftShaft(), new Transmission.OutputPulley(),
                new OilSump(), new OilPump(), new OilCooler(), new WaterPump(), new InletManifold(),
                new InletManifoldForInline(), new FuelPump(), new AirCompressor(), new ThermostatHousing(),
                new AirAndFuel.TurbineHousing(), new AirAndFuel.TurbineWheel(), new AirAndFuel.BearingHousing(),
                new AirAndFuel.CompressorCover(), new AirAndFuel.CompressorWheel(), new AirAndFuel.FuelInjector(),
                new AirAndFuel.FuelConnector(), new AirAndFuel.FuelRail(), new AirAndFuel.FuelPipe(),
                new AirAndFuel.GasCooler(), new AirAndFuel.WaterManifold(), new AirAndFuel.CoolerStrap(),
                new AirAndFuel.GasValvePipe(), new AirAndFuel.GasCrossover(), new AirAndFuel.GasVenturi(),
                new AirAndFuel.GasMixerPipe(), new AirAndFuel.PipeBand(), new AirAndFuel.ConnectingTube(),
                new AirAndFuel.ConnectingHose(), new AirAndFuel.HoseClamp(),
                new AirAndFuel.ExhaustManifold(), new AirAndFuel.ExhaustManifoldForTurbocharger(),
                new AccessoryParts.AccessoryBelt(), new AccessoryParts.CrankPulley(),
                new AccessoryParts.AccessoryPulley(), new AccessoryParts.IdlerPulley(),
                new AccessoryParts.BeltTensioner(), new AccessoryParts.BeltAlternator(),
                new AccessoryParts.ClimateCompressor(), new AccessoryParts.PowerSteeringPump(),
                new AccessoryParts.FanHub(), new AccessoryParts.AccessoryBracket()),
                Stream.of(EngineParts.class, Transmission.class, AirAndFuel.class, AccessoryParts.class)
                        .map(Meanings.INSTANCE::beside)
                        .collect(LinkedHashMap<String, String>::new, Map::putAll, Map::putAll));
    }

    /** The root: a part of an engine. */
    public record EnginePart() implements L0 {
    }

    // Blocks: what the cylinders are bored in and the crank is carried by
    public record Blocks() implements L1<EnginePart> { public EnginePart parent() { return new EnginePart(); } }
    public record InlineBlocks() implements L2<Blocks> { public Blocks parent() { return new Blocks(); } }
    public record InlineBlock() implements Leaf<InlineBlocks> {
        public InlineBlocks parent() { return new InlineBlocks(); }
    }
    public record InlineBlockForDiesel() implements Leaf<InlineBlocks> {
        public InlineBlocks parent() { return new InlineBlocks(); }
    }
    public record VeeBlock() implements Leaf<Blocks> { public Blocks parent() { return new Blocks(); } }
    public record BoxerBlock() implements Leaf<Blocks> { public Blocks parent() { return new Blocks(); } }
    public record TwinCrankcase() implements Leaf<Blocks> { public Blocks parent() { return new Blocks(); } }
    public record CylinderBarrel() implements Leaf<Blocks> { public Blocks parent() { return new Blocks(); } }
    public record CylinderLiner() implements Leaf<Blocks> { public Blocks parent() { return new Blocks(); } }
    public record MainBearingCap() implements Leaf<Blocks> { public Blocks parent() { return new Blocks(); } }

    // Cranks: what turns with the crank, and what goes up and down on it
    public record Cranks() implements L1<EnginePart> { public EnginePart parent() { return new EnginePart(); } }
    public record Crankshafts() implements L2<Cranks> { public Cranks parent() { return new Cranks(); } }
    public record Crankshaft() implements Leaf<Crankshafts> {
        public Crankshafts parent() { return new Crankshafts(); }
    }
    public record SplitPinCrankshaft() implements Leaf<Crankshafts> {
        public Crankshafts parent() { return new Crankshafts(); }
    }
    public record BearingShells() implements Leaf<Cranks> { public Cranks parent() { return new Cranks(); } }
    public record ConnectingRod() implements Leaf<Cranks> { public Cranks parent() { return new Cranks(); } }
    public record RodCap() implements Leaf<Cranks> { public Cranks parent() { return new Cranks(); } }
    public record Piston() implements Leaf<Cranks> { public Cranks parent() { return new Cranks(); } }
    public record PistonRing() implements Leaf<Cranks> { public Cranks parent() { return new Cranks(); } }
    public record GudgeonPin() implements Leaf<Cranks> { public Cranks parent() { return new Cranks(); } }
    public record PrimaryBalancer() implements Leaf<Cranks> { public Cranks parent() { return new Cranks(); } }
    public record SecondaryBalancer() implements Leaf<Cranks> { public Cranks parent() { return new Cranks(); } }
    public record Flywheel() implements Leaf<Cranks> { public Cranks parent() { return new Cranks(); } }
    public record StarterRing() implements Leaf<Cranks> { public Cranks parent() { return new Cranks(); } }
    public record CrankDamper() implements Leaf<Cranks> { public Cranks parent() { return new Cranks(); } }

    // Heads: what closes the cylinders, and what works the valves in it
    public record Heads() implements L1<EnginePart> { public EnginePart parent() { return new EnginePart(); } }
    public record CylinderHeads() implements L2<Heads> { public Heads parent() { return new Heads(); } }
    public record CylinderHead() implements Leaf<CylinderHeads> {
        public CylinderHeads parent() { return new CylinderHeads(); }
    }
    public record TwinCamHead() implements Leaf<CylinderHeads> {
        public CylinderHeads parent() { return new CylinderHeads(); }
    }
    public record WedgeHead() implements Leaf<CylinderHeads> {
        public CylinderHeads parent() { return new CylinderHeads(); }
    }
    public record CylinderHeadForDiesel() implements Leaf<CylinderHeads> {
        public CylinderHeads parent() { return new CylinderHeads(); }
    }
    public record HeadGasket() implements Leaf<Heads> { public Heads parent() { return new Heads(); } }
    public record HeadBolt() implements Leaf<Heads> { public Heads parent() { return new Heads(); } }
    public record CamTower() implements Leaf<Heads> { public Heads parent() { return new Heads(); } }
    public record CamshaftHousing() implements Leaf<Heads> { public Heads parent() { return new Heads(); } }
    public record CamshaftCap() implements Leaf<Heads> { public Heads parent() { return new Heads(); } }
    public record Camshafts() implements L2<Heads> { public Heads parent() { return new Heads(); } }
    public record Camshaft() implements Leaf<Camshafts> { public Camshafts parent() { return new Camshafts(); } }
    public record BlockCamshaft() implements Leaf<Camshafts> { public Camshafts parent() { return new Camshafts(); } }
    public record CamPhaser() implements Leaf<Heads> { public Heads parent() { return new Heads(); } }
    public record Valves() implements L2<Heads> { public Heads parent() { return new Heads(); } }
    public record Valve() implements Leaf<Valves> { public Valves parent() { return new Valves(); } }
    public record SodiumValve() implements Leaf<Valves> { public Valves parent() { return new Valves(); } }
    public record ValveSeat() implements Leaf<Heads> { public Heads parent() { return new Heads(); } }
    public record ValveGuide() implements Leaf<Heads> { public Heads parent() { return new Heads(); } }
    public record ValveSpring() implements Leaf<Heads> { public Heads parent() { return new Heads(); } }
    public record ValveBridge() implements Leaf<Heads> { public Heads parent() { return new Heads(); } }
    public record HydraulicTappet() implements Leaf<Heads> { public Heads parent() { return new Heads(); } }
    public record RollerLifter() implements Leaf<Heads> { public Heads parent() { return new Heads(); } }
    public record Pushrod() implements Leaf<Heads> { public Heads parent() { return new Heads(); } }
    public record RockerArms() implements L2<Heads> { public Heads parent() { return new Heads(); } }
    public record RockerArm() implements Leaf<RockerArms> { public RockerArms parent() { return new RockerArms(); } }
    public record RockerArmForEngineBrake() implements Leaf<RockerArms> {
        public RockerArms parent() { return new RockerArms(); }
    }
    public record RockerShaft() implements Leaf<Heads> { public Heads parent() { return new Heads(); } }
    public record RockerSpacer() implements Leaf<Heads> { public Heads parent() { return new Heads(); } }
    public record AdjustingScrew() implements Leaf<Heads> { public Heads parent() { return new Heads(); } }
    public record BridgePin() implements Leaf<Heads> { public Heads parent() { return new Heads(); } }
    public record EngineBrake() implements L2<Heads> { public Heads parent() { return new Heads(); } }
    public record EngineBrakePiston() implements Leaf<EngineBrake> {
        public EngineBrake parent() { return new EngineBrake(); }
    }
    public record EngineBrakeSpring() implements Leaf<EngineBrake> {
        public EngineBrake parent() { return new EngineBrake(); }
    }
    public record EngineBrakeSpringBar() implements Leaf<EngineBrake> {
        public EngineBrake parent() { return new EngineBrake(); }
    }
    public record EngineBrakeSolenoid() implements Leaf<EngineBrake> {
        public EngineBrake parent() { return new EngineBrake(); }
    }

    // Covers: what closes the engine over what works inside it
    public record Covers() implements L1<EnginePart> { public EnginePart parent() { return new EnginePart(); } }
    public record HeadCovers() implements L2<Covers> { public Covers parent() { return new Covers(); } }
    public record HeadCover() implements Leaf<HeadCovers> { public HeadCovers parent() { return new HeadCovers(); } }
    public record CamCover() implements Leaf<HeadCovers> { public HeadCovers parent() { return new HeadCovers(); } }
    public record TimingCovers() implements L2<Covers> { public Covers parent() { return new Covers(); } }
    public record TimingCover() implements Leaf<TimingCovers> {
        public TimingCovers parent() { return new TimingCovers(); }
    }
    public record TimingCoverForGears() implements Leaf<TimingCovers> {
        public TimingCovers parent() { return new TimingCovers(); }
    }
    public record TrimCover() implements Leaf<Covers> { public Covers parent() { return new Covers(); } }
    public record ClutchCover() implements Leaf<Covers> { public Covers parent() { return new Covers(); } }
    public record AlternatorCover() implements Leaf<Covers> { public Covers parent() { return new Covers(); } }
    public record FrontCover() implements Leaf<Covers> { public Covers parent() { return new Covers(); } }
    public record FlywheelHousing() implements Leaf<Covers> { public Covers parent() { return new Covers(); } }

    // Electrics: what fires the charge, makes the current and turns the engine over
    public record Electrics() implements L1<EnginePart> { public EnginePart parent() { return new EnginePart(); } }
    public record CoilPack() implements Leaf<Electrics> { public Electrics parent() { return new Electrics(); } }
    public record SparkPlug() implements Leaf<Electrics> { public Electrics parent() { return new Electrics(); } }
    public record Alternator() implements Leaf<Electrics> { public Electrics parent() { return new Electrics(); } }
    public record StarterMotor() implements Leaf<Electrics> { public Electrics parent() { return new Electrics(); } }

    // Drives: what carries the crank's turning to the cams, and to what the engine drives
    public record Drives() implements L1<EnginePart> { public EnginePart parent() { return new EnginePart(); } }
    public record TimingChains() implements L2<Drives> { public Drives parent() { return new Drives(); } }
    public record TimingChain() implements Leaf<TimingChains> {
        public TimingChains parent() { return new TimingChains(); }
    }
    public record CamChain() implements Leaf<TimingChains> {
        public TimingChains parent() { return new TimingChains(); }
    }
    public record ChainGuide() implements Leaf<Drives> { public Drives parent() { return new Drives(); } }
    public record ChainTensioner() implements Leaf<Drives> { public Drives parent() { return new Drives(); } }
    public record TimingGears() implements L2<Drives> { public Drives parent() { return new Drives(); } }
    public record TimingGear() implements Leaf<TimingGears> {
        public TimingGears parent() { return new TimingGears(); }
    }
    public record IdlerGear() implements Leaf<TimingGears> {
        public TimingGears parent() { return new TimingGears(); }
    }
    public record AccessoryGear() implements Leaf<TimingGears> {
        public TimingGears parent() { return new TimingGears(); }
    }
    public record IdlerShaft() implements Leaf<Drives> { public Drives parent() { return new Drives(); } }
    public record GearPlate() implements Leaf<Drives> { public Drives parent() { return new Drives(); } }

    // Fluids: what keeps the oil round the engine, the water through it, and the air and the fuel into it
    public record Fluids() implements L1<EnginePart> { public EnginePart parent() { return new EnginePart(); } }
    public record OilSump() implements Leaf<Fluids> { public Fluids parent() { return new Fluids(); } }
    public record OilPump() implements Leaf<Fluids> { public Fluids parent() { return new Fluids(); } }
    public record OilCooler() implements Leaf<Fluids> { public Fluids parent() { return new Fluids(); } }
    public record WaterPump() implements Leaf<Fluids> { public Fluids parent() { return new Fluids(); } }
    public record ThermostatHousing() implements Leaf<Fluids> { public Fluids parent() { return new Fluids(); } }
    public record InletManifolds() implements L2<Fluids> { public Fluids parent() { return new Fluids(); } }
    public record InletManifold() implements Leaf<InletManifolds> {
        public InletManifolds parent() { return new InletManifolds(); }
    }
    public record InletManifoldForInline() implements Leaf<InletManifolds> {
        public InletManifolds parent() { return new InletManifolds(); }
    }
    public record FuelPump() implements Leaf<Fluids> { public Fluids parent() { return new Fluids(); } }
    public record AirCompressor() implements Leaf<Fluids> { public Fluids parent() { return new Fluids(); } }
}
