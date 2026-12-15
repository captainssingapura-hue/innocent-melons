package melons.innocent.singapore.making;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.tracing.Trace;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.xml.parsers.DocumentBuilderFactory;

/**
 * Reads an OpenStreetMap extract's stretches of road, each place in centimetres east and north of the island's middle,
 * and each stretch parted wherever another begins or ends on it.
 */
record Extract() implements StatelessFunctionalObject {

    /** The middle, in degrees; and how many centimetres a degree north is, and a degree east at the equator. */
    private static final double NORTH = 1.35;
    private static final double EAST = 103.82;
    private static final double DEGREE_NORTH = 11_057_400;
    private static final double DEGREE_EAST = 11_132_000;

    List<Way> ways(final File extract) throws Exception {
        final NodeList listed = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(extract)
                .getElementsByTagName("way");
        final List<Way> ways = new ArrayList<>();
        for (int k = 0; k < listed.getLength(); k++) {
            final Way way = way((Element) listed.item(k));
            if (way.nodes().size() > 1) {
                ways.add(way);
            }
        }
        return parted(ways);
    }

    private Way way(final Element element) {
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
            places.add(new Trace.Place((Double.parseDouble(node.getAttribute("lon")) - EAST) * DEGREE_EAST
                    * Math.cos(Math.toRadians(NORTH)), (Double.parseDouble(node.getAttribute("lat")) - NORTH)
                    * DEGREE_NORTH));
        }
        return new Way(tags, nodes, places);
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
