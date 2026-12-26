package melons.innocent.grounds.works.under;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/** A groundwork of any kind, as specified: its name, and what lies on it, one after another the way it goes. */
public sealed interface Supporting extends Scalar permits Earthwork, Formation, Bridge, BoxTunnel,
        RoundTunnel, SpiralTower {

    String name();

    List<Part> supports();
}
