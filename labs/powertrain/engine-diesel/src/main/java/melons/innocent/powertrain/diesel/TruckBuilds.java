package melons.innocent.powertrain.diesel;

/** The diesels a truck may have ({@link TruckDiesels}), each with all it is made to. */
public record TruckBuilds() {

    /** The six of 14.8 litres. */
    public DieselBuild six() {
        return new DieselBuild(new TruckDiesels().six(), new TruckHeads().six(), new TruckGears().six(),
                new TruckOutsides().six(), new TruckBreathing().six(), new TruckCooling().six(),
                new TruckBelts().six());
    }
}
