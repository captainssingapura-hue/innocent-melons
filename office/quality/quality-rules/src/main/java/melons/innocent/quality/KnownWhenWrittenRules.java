package melons.innocent.quality;

import com.homing_labs.cq.enforcer.def.Enforcer;
import com.homing_labs.cq.scan.Declaration;
import com.homing_labs.cq.scan.Ruleset;
import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;

import java.util.List;

/** The rules of {@link KnownWhenWritten}: no regexes. It declares itself, for any gate to compose with its own. */
public record KnownWhenWrittenRules() implements Ruleset, Declaration, StatelessFunctionalObject {

    @Override
    public String name() {
        return "what is known when code is written is not found out as it runs";
    }

    @Override
    public List<Enforcer<?, ?, ?>> enforcers(final ClassLoader loader) {
        return List.of(new NoRegexesEnforcer());
    }

    @Override
    public List<Ruleset> rulesets() {
        return List.of(this);
    }
}
