public class Trailers extends Area {
    public Trailers() {
        super("Trailers");
    }

    @Override
    public java.util.Set<Action> availableActions() {
        return java.util.EnumSet.of(Action.MOVE);
    }
}
