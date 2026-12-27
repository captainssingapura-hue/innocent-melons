package melons.innocent.workspace.model;

/**
 * Which pane of a workspace: the window it is in, the main one numbered nothing, and its number in that window's room.
 *
 * @param window the window's number
 * @param pane   the pane's number in it
 */
public record Where(int window, int pane) {
}
