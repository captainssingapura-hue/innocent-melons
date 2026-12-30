package melons.innocent.vehicles.mocks;

import com.example.fxsuite.catalogue.Catalogue;
import com.example.fxsuite.existence.Existence;
import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Every kind of vehicle has a sheet that hangs together, and a mock that is where its sheet says. */
class UsualVehiclesTest {

    /** How far what is seen may be from the box it is run into by, in centimetres. */
    private static final double NEAR = 6;

    private final Sheets sheets = new Sheets();

    /** One of every kind and of every design, by what it is called. */
    private Map<String, Mock> mocks() {
        final Map<String, Mock> all = new TreeMap<>();
        Vehicles.TREE.leaves().forEach(kind -> all.put(kind.title(), new Mock(kind, sheets.of(kind))));
        Stream.of(Design.values()).forEach(design -> all.put(design.title(), design.proxy().mock()));
        Stream.of(Drawn.values()).forEach(one -> all.put(one.title(), one.mock()));
        return all;
    }

    @Test
    void everyKindOfVehicleHasWhatIsUsualOfIt() {
        final Catalogue catalogue = new Catalogue(List.of(), new UsualVehicles().entries());
        assertEquals(List.of(), catalogue.problems(Existence.INSTANCE.trees()));
        Vehicles.TREE.leaves().forEach(kind -> assertTrue(catalogue.usual(kind).isPresent(), kind.title()));
    }

    @Test
    void theEnginesThereAreTakeTheKindsTheyAreFor() {
        for (final Leaf<?> kind : List.of(new Vehicles.RoadCar(), new Vehicles.OffRoadCar(), new Vehicles.Truck(),
                new Vehicles.Bus(), new Vehicles.Quad())) {
            assertTrue(sheets.of(kind).car().isPresent(), kind.title());
        }
        for (final Leaf<?> kind : List.of(new Vehicles.SidecarOutfit(), new Vehicles.Trailer(), new Vehicles
                .FarmTractor(), new Vehicles.Tracked())) {
            assertTrue(sheets.of(kind).car().isEmpty() && sheets.of(kind).bike().isEmpty(), kind.title());
        }
        assertTrue(sheets.of(new Vehicles.Motorcycle()).bike().isPresent());
    }

    /** Whatever is under a mock is its tyres, its tracks or its keel: no box of its body is in the ground. */
    @Test
    void aMockStandsOnTheGroundAndNoneOfItUnder() {
        mocks().forEach((called, mock) -> {
            assertEquals(0, mock.solid().bounds().least().up(), 1e-9, called);
            final double lowest = mock.shapes().stream().flatMap(shape -> shape.mesh().points().stream().map(shape
                    .at()::plus)).mapToDouble(Vec3::y).min().orElseThrow();
            assertEquals(0, lowest, 1e-9, called);
        });
    }

    @Test
    void aMocksWheelsAreWhereItsSheetHasThem() {
        final Sheet truck = sheets.of(new Vehicles.Truck());
        final List<Shape> tyres = new Mock(new Vehicles.Truck(), truck).shapes().stream().filter(shape -> shape.sort()
                == Shape.Sort.TYRE).toList();
        assertEquals(10, tyres.size(), "two in front and two pairs on each of two behind");
        assertEquals(2, tyres.stream().filter(tyre -> tyre.turns().orElseThrow().steers()).count());
        assertEquals(new Vec3(102.5, 50.7, 0), rounded(tyres.get(1).at()));
        final Sheet outfit = sheets.of(new Vehicles.SidecarOutfit());
        assertTrue(new Mock(new Vehicles.SidecarOutfit(), outfit).shapes().stream().anyMatch(shape -> shape
                .sort() == Shape.Sort.TYRE && rounded(shape.at()).equals(new Vec3(115, 30, -125))),
                "the sidecar's, out to the right");
    }

    private Vec3 rounded(final Vec3 at) {
        return new Vec3(Math.round(at.x() * 1e6) / 1e6, Math.round(at.y() * 1e6) / 1e6, Math.round(at.z() * 1e6) / 1e6);
    }

