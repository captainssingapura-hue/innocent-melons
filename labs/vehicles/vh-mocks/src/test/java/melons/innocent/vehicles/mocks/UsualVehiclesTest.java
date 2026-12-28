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
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Every kind of vehicle has a sheet that hangs together, and a mock that is where its sheet says. */
class UsualVehiclesTest {

    /** How far what is seen may be from the box it is run into by, in centimetres. */
    private static final double NEAR = 6;

    private final Sheets sheets = new Sheets();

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
        for (final Leaf<?> kind : Vehicles.TREE.leaves()) {
            assertEquals(0, new Mock(kind, sheets.of(kind)).solid().bounds().least().up(), 1e-9, kind.title());
            final double lowest = new Mock(kind, sheets.of(kind)).shapes().stream().flatMap(shape -> shape.mesh()
                    .points().stream().map(shape.at()::plus)).mapToDouble(Vec3::y).min().orElseThrow();
            assertEquals(0, lowest, 1e-9, kind.title());
        }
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
        for (final Leaf<?> kind : Vehicles.TREE.leaves()) {
            final Mock mock = new Mock(kind, sheets.of(kind));
            final Bounds seen = mock.shapes().stream().filter(shape -> shape.sort() != Shape.Sort.HITCH
                    && !shape.name().contains("rotor")).flatMap(shape -> shape.mesh().points().stream().map(shape
                            .at()::plus)).map(point -> new Spot(point.x(), point.y(), point.z()))
                    .map(spot -> new Bounds(spot, spot)).reduce(Bounds::and).orElseThrow();
            final Bounds met = mock.solid().bounds();
            final Spot least = seen.least().minus(met.least());
            final Spot most = seen.most().minus(met.most());
            for (final double off : new double[] {least.across(), least.up(), least.along(), most.across(), most.up(),
                most.along()}) {
                assertEquals(0, off, NEAR, kind.title() + ": off by " + least + " and " + most);
            }
        }
    }

    /** Each piece can be told from every other by its name, and none is so small or so odd that it is nothing. */
    @Test
    void everyPieceHasANameOfItsOwnAndSomeSize() {
        for (final Leaf<?> kind : Vehicles.TREE.leaves()) {
            final List<Shape> shapes = new Mock(kind, sheets.of(kind)).shapes();
            assertEquals(shapes.size(), shapes.stream().map(Shape::name).distinct().count(), kind.title());
            shapes.forEach(shape -> assertTrue(shape.mesh().area() > 1, kind.title() + "'s " + shape.name()));
        }
    }

    /** Its boxes meet and do not go through one another, so nothing of it is said twice. */
    @Test
    void noBoxOfASheetIsInAnother() {
        for (final Leaf<?> kind : Vehicles.TREE.leaves()) {
            final List<Block> blocks = sheets.of(kind).blocks();
            final Set<String> through = new HashSet<>();
            for (final Block one : blocks) {
                for (final Block other : blocks) {
                    if (one != other && deep(one.bounds(), other.bounds()) > 1) {
                        through.add(one.name() + " in " + other.name());
                    }
                }
            }
            // a tilt-rotor's wing goes into its nacelles, and into its fuselage's back
            assertEquals(Set.of(), sheets.of(kind).carried() instanceof Carried.ByRotors ? Set.of() : through,
                    kind.title());
        }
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
