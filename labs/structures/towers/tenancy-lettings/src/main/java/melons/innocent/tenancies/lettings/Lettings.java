package melons.innocent.tenancies.lettings;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.faces.Faces;
import melons.innocent.shophouses.core.Open;
import melons.innocent.tenancies.core.Standard;
import melons.innocent.tenancies.core.Tenancy;
import melons.innocent.towers.core.Generic;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Taken;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.core.Units;
import melons.innocent.towers.walk.Stand;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A map's set-up of what is let where: which units of which building, of any kind, are let to which standard tenancy,
 * or to nothing. It is no part of the graph: a building reads nothing of what is let in it, nor a tenancy of what it is
 * let in. Here alone they meet. The building is told which units a tenant fits out, whose fronts it leaves out, and,
 * where its kind has floors to leave out, those between the storeys of whatever is let over several, so the two cannot
 * disagree; each tenancy is worked out from its units' room and the structure kept in it, turned into its own frame,
 * as an existence of its own; and anything that does not fit is refused in words: a letting outside its building,
 * two that take the same unit, a standard that cannot be had in its room, or a fit-out that would run into what it
 * may not touch.
 *
 * @param all  every letting
 * @param kind the kind every tenancy is of
 */
public record Lettings(List<Letting> all, Tenancy kind) {

    public Lettings {
        all = List.copyOf(all);
    }

    /** Nothing let anywhere. */
    public Lettings() {
        this(List.of());
    }

    public Lettings(final List<Letting> all) {
        this(all, new Tenancy());
    }

    /**
     * Which floors of {@code host} are left out: over every storey but the highest of whatever is let over several to a
     * tenant that fits it out; what does nothing, or keeps the building as it is, leaves its floors.
     */
    public Open open(final String host) {
        final List<Open.Cell> cells = new ArrayList<>();
        for (final Letting letting : all) {
            if (letting.host().equals(host) && letting.standard().filter(Standard::fronts).isPresent()) {
                for (int bay = letting.bay(); bay < letting.bay() + letting.bays(); bay++) {
                    for (int storey = letting.storey(); storey + 1 < letting.storey() + letting.storeys();
                         storey++) {
                        cells.add(new Open.Cell(bay, storey));
                    }
                }
            }
        }
        return new Open(cells);
    }

    /** Which units of {@code host} a tenant fits out, its own fronts left out: none that what keeps them takes. */
    public Taken taken(final String host) {
        final List<Taken.At> cells = new ArrayList<>();
        for (final Letting letting : all) {
            if (letting.host().equals(host) && letting.standard().filter(Standard::fronts).isPresent()) {
                for (int bay = letting.bay(); bay < letting.bay() + letting.bays(); bay++) {
                    for (int storey = letting.storey(); storey < letting.storey() + letting.storeys(); storey++) {
                        cells.add(new Taken.At(bay, storey));
                    }
                }
            }
        }
        return new Taken(cells);
    }

    /**
     * {@code host}, a building of one of {@code kinds}, told which of its units a tenant fits out and, where its kind
     * has floors to leave out, which; anything else as it is.
     */
    public Existence opened(final Existence host, final List<Generic> kinds) {
        final Optional<Generic> kind = kind(host, kinds);
        if (kind.isEmpty()) {
            return host;
        }
        final Map<Attribute, ValueObject> given = new HashMap<>(host.given());
        given.put(kind.get().taken(), taken(host.id().address()));
        final Attribute floors = new Attribute(kind.get().kind(), "open");
        if (kind.get().all().containsKey(floors)) {
            given.put(floors, open(host.id().address()));
        }
        return new Existence(host.id(), given);
    }

    /** The kind of {@code host}, among {@code kinds}. */
    private Optional<Generic> kind(final Existence host, final List<Generic> kinds) {
        return kinds.stream().filter(one -> one.kind().equals(host.id().kind())).findFirst();
    }