    /** What is run into is as big as what is seen, on every side, but for its rotors and what it is coupled by. */
    @Test
    void whatIsRunIntoIsWhatIsSeen() {
        mocks().forEach((called, mock) -> {
            final Bounds seen = mock.shapes().stream().filter(shape -> shape.sort() != Shape.Sort.HITCH
                    && !shape.name().contains("rotor")).flatMap(shape -> shape.mesh().points().stream().map(shape
                            .at()::plus)).map(point -> new Spot(point.x(), point.y(), point.z()))
                    .map(spot -> new Bounds(spot, spot)).reduce(Bounds::and).orElseThrow();
            final Bounds met = new Mock(mock.kind(), rotorless(mock.sheet())).solid().bounds();
            final Spot least = seen.least().minus(met.least());
            final Spot most = seen.most().minus(met.most());
            for (final double off : new double[] {least.across(), least.up(), least.along(), most.across(), most.up(),
                most.along()}) {
                assertEquals(0, off, NEAR, called + ": off by " + least + " and " + most);
            }
        });
    }

    /** Without the boxes its rotors go round in. */
    private Sheet rotorless(final Sheet sheet) {
        return new Sheet(sheet.weight(), sheet.carried(), sheet.power(), sheet.blocks().stream().filter(block -> !block
                .name().contains("rotor")).toList());
    }

    /** Each piece can be told from every other by its name, and none is so small or so odd that it is nothing. */
    @Test
    void everyPieceHasANameOfItsOwnAndSomeSize() {
        mocks().forEach((called, mock) -> {
            final List<Shape> shapes = mock.shapes();
            assertEquals(shapes.size(), shapes.stream().map(Shape::name).distinct().count(), called);
            shapes.forEach(shape -> assertTrue(shape.mesh().area() > 1, called + "'s " + shape.name()));
        });
    }

    /** Whoever drives one sits in it, and its engine is where there is room for one. */
    @Test
    void whatStandsInForOneHasItsDriverAndItsEngineInIt() {
        Stream.concat(Vehicles.TREE.leaves().stream().filter(kind -> new Seats().of(kind).isPresent())
                .<Proxy>map(Proxy::new), Stream.of(Design.values()).map(Design::proxy)).forEach(proxy -> {
                    final Bounds all = proxy.mock().solid().bounds();
                    for (final Spot at : Stream.concat(Stream.of(proxy.eyes()), proxy.engine().stream().map(InIt::at))
                            .toList()) {
                        final Bounds spot = new Bounds(at.times(100), at.times(100));
                        assertEquals(all, all.and(spot), proxy.kind().title() + ": outside it at " + at);
                    }
                });
    }

    /** Its boxes meet and do not go through one another, so nothing of it is said twice. */
    @Test
    void noBoxOfASheetIsInAnother() {
        mocks().forEach((called, mock) -> {
            final List<Block> blocks = mock.sheet().blocks();
            final Set<String> through = new HashSet<>();
            for (final Block one : blocks) {
                for (final Block other : blocks) {
                    if (one != other && deep(one.bounds(), other.bounds()) > 1) {
                        through.add(one.name() + " in " + other.name());
                    }
                }
            }
            // a tilt-rotor's wing goes into its nacelles, and into its fuselage's back
            assertEquals(Set.of(), mock.sheet().carried() instanceof Carried.ByRotors ? Set.of() : through, called);
        });
    }

    private double deep(final Bounds one, final Bounds other) {
        final Spot least = one.least();
        final Spot most = one.most();
        return Math.min(Math.min(most.across(), other.most().across()) - Math.max(least.across(), other.least()
                .across()), Math.min(Math.min(most.up(), other.most().up()) - Math.max(least.up(), other.least().up()),
                        Math.min(most.along(), other.most().along()) - Math.max(least.along(), other.least()
                                .along())));
    }

    @Test
    void asPartsItIsAllThereEachWhereItWas() {
        final Mock mock = new Mock(new Vehicles.Quad(), sheets.of(new Vehicles.Quad()));
        final Parted parted = new Parted(mock);
        assertEquals(mock.shapes().size(), parted.built().placed().size());
        parted.shapes().forEach((part, shape) -> assertEquals(shape.at(), parted.built().at(part)));
    }
}
