package melons.innocent.physics.existences;

/**
 * Said of a leaf: it stands for the branch it is under, the kind told no more finely. Only a leaf is ever
 * implemented, so a branch has no way of being held of its own; its generic leaf is what any kind under it is
 * taken as until that kind is given its own. {@code GenericWalk} under {@code Walk} is how anything walks that
 * nobody has said more of. At most one to a branch, and a tree's root always has one.
 *
 * <p>It is a marker, as {@link Rolls} is, and has nothing to do with a type's parameters. What is bound to a leaf
 * is looked for, as the game runs, at the leaf and then at the generic of each branch above it ({@link Defaults}).
 */
public interface Generic {
}
