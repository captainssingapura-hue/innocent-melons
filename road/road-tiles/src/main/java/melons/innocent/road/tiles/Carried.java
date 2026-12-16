package melons.innocent.road.tiles;

/** What carries a length of road, and so what stands along its edges. */
public enum Carried {

    /** Earth made up under it, its banks grown over: a metal barrier along each edge. */
    EARTH,
    /** A deck, on piers: a concrete barrier. */
    DECK,
    /** Nothing but the ground it is cut into, open to the sky, between concrete walls: on its way into a tunnel. */
    TRENCH,
    /** A concrete box under the ground. */
    TUNNEL;

    /** Whether it is made of concrete. */
    public boolean built() {
        return this != EARTH;
    }

    /** Whether it is dug into the ground. */
    boolean dug() {
        return this == TRENCH || this == TUNNEL;
    }
}
