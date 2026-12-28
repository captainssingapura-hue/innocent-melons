package melons.innocent.demos.roads.ride;

/**
 * What the run asks to drive: the large SUV, or where it says {@code -Dride.car=santana} the retro saloon, or
 * {@code -Dride.car=tractor} the road tractor.
 */
record CarAsked() {

    CarOnRoad car() {
        return "tractor".equalsIgnoreCase(System.getProperty("ride.car", "")) ? new Tractor() : new GlmCar();
    }
}
