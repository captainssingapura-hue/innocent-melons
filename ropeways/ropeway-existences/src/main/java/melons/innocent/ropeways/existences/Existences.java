package melons.innocent.ropeways.existences;

import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/** What exists in a ropeway: its kinds, and the kinds of part it is made of. */
public record Existences() {

    /** The trees. */
    public List<Taxonomy> trees() {
        return List.of(new Ropeways().tree(), new RopewayParts().tree());
    }

    /** Everything wrong with any of them, each said with its tree's name; none if nothing is. */
    public List<String> problems() {
        return trees().stream().flatMap(tree -> tree.problems().stream().map(said -> tree.name() + ": " + said))
                .toList();
    }
}
