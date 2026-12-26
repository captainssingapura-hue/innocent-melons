package melons.innocent.core.working;

/**
 * What may be asked of something where somebody's hands are.
 *
 * @param of    what is asked, as it now is, in words: "the lift, at 3"
 * @param does  what asking it does: "Call it"
 * @param typed whether it wants a word besides, as the name of a floor, before it is asked
 */
public record Asking(String of, String does, boolean typed) {
}
