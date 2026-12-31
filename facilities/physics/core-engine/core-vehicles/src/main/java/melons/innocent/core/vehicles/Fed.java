package melons.innocent.core.vehicles;

/** What turns an aeroplane's propellers, or the fans of its jets. In watts and kilograms. */
public sealed interface Fed permits Turbine, Piston, FanJet {

    /** How much it gives them all at the most. */
    double limit();

    /** How much fuel there is for it. */
    double fuel();
}
