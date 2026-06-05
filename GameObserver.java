// model (GameManager) is the Subject
// views register as observers and are notified after any state-changing operation, then re-read the model to refresh
// this decouples the model from concrete views: the model never references a View type, and adding a new view requires no model change
public interface GameObserver {
    void update(GameManager model);
}
