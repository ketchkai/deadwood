public class SceneCard {
    private String title;
    private int budget;
    private OnCardRole[] onCardRoles;
    private boolean faceUp;
    private String sceneDescription;
    private int sceneNumber;

    public SceneCard(String title, int budget, OnCardRole[] onCardRoles, String sceneDescription, int sceneNumber) {
        this.title = title;
        this.budget = budget;
        this.onCardRoles = onCardRoles;
        this.sceneDescription = sceneDescription;
        this.sceneNumber = sceneNumber;
        this.faceUp = false;
    }

    public void flipFaceUp() {
        this.faceUp = true;
    }

    public boolean isEmpty() {
        for (Role role : onCardRoles) {
            if (role.getOccupant() != null) {
                return false;
            }
        }
        return true;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getBudget() { return budget; }
    public void setBudget(int budget) { this.budget = budget; }
    public OnCardRole[] getOnCardRoles() { return onCardRoles; }
    public void setOnCardRoles(OnCardRole[] onCardRoles) { this.onCardRoles = onCardRoles; }
    public boolean isFaceUp() { return faceUp; }
    public void setFaceUp(boolean faceUp) { this.faceUp = faceUp; }
    public String getSceneDescription() { return sceneDescription; }
    public void setSceneDescription(String sceneDescription) { this.sceneDescription = sceneDescription; }
    public int getSceneNumber() { return sceneNumber; }
    public void setSceneNumber(int sceneNumber) { this.sceneNumber = sceneNumber; }
}
