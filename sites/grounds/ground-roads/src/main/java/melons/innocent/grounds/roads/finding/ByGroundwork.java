package melons.innocent.grounds.roads.finding;

import melons.innocent.grounds.works.under.BoxTunnel;
import melons.innocent.grounds.works.under.Bridge;
import melons.innocent.grounds.works.under.Earthwork;
import melons.innocent.grounds.works.under.Formation;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.grounds.works.under.RoundTunnel;
import melons.innocent.grounds.works.under.SpiralTower;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.road.sections.ForkSection;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.Section;
import melons.innocent.road.sections.SectionId;
import melons.innocent.road.sections.making.Joining;
import melons.innocent.road.spec.Given;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A network cut otherwise: a section for each groundwork and a groundwork for each section, called after it. A road's
 * sections are then as long as they can be, for another begins only where something else is under it, or where
 * the road parts, is joined or is met; and it lies where it did.
 *
 * @param map   the roads, however they are cut
 * @param works what is under all of them
 */
public record ByGroundwork(RoadMap map, List<Supporting> works) {

    private static final double METRE = 100;

    /** A part is told in so many of a metre. */
    private static final double FINE = 1_000;

    /** How near the end of a section what is under it ends that is under all the rest of it, in centimetres. */
    private static final double NEAR = 0.11;

    /** The roads cut so, and what is under each section, in the same order. */
    public record Cut(RoadMap map, List<Supporting> works) {
    }

    /** A groundwork, and what begins on it. */
    private record Begun(Supporting work, String section, double order) {
    }

    public Cut cut() {
        final MapWorks told = new MapWorks(map);
        final Stretches stretches = new Stretches(told);
        final Map<String, Integer> order = stretches.order();
        final List<Begun> begun = works.stream().map(work -> {
            final Part first = work.supports().getFirst();
            // no section is a hundred kilometres long
            return new Begun(work, first.of(), order.get(first.of()) + first.from() / 100_000);
        }).sorted(Comparator.comparingDouble(Begun::order)).toList();
        final Map<String, Integer> many = new HashMap<>();
        final List<Owned> sections = new ArrayList<>();
        final List<Supporting> under = new ArrayList<>();
        for (final Begun one : begun) {
            final String stretch = stretches.of(one.section());
            final SectionId id = new SectionId(stretch, many.merge(stretch, 1, Integer::sum));
            final Owned owned = owned(one.work(), told, id.name());
            sections.add(owned);
            under.add(under(one.work(), id, owned.section()));
        }
        return new Cut(new RoadMap(map.roads(), map.intersections(), sections), under);
    }

    /** All that lies on {@code work}, as one section. */
    private Owned owned(final Supporting work, final MapWorks told, final String name) {
        final List<Owned> on = work.supports().stream().map(part -> told.owned(part.of())).toList();
        final Owned first = on.getFirst();
        for (final Owned one : on) {
            if (!(one.of().equals(first.of()) && map.asked(one).equals(map.asked(first)) && one.dressed().equals(first
                    .dressed()))) {
                throw new IllegalArgumentException(one.section().name() + " is of another class or owner than " + first
                        .section().name() + ", and on the same groundwork");
            }
        }
        final Section section = switch (first.section()) {
            case PlainSection plain -> new Joining(work.supports().stream().map(part -> length((PlainSection) told
                    .owned(part.of()).section(), part)).toList()).as(name);
            case ForkSection fork -> new ForkSection(name, fork.kind(), fork.from(), fork.run(), fork.main(), fork
                    .side(), fork.branch(), fork.banked(), fork.nose(), fork.both());
            case JunctionSection junction -> new JunctionSection(name, junction.mouths(), junction.leads(), junction
                    .ways());
        };
        final Owned plainly = new Owned(section, first.of(), new Given.Derived<>(), first.dressed());
        return map.asked(plainly).equals(map.asked(first)) ? plainly : new Owned(section, first.of(),
                new Given.Stated<>(
                map.asked(first)), first.dressed());
    }

    private Joining.Length length(final PlainSection section, final Part part) {
        final double whole = section.line().length();
        final double to = part.to() * METRE;
        return new Joining.Length(section, part.from() * METRE, to > whole - NEAR ? whole : to);
    }

    /** {@code work} under all of the section that is {@code id}, and called after it. */
    private Supporting under(final Supporting work, final SectionId id, final Section section) {
        final String name = id.under();
        final List<Part> all = section.works() instanceof Lengthwise along ? List.of(new Part(id.name(), 0,
                Math.ceil(along
                .length() / METRE * FINE) / FINE)) : List.of();
        return switch (work) {
            case Earthwork one -> new Earthwork(name, all, one.surface(), one.left().fewer(), one.right().fewer(), one
                    .deep());
            case Formation one -> new Formation(name, id.name(), one.dug(), one.banked(), one.deep());
            case Bridge one -> new Bridge(name, all, one.slab(), one.girder(), one.piers(), one.clears());
            case BoxTunnel one -> new BoxTunnel(name, all, one.high(), one.concrete(), one.cover(), one.windows(), one
                    .left().fewer(), one.right().fewer(), one.behind());
            case RoundTunnel one -> new RoundTunnel(name, all, one.wide(), one.middle(), one.lining(), one.floor(), one
                    .mouth());
            case SpiralTower one -> new SpiralTower(name, all, one.middle(), one.rings(), one.column(), one.beam(), one
                    .floor(), one.columns());
        };
    }
}
