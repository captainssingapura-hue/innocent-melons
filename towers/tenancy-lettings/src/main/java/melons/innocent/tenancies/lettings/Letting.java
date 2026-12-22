package melons.innocent.tenancies.lettings;

import melons.innocent.tenancies.core.Standard;

import java.util.Optional;

/**
 * One letting, as a map's set-up says it: which building, by its name in the scene; which of its units, so many bays
 * from one counted from the street's left and so many storeys from one, the ground's nothing; the address the tenancy
 * is known by, which is its own and says nothing of the building; and the standard tenancy let there, or none, where
 * what is let does nothing to the building: its units are spoken for and keep the building's own structure, as a
 * groundwork may be none and the building set on the land as it is.
 *
 * @param host     the building's name
 * @param bay      the first bay let, from the street's left, from nothing
 * @param bays     how many bays
 * @param storey   the lowest storey let, the ground's nothing
 * @param storeys  how many storeys
 * @param address  what the tenancy is called
 * @param standard what is let there; nothing, where what is let does nothing
 */
public record Letting(String host, int bay, int bays, int storey, int storeys, String address,
                      Optional<Standard> standard) {

    /** So many units, let to {@code standard}. */
    public Letting(final String host, final int bay, final int bays, final int storey, final int storeys,
                   final String address, final Standard standard) {
        this(host, bay, bays, storey, storeys, address, Optional.of(standard));
    }

    /** So many units, spoken for and left as the building has them. */
    public Letting(final String host, final int bay, final int bays, final int storey, final int storeys,
                   final String address) {
        this(host, bay, bays, storey, storeys, address, Optional.empty());
    }

    /** One unit: a bay in a storey. */
    public Letting(final String host, final int bay, final int storey, final String address,
                   final Standard standard) {
        this(host, bay, 1, storey, 1, address, standard);
    }

    /** Whether it takes the unit of {@code at} bay and {@code on} storey. */
    public boolean takes(final int at, final int on) {
        return at >= bay && at < bay + bays && on >= storey && on < storey + storeys;
    }

    /** Whether it and {@code other} take a unit of the same building both. */
    public boolean overlaps(final Letting other) {
        return host.equals(other.host) && bay < other.bay + other.bays && other.bay < bay + bays
                && storey < other.storey + other.storeys && other.storey < storey + storeys;
    }

    /** How it is said: where, and what. */
    public String said() {
        return "the letting of " + address + " (" + standard.map(Standard::said).orElse("nothing done to it") + ") in "
                + host + ", bays " + (bay + 1) + " to " + (bay + bays) + " of storeys " + (storey + 1) + " to "
                + (storey + storeys);
    }
}
