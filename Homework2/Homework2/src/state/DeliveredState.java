package state;

/** Delivered: final state, nothing is allowed. */
public class DeliveredState extends BaseOrderState {
    @Override public String getName() { return "Delivered"; }
    @Override protected String hint() { return "The order is complete (final state)."; }
}
