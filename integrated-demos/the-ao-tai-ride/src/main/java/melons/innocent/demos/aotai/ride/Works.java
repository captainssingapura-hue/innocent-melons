package melons.innocent.demos.aotai.ride;

import java.util.ArrayList;
import java.util.List;
import melons.innocent.grounds.works.under.Bridge;
import melons.innocent.grounds.works.under.BoxTunnel;
import melons.innocent.grounds.works.under.Earthwork;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.grounds.works.under.RoundTunnel;
import melons.innocent.grounds.works.under.SpiralTower;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.maps.aotai.road.RidgeGroundworks;

/** What carries the road where: each groundwork of it as it is written, by the part of a section it supports. */
public record Works(List<Supporting> all) {

    public Works() {
        this(new RidgeGroundworks().all());
    }

    /** What carries {@code section} so far along it, in metres: the kind of groundwork, or "nothing said". */
    public String under(final String section, final double along) {
        final List<String> found = new ArrayList<>();
        for (final Supporting work : all) {
            for (final Part part : work.supports()) {
                if (part.of().equals(section) && along >= part.from() && along <= part.to()) {
                    found.add(kind(work));
                }
            }
        }
        return found.isEmpty() ? "nothing said" : found.getFirst();
    }

    private String kind(final Supporting work) {
        return switch (work) {
            case Earthwork earth -> "earthwork";
            case Bridge bridge -> "bridge";
            case BoxTunnel box -> "box tunnel";
            case RoundTunnel round -> "round tunnel";
            case SpiralTower tower -> "spiral tower";
        };
    }
}
