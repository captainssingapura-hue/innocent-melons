package melons.innocent.workspace.view;

import javafx.scene.Node;

/**
 * One thing to look at or to set, in a tab of its own under its own name. It is the same one wherever its tab is moved,
 * so what is set in it stays set; it is not told where that is.
 *
 * @param name what it is called, which a kept layout knows it by
 * @param node what is seen of it
 */
public record Widget(String name, Node node) {
}
