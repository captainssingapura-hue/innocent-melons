package melons.innocent.demos.pragser;

import java.util.List;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Laying;
import melons.innocent.maps.pragser.LakePath;

/**
 * Pragser Wildsee with what people made along its shore: the path round the lake, on its groundwork. A variant of the
 * place's own base, which is taken as it is and never changed.
 *
 * @param lake what it is a variant of
 */
public record PragserShoreBase(Base lake) {

    /** Where a walk of it begins: on the path at the north end of the lake, looking along it. */
    private static final String START = "-1877,2097,172,2";

    public PragserShoreBase() {
        this(new PragserBase().base());
    }

    public Base base() {
        return new Base("Pragser Wildsee, with the path round the lake", lake.said(), lake.natural(), lake.kinds(), lake
                .composed(), lake.lettings(), lake.furniture(), lake.called(), lake.over(), START, laid());
    }

    private List<Laying> laid() {
        return new LakePath().laid(lake.called().datum()).laid();
    }
}
