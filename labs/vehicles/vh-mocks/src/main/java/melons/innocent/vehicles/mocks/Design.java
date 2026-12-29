package melons.innocent.vehicles.mocks;

import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.taxonomy.Leaf;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.powertrain.mocks.UsualUnit;

/** Vehicles that are not what is usual of their kind, but of it all the same, none of them made yet: each its proxy. */
public enum Design {
    /** The micro van's front, and a bed behind it. */
    MICRO_TRUCK("Micro truck", "A micro van's cab with a bed behind it, for a farm's lanes.") {
        @Override
        public Proxy proxy() {
            return proxy(new Vehicles.MicroVan(), new Smalls().microTruck(), UsualUnit.MICRO_TRUCK, new Spot(0, 0.42,
                    -0.6), new Spot(-0.34, 1.42, -0.36));
        }
    },
    /** A trike that carries. */
    CARGO_TRIKE("Cargo trike", "A small motorcycle in front and an open box on two wheels behind.") {
        @Override
        public Proxy proxy() {
            return proxy(new Vehicles.Trike(), new Threes().cargoTrike(), UsualUnit.RICKSHAW, new Spot(0, 0.46, -0.72),
                    new Spot(0, 1.65, -0.74));
        }
    },
    /** A trike with a hood, that is hired. */
    RICKSHAW("Auto-rickshaw", "A tub on three small wheels with a hood over it, for its driver and two behind.") {
        @Override
        public Proxy proxy() {
            return proxy(new Vehicles.Trike(), new Threes().rickshaw(), UsualUnit.RICKSHAW, new Spot(0, 0.42, -1.95),
                    new Spot(0, 1.36, -0.72));
        }
    },
    /** A car for sand, and little of it. */
    BUGGY("Dune buggy", "A tub and a cage of tubes, its engine behind its back wheels and driving those alone.") {
        @Override
        public Proxy proxy() {
            return proxy(new Vehicles.OffRoadCar(), new Smalls().buggy(), UsualUnit.BUGGY, new Spot(0, 0.6, -2.62),
                    new Spot(-0.27, 1.26, -1.2));
        }
    };

    private final String title;
    private final String about;

    Design(final String title, final String about) {
        this.title = title;
        this.about = about;
    }

    /** What it is called. */
    public String title() {
        return title;
    }

    /** What it is, in a line. */
    public String about() {
        return about;
    }

    /** What stands in for it. */
    public abstract Proxy proxy();

    Proxy proxy(final Leaf<?> kind, final Sheet sheet, final UsualUnit unit, final Spot at, final Spot eyes) {
        final InIt engine = new InIt(unit, at);
        return new Proxy(kind, new Sheets().holding(sheet, engine), engine, eyes);
    }
}
