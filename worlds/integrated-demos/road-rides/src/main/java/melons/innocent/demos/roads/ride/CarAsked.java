package melons.innocent.demos.roads.ride;

/**
 * What the run asks to drive: the large SUV, or where it says {@code -Dride.car=santana} the retro saloon, or
 * {@code -Dride.car=tractor} the road tractor; and where it says {@code -Dride.mock=true}, that one's mock.
 */
record CarAsked() {

    CarOnRoad car() {
        final CarOnRoad car = "tractor".equalsIgnoreCase(System.getProperty("ride.car", "")) ? new Tractor()
                : new GlmCar();
        return Boolean.getBoolean("ride.mock") ? new MockCar(car) : car;
    }
}
