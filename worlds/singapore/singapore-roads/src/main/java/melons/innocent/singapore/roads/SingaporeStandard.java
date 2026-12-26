package melons.innocent.singapore.roads;

import melons.innocent.road.spec.Authority;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.Standard;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;

import java.time.Year;
import java.util.List;

/**
 * Singapore's standard, as much of it as is written down: it sorts roads as the common one does and keeps its rules,
 * until its own numbers are found. What it has along its roads that others have not is its own
 * ({@link SingaporeDefaults}).
 */
public record SingaporeStandard() implements Standard<CommonRoad> {

    private static final CommonStandard LIKE = new CommonStandard();

    @Override
    public String name() {
        return "Singapore's standard";
    }

    @Override
    public Authority authority() {
        return Expressways.SINGAPORE;
    }

    @Override
    public Year from() {
        return LIKE.from();
    }

    @Override
    public Class<CommonRoad> knows() {
        return LIKE.knows();
    }

    @Override
    public List<CommonRoad> every() {
        return LIKE.every();
    }

    @Override
    public Rules rules(final CommonRoad asked) {
        return LIKE.rules(asked);
    }
}
