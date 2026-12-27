package melons.innocent.powertrain.petrol;

/**
 * How a combustion chamber's roof lies over its bore, in its cylinder's own frame: a pent roof ({@link HeadFigures}) or
 * a wedge ({@link PushrodHead}).
 */
interface Roofed {
    /** How far round its bore is. */
    double radius();

    /** How high the roof stands over the deck, at the bore's axis. */
    double ridge();

    /** How high it stands over the deck {@code u} across from the bore's axis, toward the inlet side. */
    double roof(double u);
}
