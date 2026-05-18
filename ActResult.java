// result of Player.act() call. holds the outcome of the roll so Controller can render messages and orchestrate scene wrap
// this is done so Player does not need to know about GameManager or View
public class ActResult {
    private final boolean success;
    private final int rollValue;
    private final int totalWithChips;
    private final int budget;
    private final boolean shotRemoved;
    private final boolean sceneWrapped;

    public ActResult(boolean success, int rollValue, int totalWithChips, int budget,
                     boolean shotRemoved, boolean sceneWrapped) {
        this.success = success;
        this.rollValue = rollValue;
        this.totalWithChips = totalWithChips;
        this.budget = budget;
        this.shotRemoved = shotRemoved;
        this.sceneWrapped = sceneWrapped;
    }

    public boolean isSuccess() { return success; }
    public int getRollValue() { return rollValue; }
    public int getTotalWithChips() { return totalWithChips; }
    public int getBudget() { return budget; }
    public boolean isShotRemoved() { return shotRemoved; }
    public boolean isSceneWrapped() { return sceneWrapped; }
}
