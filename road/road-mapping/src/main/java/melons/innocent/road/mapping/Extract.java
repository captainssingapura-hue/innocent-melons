package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.tracing.Trace;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javax.xml.parsers.DocumentBuilderFactory;

/**
 * Reads an OpenStreetMap extract's stretches of road, those that are to be made and as the place means them, each place
 * in centimetres east and north of the map's middle, and each stretch parted wherever another begins or ends on it.
 *
 * @param middle   the map's middle
 * @param telling  what the place's map means by what it says
 * @param mirrored whether it is seen in a mirror, east of the middle to its west
 */
record Extract(Middle middle, Telling telling, boolean mirrored) implements StatelessFunctionalObject {

    /** Those in {@code extracts}, one that is in more than one of them but once. */
    List<Way> ways(final List<File> extracts) throws Exception {
        final Map<String, Way> ways = new LinkedHashMap<>();
        for (final File extract : extracts) {
            final NodeList listed = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(extract)
                    .getElementsByTagName("way");
            for (int k = 0; k < listed.getLength(); k++) {
                final Element element = (Element) listed.item(k);
                way(element).filter(way -> way.nodes().size() > 1).ifPresent(way ->
                        ways.putIfAbsent(element.getAttribute("id"), way));
            }
        }
        return parted(List.copyOf(ways.values()));
    }

    private Optional<Way> way(final Element element) {
        final Map<String, String> tags = new HashMap<>();
        final NodeList tagged = element.getElementsByTagName("tag");
        for (int k = 0; k < tagged.getLength(); k++) {
            final Element tag = (Element) tagged.item(k);
            tags.put(tag.getAttribute("k"), tag.getAttribute("v"));
        }
        final List<String> nodes = new ArrayList<>();
        final List<Trace.Place> places = new ArrayList<>();
        final NodeList noded = element.getElementsByTagName("nd");
        for (int k = 0; k < noded.getLength(); k++) {
            final Element node = (Element) noded.item(k);
            nodes.add(node.getAttribute("ref"));
            final Trace.Place place = middle.place(Double.parseDouble(node.getAttribute("lat")),
                    Double.parseDouble(node.getAttribute("lon")));
            places.add(mirrored ? new Trace.Place(-place.x(), place.z()) : place);
        }
        return telling.told(tags).map(told -> new Way(told, nodes, places));
    }

    private List<Way> parted(final List<Way> ways) {
        final Set<String> ends = new HashSet<>();
        ways.forEach(way -> ends.addAll(List.of(way.nodes().getFirst(), way.nodes().getLast())));
        final List<Way> parted = new ArrayList<>();
        for (final Way way : ways) {
            int from = 0;
            for (int k = 1; k < way.nodes().size(); k++) {
                if (k == way.nodes().size() - 1 || ends.contains(way.nodes().get(k))) {
                    parted.add(way.part(from, k));
                    from = k;
                }
            }
        }
        return parted;
    }
}
