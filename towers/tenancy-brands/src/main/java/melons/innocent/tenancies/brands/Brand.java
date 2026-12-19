package melons.innocent.tenancies.brands;

/**
 * A brand a shop trades under: the name it is referred to by, in a map's set-up and in an override file, and the
 * design of its signage.
 *
 * @param name   what it is referred to by
 * @param design its signage's design
 */
public record Brand(String name, Design design) {
}
