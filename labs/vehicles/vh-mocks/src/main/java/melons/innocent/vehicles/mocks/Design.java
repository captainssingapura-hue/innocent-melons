package melons.innocent.vehicles.mocks;

import java.util.Optional;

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
    },
    /** One that draws a trailer, its engine under a bonnet. */
    AMERICAN_TRACTOR("American road tractor",
            "A long bonnet, a cab with a bed in it, and a fifth wheel over two driven axles.") {
        @Override
        public Proxy proxy() {
            return proxy(new Vehicles.Truck(), new Haulers().americanTractor(), UsualUnit.AMERICAN_HAULER, new Spot(0,
                    1.1, 0.05), new Spot( -0.52, 2.36, -1.14));
        }
    },
    /** The same truck, longer, with a body of its own. */
    AMERICAN_TRUCK("American rigid truck", "The same bonnet and a day's cab, with a body of 24 ft behind.") {
        @Override
        public Proxy proxy() {
            return proxy(new Vehicles.Truck(), new Haulers().americanTruck(), UsualUnit.AMERICAN_HAULER, new Spot(0,
                    1.1, 0.05), new Spot( -0.52, 2.36, -1.14));
        }
    },
    /** One that draws a trailer, its cab over its engine. */
    EUROPEAN_TRACTOR("European road tractor",
            "A tall flat-fronted cab over its engine, and a fifth wheel over one driven axle.") {
        @Override
        public Proxy proxy() {
            return proxy(new Vehicles.Truck(), new Haulers().europeanTractor(), UsualUnit.EUROPEAN_HAULER, new Spot(0,
                    1, -0.2), new Spot(-0.62, 2.5, 0.5));
        }
    },
    /** Three quarters of a ton, four doors and a short bed. */
    HEAVY_PICKUP("Heavy crew-cab pickup",
            "Four doors and a short bed on a ladder frame, every wheel driven, a live axle at either end.") {
        @Override
        public Proxy proxy() {
            return proxy(new Vehicles.OffRoadCar(), new HeavyDuty().pickup(), UsualUnit.HEAVY_PICKUP, new Spot(0, 0.95,
                    0.1), new Spot( -0.44, 1.76, -1.5));
        }
    },
    /** A ton and more, on six wheels. */
    DUALLY("Dual-wheel pickup", "The same with a long bed, over two wheels at either end of its back axle.") {
        @Override
        public Proxy proxy() {
            return proxy(new Vehicles.OffRoadCar(), new HeavyDuty().dually(), UsualUnit.HEAVY_PICKUP, new Spot(0, 0.95,
                    0.1), new Spot( -0.44, 1.76, -1.5));
        }
    },
    /** A city's bus with a floor over the first. */
    DOUBLE_DECKER("Double-deck bus", "A city's bus on three axles with a second floor over all of the first.") {
        @Override
        public Proxy proxy() {
            return proxy(new Vehicles.Bus(), new Heavy().doubleDecker(), UsualUnit.BUS, new Spot(0, 0.8, -8.4), new
                    Spot( -0.65, 1.9, 1.75));
        }
    },
    /** An aeroplane that flies on with one engine. */
    TWIN_OTTER("Twin Otter", "Nineteen seats and an engine on each wing, for short strips; it flies on with one.") {
        @Override
        public Proxy proxy() {
            return new Proxy(new Vehicles.Aeroplane(), new TwinWinged().twinOtter(), Optional.empty(), new Spot(-0.42,
                    2.402, 2.369));
        }
    },
    /** An aeroplane flown any way up. */
    AEROBATIC("Aerobatic aeroplane", "Two seats, one behind the other, and wings that lift as well upside down.") {
        @Override
        public Proxy proxy() {
            return proxy(new Vehicles.Aeroplane(), new Tumbling().aerobatic(), UsualUnit.AEROBATIC, new Spot(0, 1.2,
                    1.35), new Spot(0, 1.711, -1.359));
        }
    },
    /** An aeroplane that carries vehicles. */
    FREIGHTER("Hercules", "Four engines over a hold that vehicles are driven into, for rough strips.") {
        @Override
        public Proxy proxy() {
            return new Proxy(new Vehicles.Aeroplane(), new FourWinged().freighter(), Optional.empty(), new Spot(-0.62,
                    3.932, 9.219));
        }
    },
    /** An airliner for far places. */
    TWO_AISLES("787-9 alike", "Two aisles, two large jets, and long wings that bend up as they bear it.") {
        @Override
        public Proxy proxy() {
            return new Proxy(new Vehicles.Airliner(), new WideWinged().twoAisles(), Optional.empty(), new Spot(-0.53,
                    5.682, 26.089));
        }
    },
    /** The largest airliner with two engines. */
    BIG_TWIN("777-300ER alike", "Two aisles, the two largest jets there are, and six wheels to a leg.") {
        @Override
        public Proxy proxy() {
            return new Proxy(new Vehicles.Airliner(), new BigTwin().bigTwin(), Optional.empty(), new Spot(-0.53,
                    6.112, 31.189));
        }
    },
    /** The airliner with a hump. */
    HUMPED("747-8 alike", "Four jets, a flight deck up in a hump, and four main legs, two of which steer.") {
        @Override
        public Proxy proxy() {
            return new Proxy(new Vehicles.Airliner(), new Humped().humped(), Optional.empty(), new Spot(-0.53,
                    8.352, 28.999));
        }
    },
    /** The airliner with two decks from end to end. */
    TWO_DECKED("A380 alike", "Two decks from end to end, four jets of which two push back, and twenty main wheels.") {
        @Override
        public Proxy proxy() {
            return new Proxy(new Vehicles.Airliner(), new TwoDecked().twoDecked(), Optional.empty(), new Spot(-0.53,
                    7.202, 29.599));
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
