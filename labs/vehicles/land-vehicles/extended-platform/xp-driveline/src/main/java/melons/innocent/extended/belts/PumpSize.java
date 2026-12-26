package melons.innocent.extended.belts;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;
import java.util.Optional;

/**
 * How a water pump on an engine's front is made, in the belt's own frame, in centimetres.
 *
 * @param back  how far ahead the back of its foot is
 * @param foot  and its face
 * @param ahead and its case's, that its pulley's shaft goes into
 * @param neck  how far round its necks are
 * @param out   the line of the neck the water leaves by for the radiator, from inside its case
 * @param in    and of the one it comes back by
 * @param bent  how round those bend
 * @param feet  where else its foot reaches to
 * @param legs  where legs go back from that to the engine's front, and how far ahead that is there
 * @param held  where on that foot something else is held
 * @param body  as much of its case as is behind its foot, if some is
 */
public record PumpSize(double back, double foot, double ahead, double neck, List<Vec3> out, List<Vec3> in, double bent,
                       List<Spot> feet, List<Held.Bolt> legs, Spot held, Optional<Body> body) {

    /**
     * As much of its case as is behind its foot, beside the engine.
     *
     * @param round how far round that is
     * @param from  how far ahead it begins
     */
    public record Body(double round, double from) {
    }
}
