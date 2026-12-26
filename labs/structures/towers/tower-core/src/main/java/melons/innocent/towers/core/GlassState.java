package melons.innocent.towers.core;

/** The states a panel of glass may be in: as it was made, or not there at all. */
public sealed interface GlassState extends PanelState permits Intact, Nothing {
}
