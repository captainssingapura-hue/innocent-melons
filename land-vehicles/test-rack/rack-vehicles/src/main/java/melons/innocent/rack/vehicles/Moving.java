package melons.innocent.rack.vehicles;

import melons.innocent.extended.travel.Posture;
import melons.innocent.rack.loads.Resting;

/** A vehicle on the rack whose wheels go up and down: it says where its parts are then. */
public interface Moving extends OnRack {

    /** Where all that goes with its wheels has got to against its body, resting so. */
    Posture posed(Resting resting);
}
