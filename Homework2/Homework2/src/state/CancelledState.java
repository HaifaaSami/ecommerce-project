package state;

/** Cancelled: final state, nothing is allowed. */
public class CancelledState extends BaseOrderState {
    @Override public String getName() { return "Cancelled"; }
    @Override protected String hint() { return "The order was cancelled (final state)."; }
}
