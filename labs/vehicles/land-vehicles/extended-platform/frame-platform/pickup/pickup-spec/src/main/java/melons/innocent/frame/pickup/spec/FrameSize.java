package melons.innocent.frame.pickup.spec;



/** The sizes a pickup's ladder frame is made in: its parts are the same, and only their figures differ. */
public enum FrameSize {
    /** Half a ton, four doors and a short bed. */
    LIGHT("Light pickup", 369.4, 35, 0.5, RearKind.INDEPENDENT),
    /** Three quarters of a ton, likewise. */
    HEAVY("Heavy pickup", 405.9, 42, 0.6, RearKind.LEAF);

    private final String title;
    private final double wheelbase;
    private final double ground;
    private final double sheet;
    private final RearKind kind;

    FrameSize(final String title, final double wheelbase, final double ground, final double sheet,
              final RearKind kind) {
        this.title = title;
        this.wheelbase = wheelbase;
        this.ground = ground;
        this.sheet = sheet;
        this.kind = kind;
    }

    /** What it is called. */
    public String title() {
        return title;
    }

    /** How far behind the front axle its rear one is, unless another is said, in centimetres. */
    public double wheelbase() {
        return wheelbase;
    }

    /** How high the bottom of its rails' straight middle stands over the ground with nothing on it. */
    public double ground() {
        return ground;
    }

    /** How thick each kind of part is until it is given its own. */
    public double sheet() {
        return sheet;
    }

    /** The rear axle it is made for unless another is said. */
    public RearKind kind() {
        return kind;
    }

    FrameLayout layout(final double length, final double high) {
        return switch (this) {
            case LIGHT -> new LightLayout(length, high);
            case HEAVY -> new HeavyLayout(length, high);
        };
    }
}
