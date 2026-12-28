package melons.innocent.physics.existences;

import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * What exists in physics, as far as the worlds need it: the shapes a thing that keeps its shape may have
 * ({@link Shapes}); whatever goes over a surface, by how it meets it ({@link Movers}); the forms a surface that is
 * moved over may have ({@link Surfaces}); the state a surface is in at a spot ({@link Conditions}), and what of a mover
 * touches it ({@link Contacts}); the kinds of body that move themselves ({@link BodyPlans}); and, of such a body, the
 * kinds of part it may have ({@link BodyParts}), how it is borne and held at a moment ({@link Postures}) and what it
 * does with itself over time ({@link Movements}). The concepts are beyond any one engine, which types what it reckons with to them.
 */
public record Existences() {

    /** The trees. */
    public List<Taxonomy> trees() {
        return List.of(new Shapes().tree(), new Movers().tree(), new Surfaces().tree(), new Conditions().tree(),
                new Contacts().tree(), new BodyPlans().tree(), new BodyParts().tree(), new Postures().tree(),
                new Movements().tree(), new SubWorlds().tree(), new SubEngines().tree(), new Aspects().tree(),
                new Askers().tree());
    }

    /** Everything wrong with the generic leaves of the trees that have them; none if nothing is. */
    public List<String> ungeneric() {
        return List.of(new BodyParts().tree(), new Postures().tree(), new Movements().tree(),
                new SubWorlds().tree(), new SubEngines().tree()).stream()
                .flatMap(tree -> new Defaults(tree).problems().stream()).toList();
    }

    /** Everything wrong with any of them, each said with its tree's name; none if nothing is. */
    public List<String> problems() {
        return trees().stream().flatMap(tree -> tree.problems().stream().map(said -> tree.name() + ": " + said))
                .toList();
    }
}
