package melons.innocent.core.vehicles;

/**
 * The gas turbines that turn an aircraft's rotors together, in watts and kilograms.
 *
 * @param many  how many there are
 * @param watts how much each gives at the most
 * @param limit how much the gearbox behind them takes from all of them at the most
 * @param fuel  how much fuel there is
 */
public record Turbine(int many, double watts, double limit, double fuel) implements Fed {

    public Turbine {
        if (!(many > 0 && watts > 0 && limit > 0 && fuel >= 0)) {
            throw new IllegalArgumentException("a turbine gives some power: " + many + ", " + watts + ", " + limit);
        }
    }
}
