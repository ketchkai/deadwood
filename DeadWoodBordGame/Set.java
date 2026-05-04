package DeadWoodBordGame;

import javafx.scene.Scene;

public class Set extends Area {
    private SceneCard sceneCard;
    private int shotMarkers;
    private int maxShots;
    private OffCardRole[] offCardRoles;

    public Set(String name, OffCardRole[] offCardRoles, int maxShots) {
        super(name);
        this.offCardRoles = offCardRoles;
        this.maxShots = maxShots;
        this.shotMarkers = maxShots;
    }

    public void placeSceneCard(SceneCard card) {}

    public void removeSceneCard() {}

    public boolean removeShotMarker() { return false; }

    public void resetShotMarkers() {
        this.shotMarkers = this.maxShots;
    }

    public boolean isWrapped() {
        return shotMarkers == 0;
    }

    public SceneCard getSceneCard() { return sceneCard; }
    public void setSceneCard(SceneCard sceneCard) { this.sceneCard = sceneCard; }
    public int getShotMarkers() { return shotMarkers; }
    public void setShotMarkers(int shotMarkers) { this.shotMarkers = shotMarkers; }
    public int getMaxShots() { return maxShots; }
    public OffCardRole[] getOffCardRoles() { return offCardRoles; }
    public void setOffCardRoles(OffCardRole[] offCardRoles) { this.offCardRoles = offCardRoles; }
}