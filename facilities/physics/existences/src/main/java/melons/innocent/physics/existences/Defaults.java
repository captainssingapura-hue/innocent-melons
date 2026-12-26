package melons.innocent.physics.existences;

import com.example.fxsuite.taxonomy.Branch;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Where what is bound to a leaf is looked for, in a tree whose branches have {@link Generic} leaves: at the leaf
 * itself, then at the generic leaf of the branch it is under, then at the generic of the branch above that, and so
 * up to the root's. So a kind nobody has said anything of is taken as the nearest kind above it that somebody has,
 * and giving a kind its own changes nothing for any other. A branch with no generic leaf is passed over.
 *
 * <p>This is a search made as the game runs: nothing the compiler holds says a leaf will find something. What
 * holds it is {@link #problems}, that the root has its generic and no branch has two, and a test over whatever is
 * bound that every leaf finds something.
 *
 * @param tree the tree searched
 */
public record Defaults(Taxonomy tree) {

    /** The generic leaf of {@code branch}: the leaf straight under it said to stand for it; none if it has none. */
    public Optional<Leaf<?>> generic(final Branch branch) {
        return generics(branch).stream().findFirst();
    }

    private List<Leaf<?>> generics(final Branch branch) {
        return tree.leaves().stream().filter(leaf -> leaf instanceof Generic && leaf.parent().equals(branch))
                .toList();
    }

    /** The leaves what is bound to {@code leaf} is looked for at, nearest first: itself, then each generic above. */
    public List<Leaf<?>> sought(final Leaf<?> leaf) {
        final List<Leaf<?>> sought = new ArrayList<>(List.of(leaf));
        for (final Node above : leaf.lineage()) {
            if (above instanceof Branch branch) {
                generic(branch).filter(stands -> !sought.contains(stands)).ifPresent(sought::add);
            }
        }
        return List.copyOf(sought);
    }

    /** What of {@code bound} is {@code leaf}'s: its own, or that of the nearest generic above it; none if none is. */
    public <T> Optional<T> found(final Leaf<?> leaf, final Map<? extends Leaf<?>, T> bound) {
        return sought(leaf).stream().filter(bound::containsKey).map(bound::get).findFirst();
    }

    /** Everything wrong with the tree's generic leaves; none if nothing is. */
    public List<String> problems() {
        final List<String> problems = new ArrayList<>();
        if (generic(tree.root()).isEmpty()) {
            problems.add(tree.name() + ": its root has no generic leaf, so a search may find nothing");
        }
        for (final Branch branch : tree.branches()) {
            if (generics(branch).size() > 1) {
                problems.add(tree.name() + ": " + branch.title() + " has more than one generic leaf");
            }
        }
        return problems;
    }
}
