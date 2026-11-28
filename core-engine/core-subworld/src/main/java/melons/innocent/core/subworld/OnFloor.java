package melons.innocent.core.subworld;

/**
 * Walking on a floor of something built: the engine for every surface declared {@link Floored}, a storey's floor,
 * the floor of an open ground storey and a roof alike. It goes as a walker on open ground does, asking before it
 * moves whether there is room and stopping against what bars it and sliding along it, its body asked for from a
 * little over its feet so a threshold or a low kerb bars nothing. A floor being level, there is no slope to it.
 * Where the floor's slabs end, at a stairwell or the building's side, it stays and says it has left, and what it
 * is on next is the world's to say.
 *
 * <p>It is an engine of its own, bound to buildings with walking, so that walking indoors can be made otherwise
 * than walking in the open without either touching the other; today the two go alike but for the slope.
 *
 * @param eases how quickly it comes to the speed it is asked on a floor that grips fully, a second
 */
public record OnFloor(double eases) implements Pacing {

    /** A walker that comes to its speed in about a tenth of a second. */
    public OnFloor() {
        this(10);
    }

    @Override
    public Paced paced(final Trod now, final Asked asked, final Figure figure, final Walkable on, final Room room,
                       final double seconds) {
        if (!(on instanceof Floored)) {
            throw new IllegalArgumentException(on.provider() + " is not declared a floor, and this engine walks "
                    + "only what is");
        }
        return new Stepping(eases, 0).paced(now, asked, figure, on, room, seconds);
    }
}