    /** {@code host} as a letting sees it: what it offers to be let and the pieces of its structure. */
    private Hosted hosted(final List<Generic> kinds, final Existence host) {
        final Generic kind = kind(host, kinds).orElseThrow();
        final Existence opened = opened(host, kinds);
        final Ask units = new Ask(opened.id(), kind.units());
        final Ask faces = new Ask(opened.id(), kind.faces());
        final Resolved resolved = new Resolver(new Plan(kind.all()), wanted -> wanted.contains(opened.id())
                ? Map.of(opened.id(), opened) : Map.of()).resolved(List.of(units, faces));
        return new Hosted(resolved.value(units, Units.class).orElseThrow(), resolved.value(faces, Faces.class)
                .orElseThrow());
    }

    /** What is wrong with what is let among {@code hosts}, buildings of {@code kinds}, in words: nothing, if it fits. */
    public List<String> problems(final List<Generic> kinds, final List<Existence> hosts) {
        final List<String> problems = new ArrayList<>();
        for (int one = 0; one < all.size(); one++) {
            for (int other = one + 1; other < all.size(); other++) {
                if (all.get(one).overlaps(all.get(other))) {
                    problems.add(all.get(one).said() + " and " + all.get(other).said() + " take the same unit");
                }
                if (all.get(one).address().equals(all.get(other).address())) {
                    problems.add("two lettings are both called " + all.get(one).address());
                }
            }
        }
        for (final Letting letting : all) {
            problems.addAll(problems(kinds, hosts, letting));
        }
        return problems;
    }

    private List<String> problems(final List<Generic> kinds, final List<Existence> hosts, final Letting letting) {
        final Optional<Existence> host = hosts.stream().filter(one -> one.id().address().equals(letting.host()))
                .findFirst();
        if (host.isEmpty() || kind(host.get(), kinds).isEmpty()) {
            return List.of(letting.said() + ": there is no building to let called " + letting.host());
        }
        final Hosted hosted = hosted(kinds, host.get());
        if (!hosted.holds(letting)) {
            return List.of(letting.said() + " lies outside it, which has " + hosted.units().divisions()
                    + " divisions and " + hosted.units().storeys() + " storeys");
        }
        if (letting.standard().isEmpty()) {
            return List.of();
        }
        final List<String> problems = new ArrayList<>(letting.standard().orElseThrow().problems(hosted.own(letting),
                hosted.kept(letting), hosted.levels(letting)).stream().map(one -> letting.said() + ": " + one)
                .toList());
        if (problems.isEmpty()) {
            final Map<Attribute, ValueObject> given = given(hosted, letting);
            kind.renovation(given::get).problems().forEach(one -> problems.add(letting.said() + ": " + one));
        }
        return problems;
    }

    private Map<Attribute, ValueObject> given(final Hosted hosted, final Letting letting) {
        return letting.standard().orElseThrow().given(kind, hosted.own(letting), hosted.kept(letting), hosted.levels(
                letting));
    }

    /**
     * Everything let among {@code hosts}, buildings of {@code kinds}, worked out as tenancies; refused, with all that is
     * wrong said, where anything does not fit.
     */
    public Tenants let(final List<Generic> kinds, final List<Existence> hosts) {
        final List<String> problems = problems(kinds, hosts);
        if (!problems.isEmpty()) {
            throw new IllegalStateException("what is let does not fit: " + String.join("; ", problems));
        }
        final List<Tenanted> tenanted = new ArrayList<>();
        final List<Matrix.Stood> stood = new ArrayList<>();
        // what does nothing is no tenancy: its units keep the building's own structure
        for (final Letting letting : all.stream().filter(one -> one.standard().isPresent()).toList()) {
            final Existence host = hosts.stream().filter(one -> one.id().address().equals(letting.host()))
                    .findFirst().orElseThrow();
            final Hosted hosted = hosted(kinds, host);
            final Existence tenancy = kind.existence(letting.address(), given(hosted, letting));
            tenanted.add(new Tenanted(letting, tenancy, hosted.own(letting).box(), hosted.frame(letting)));
            stood.add(new Matrix.Stood(tenancy, "tenancies", letting.standard().orElseThrow().said(), 0, 0));
        }
        return new Tenants(tenanted, new Stand(kind, new Matrix(new Tower(), stood)));
    }
}
